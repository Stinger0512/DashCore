package com.drivelite.launcher;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

/** Streams one user-requested app to private cache; Android always confirms installation. */
final class EssentialClient {
    static final String FILE_NAME="dashcore-essential.apk";
    static File installedFile(Context context){return new File(context.getCacheDir(),FILE_NAME);}
    static boolean installed(Context context,EssentialPolicy.App app){
        try{context.getPackageManager().getPackageInfo(app.pkg,0);return true;}
        catch(PackageManager.NameNotFoundException|RuntimeException e){return false;}
    }
    private static final class Asset {
        final String url,digest;final long size;
        Asset(String url,String digest,long size){this.url=url;this.digest=digest;this.size=size;}
    }
    private static Asset resolve(EssentialPolicy.App app)throws Exception{
        if(app==EssentialPolicy.App.VIA)return new Asset(EssentialPolicy.VIA_URL,null,-1);
        if(app==EssentialPolicy.App.VANILLA)return new Asset(EssentialPolicy.VANILLA_URL,EssentialPolicy.VANILLA_SHA,EssentialPolicy.VANILLA_SIZE);
        HttpsURLConnection connection=UpdateClient.connect(app.api(),"application/vnd.github+json");
        try(InputStream in=connection.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count;
            while((count=in.read(buffer))!=-1){
                if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Cancelled");
                if(out.size()+count>2*1024*1024)throw new IOException("Release metadata too large");
                out.write(buffer,0,count);
            }
            Object json=new JSONTokener(out.toString("UTF-8")).nextValue();
            JSONArray releases=json instanceof JSONArray?(JSONArray)json:new JSONArray().put(json);
            Asset selected=null;String selectedVersion="";
            for(int i=0;i<releases.length();i++){
                JSONObject release=releases.optJSONObject(i);
                if(release==null||release.optBoolean("draft",true)||release.optBoolean("prerelease",false))continue;
                String tag=release.optString("tag_name"),version=app.version(tag);
                if(version.isEmpty()||(selected!=null&&!UpdatePolicy.newer(version,selectedVersion)))continue;
                JSONArray assets=release.optJSONArray("assets");if(assets==null)continue;
                for(int j=0;j<assets.length();j++){
                    JSONObject a=assets.optJSONObject(j);if(a==null||!"uploaded".equals(a.optString("state")))continue;
                    String name=a.optString("name"),url=a.optString("browser_download_url"),digest=a.optString("digest");
                    long size=a.optLong("size",0);
                    if(app.trusted(tag,name,url,size,digest)){
                        selected=new Asset(url,digest,size);selectedVersion=version;break;
                    }
                }
            }
            if(selected==null)throw new IOException("No verified stable APK available from publisher");
            return selected;
        }finally{connection.disconnect();}
    }
    static File download(Context context,EssentialPolicy.App app)throws Exception{
        if(Build.VERSION.SDK_INT<app.minApi)throw new IOException("Current release requires a newer Android version");
        if(installed(context,app))throw new IOException("App is already installed");
        Asset asset=resolve(app);
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Cancelled");
        File temp=File.createTempFile("essential-",".apk",context.getCacheDir());
        HttpsURLConnection c=null;
        try{
            boolean via=app==EssentialPolicy.App.VIA;
            c=via?UpdateClient.connectVia(asset.url):app==EssentialPolicy.App.VANILLA?UpdateClient.connectVanilla(asset.url):UpdateClient.connect(asset.url,"application/octet-stream");
            MessageDigest sha=MessageDigest.getInstance("SHA-256");
            long total=0;
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(temp)){
                byte[] bytes=new byte[8192];int n;
                while((n=in.read(bytes))!=-1){
                    if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Cancelled");
                    total+=n;
                    if(total>EssentialPolicy.MAX_APK||(asset.size>0&&total>asset.size))throw new IOException("Unexpected APK size");
                    out.write(bytes,0,n);sha.update(bytes,0,n);
                }
            }
            if(total==0||(!via&&(total!=asset.size||!UpdatePolicy.digestMatches(asset.digest,UpdateClient.hex(sha.digest())))))
                throw new SecurityException("Publisher APK checksum mismatch");
            verifyArchive(context,temp,app);
            if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Cancelled");
            File dest=installedFile(context);
            if(dest.exists()&&!dest.delete())throw new IOException("Cannot replace cached APK");
            if(!temp.renameTo(dest))throw new IOException("Cannot save APK");
            return dest;
        }finally{if(c!=null)c.disconnect();if(temp.exists())temp.delete();}
    }
    @SuppressWarnings("deprecation")
    static void verifyArchive(Context context,File file,EssentialPolicy.App app)throws Exception{
        PackageInfo info=context.getPackageManager().getPackageArchiveInfo(file.getAbsolutePath(),PackageManager.GET_SIGNATURES);
        if(info==null||!app.pkg.equals(info.packageName)||info.signatures==null||info.signatures.length==0)
            throw new SecurityException("Unexpected or unsigned APK package");
        if(app==EssentialPolicy.App.VANILLA&&(!"1.3.2".equals(info.versionName)||info.versionCode!=13200))
            throw new SecurityException("Unexpected Vanilla release");
        if(Build.VERSION.SDK_INT>=24&&info.applicationInfo!=null&&info.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)
            throw new IOException("APK requires a newer Android version");
        // Avoid knowingly handing ARM64-only APKs to ARMv7 units, or any other ABI mismatch.
        boolean hasNative=false,compatible=false;
        Set<String> supported=new HashSet<>(Arrays.asList(Build.SUPPORTED_ABIS));
        try(ZipFile zip=new ZipFile(file)){
            Enumeration<? extends ZipEntry> entries=zip.entries();
            while(entries.hasMoreElements()){
                String name=entries.nextElement().getName();
                if(name.startsWith("lib/")&&name.endsWith(".so")){
                    String[] parts=name.split("/");
                    if(parts.length==3){hasNative=true;if(supported.contains(parts[1]))compatible=true;}
                }
            }
        }
        if(hasNative&&!compatible)throw new IOException("APK does not support this processor architecture");
    }
}
