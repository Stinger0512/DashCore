package com.drivelite.launcher;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.io.*;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

/** On-demand updater. HTTPS only, bounded downloads, exact project asset and matching signing certificate. */
final class UpdateClient {
    static final String MIME="application/vnd.android.package-archive";
    static final String AUTHORITY="com.drivelite.launcher.updatefile";
    static final String FILE_NAME="drivelite-update.apk";
    static final class Release {
        final String tag,name,url,digest;final long size;
        Release(String tag,String name,String url,long size,String digest){this.tag=tag;this.name=name;this.url=url;this.size=size;this.digest=digest;}
        String version(){return tag.substring(1);}
    }
    private static boolean allowed(URL url){
        if(!"https".equalsIgnoreCase(url.getProtocol())||url.getUserInfo()!=null||(url.getPort()!=-1&&url.getPort()!=443))return false;
        String h=url.getHost().toLowerCase(Locale.ROOT);
        return h.equals("github.com")||h.equals("api.github.com")||h.equals("release-assets.githubusercontent.com")||h.equals("objects.githubusercontent.com")||h.equals("github-releases.githubusercontent.com");
    }
    static HttpsURLConnection connect(String address,String accept) throws Exception {
        return connect(address,accept,0);
    }
    static HttpsURLConnection connectVia(String address) throws Exception {
        if(!EssentialPolicy.VIA_URL.equals(address))throw new IOException("Unexpected Via source");
        return connect(address,"application/octet-stream",1);
    }
    static HttpsURLConnection connectVanilla(String address) throws Exception {
        if(!EssentialPolicy.VANILLA_URL.equals(address))throw new IOException("Unexpected Vanilla source");
        return connect(address,"application/octet-stream",2);
    }
    private static HttpsURLConnection connect(String address,String accept,int source) throws Exception {
        URL url=new URL(address);
        for(int redirect=0;redirect<=5;redirect++){
            if(!(source==1?EssentialPolicy.viaRedirect(url):source==2?EssentialPolicy.vanillaDownload(url):allowed(url)))throw new IOException("Unsafe download redirect");
            HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(15000);c.setRequestProperty("User-Agent","DashCore-Android");c.setRequestProperty("Accept",accept);
            int code;
            try{code=c.getResponseCode();}catch(Exception e){c.disconnect();throw e;}
            if(code==200)return c;
            String location=c.getHeaderField("Location");c.disconnect();
            if(code>=300&&code<400&&location!=null){url=new URL(url,location);continue;}
            throw new IOException("Download HTTP "+code);
        }
        throw new IOException("Too many redirects");
    }
    static Release latest(String installed) throws Exception {
        return UpdatePolicy.withRepositoryFallback(address->latestFrom(address,installed));
    }
    private static Release latestFrom(String address,String installed) throws Exception {
        HttpsURLConnection c=connect(address,"application/vnd.github+json");
        try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){
                if(out.size()+n>1024*1024)throw new IOException("Release list too large");out.write(b,0,n);
            }
            JSONArray releases=new JSONArray(out.toString("UTF-8"));Release latest=null;
            for(int i=0;i<releases.length();i++){
                JSONObject r=releases.optJSONObject(i);if(r==null||r.optBoolean("draft",true)||r.optBoolean("prerelease",false))continue;
                String tag=r.optString("tag_name");if(!UpdatePolicy.validTag(tag)||!UpdatePolicy.newer(tag,installed))continue;
                if(latest!=null&&!UpdatePolicy.newer(tag,latest.tag))continue;
                JSONArray assets=r.optJSONArray("assets");if(assets==null)continue;
                Release candidate=null;
                for(int j=0;j<assets.length();j++){
                    JSONObject a=assets.optJSONObject(j);if(a==null||!"uploaded".equals(a.optString("state")))continue;
                    String name=a.optString("name"),url=a.optString("browser_download_url"),digest=a.optString("digest");long size=a.optLong("size",0);
                    if(UpdatePolicy.trustedAsset(tag,name,url,size,digest)){
                        if(candidate==null||UpdatePolicy.assetRank(tag,name)>UpdatePolicy.assetRank(tag,candidate.name))candidate=new Release(tag,name,url,size,digest);
                        if(UpdatePolicy.assetName(tag).equals(name))break;
                    }
                }
                if(candidate!=null)latest=candidate;
            }
            return latest;
        } finally {c.disconnect();}
    }
    static File installedFile(Context c){return new File(c.getCacheDir(),FILE_NAME);}
    static File download(Context context,Release release) throws Exception {
        if(!UpdatePolicy.trustedAsset(release.tag,release.name,release.url,release.size,release.digest))throw new SecurityException("Untrusted release");
        File temp=File.createTempFile("drivelite-", ".apk",context.getCacheDir());
        HttpsURLConnection c=null;
        try{
            c=connect(release.url,"application/octet-stream");
            MessageDigest sha=MessageDigest.getInstance("SHA-256");long total=0;
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(temp)){
                byte[] b=new byte[8192];int n;
                while((n=in.read(b))!=-1){
                    if(Thread.currentThread().isInterrupted())throw new IOException("Cancelled");
                    total+=n;if(total>release.size||total>UpdatePolicy.MAX_APK)throw new IOException("Unexpected APK size");
                    out.write(b,0,n);sha.update(b,0,n);
                }
            }
            if(total!=release.size||!UpdatePolicy.digestMatches(release.digest,hex(sha.digest())))throw new SecurityException("APK checksum mismatch");
            verifyArchive(context,temp,release.version());
            File dest=installedFile(context);
            if(dest.exists()&&!dest.delete())throw new IOException("Cannot replace old update file");
            if(!temp.renameTo(dest))throw new IOException("Cannot save update");
            return dest;
        }finally{
            if(c!=null)c.disconnect();if(temp.exists())temp.delete();
        }
    }
    static String hex(byte[] bytes){StringBuilder s=new StringBuilder();for(byte b:bytes)s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}
    @SuppressWarnings("deprecation")
    private static long versionCode(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
    @SuppressWarnings("deprecation")
    static void verifyArchive(Context c,File file,String version) throws Exception {
        PackageManager pm=c.getPackageManager();
        PackageInfo installed=pm.getPackageInfo(c.getPackageName(),PackageManager.GET_SIGNATURES);
        PackageInfo archive=pm.getPackageArchiveInfo(file.getAbsolutePath(),PackageManager.GET_SIGNATURES);
        if(archive==null||!c.getPackageName().equals(archive.packageName)||!version.equals(archive.versionName)||versionCode(archive)<=versionCode(installed))throw new SecurityException("APK package or version mismatch");
        Signature[] a=archive.signatures,b=installed.signatures;
        if(a==null||b==null||a.length==0||b.length==0||!new HashSet<>(Arrays.asList(a)).equals(new HashSet<>(Arrays.asList(b))))throw new SecurityException("APK signing key differs from installed app");
    }
}
