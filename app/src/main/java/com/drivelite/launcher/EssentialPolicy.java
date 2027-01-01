package com.drivelite.launcher;

import java.net.URL;

/** Fixed official sources. No arbitrary user-supplied URLs, debug APKs or beta builds. */
final class EssentialPolicy {
    static final long MAX_APK=96L*1024*1024;
    static final String VIA_URL="https://res.viayoo.com/v1/via-release.apk";
    enum App {
        HEADUNIT("Open Headunit (Headunit Revived)","com.andrerinas.headunitrevived","Android Auto","andreknieriem/open-headunit",21),
        NEWPIPE("NewPipe","org.schabi.newpipe","Videos","TeamNewPipe/NewPipe",23),
        METROLIST("Metrolist","com.metrolist.music","Online music","MetrolistGroup/Metrolist",24),
        VIA("Via Browser","mark.via.gp","Lightweight browser",null,21);
        final String title,pkg,role,repo;final int minApi;
        App(String title,String pkg,String role,String repo,int minApi){this.title=title;this.pkg=pkg;this.role=role;this.repo=repo;this.minApi=minApi;}
        String api(){return "https://api.github.com/repos/"+repo+(this==HEADUNIT?"/releases?per_page=10":"/releases/latest");}
        String source(){return this==VIA?VIA_URL:"https://github.com/"+repo+"/releases";}
        String version(String tag){
            if(tag==null)return "";
            String prefix=this==HEADUNIT?"v.":"v";
            return tag.startsWith(prefix)&&tag.substring(prefix.length()).matches("(0|[1-9][0-9]{0,3})\\.(0|[1-9][0-9]{0,3})\\.(0|[1-9][0-9]{0,3})")?tag.substring(prefix.length()):"";
        }
        String asset(String tag){
            String v=version(tag);if(v.isEmpty())return "";
            switch(this){
                case HEADUNIT:return pkg+"_"+v+".apk";
                case NEWPIPE:return "NewPipe_v"+v+".apk";
                case METROLIST:return "Metrolist.apk";
                default:return "";
            }
        }
        boolean trusted(String tag,String name,String url,long size,String digest){
            if(repo==null||!asset(tag).equals(name)||name.isEmpty())return false;
            return ("https://github.com/"+repo+"/releases/download/"+tag+"/"+name).equals(url)
                &&size>0&&size<=MAX_APK&&digest!=null&&digest.matches("sha256:[0-9a-fA-F]{64}");
        }
    }
    static boolean viaRedirect(URL url){
        return "https".equalsIgnoreCase(url.getProtocol())&&"res.viayoo.com".equalsIgnoreCase(url.getHost())
            &&url.getUserInfo()==null&&(url.getPort()==-1||url.getPort()==443)&&url.getRef()==null;
    }
}
