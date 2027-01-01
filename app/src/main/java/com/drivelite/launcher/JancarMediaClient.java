package com.drivelite.launcher;

import android.content.*;
import android.content.pm.*;
import android.os.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

/**
 * Foreground-only bridge to the installed Jancar local player service.
 * Protocol independently implemented from public Unlicense/MIT references (CREDITS.md).
 * No firmware modification, system/vehicle/call interfaces, artwork allocation or new worker.
 */
final class JancarMediaClient {
    private static final String PACKAGE="com.jancar.services";
    private static final String SERVICE=PACKAGE+".media.MediaService";
    private static final String ACTION=PACKAGE+".action.media";
    private static final String MEDIA=PACKAGE+".media.IMedia";
    private static final String CALLBACK=PACKAGE+".media.IMediaInfoCallback";
    private static final int REGISTER=5, UNREGISTER=6, ACTIVE=7, REQUEST=22;
    private static final int ACTIVE_UNAVAILABLE=Integer.MIN_VALUE;
    static final int SENT=1, NOT_LOCAL=2, WAIT_STATE=3, FAILED=4;
    interface Result { void finished(int result); }
    private final Context app;
    private final Handler ui;
    private final ExecutorService worker;
    private final Runnable changed;
    private volatile Connection current;
    private long retryAfter;
    private String title="", artist="";
    private int state=JancarPolicy.UNKNOWN;

    JancarMediaClient(Context context,Handler handler,ExecutorService executor,Runnable changed) {
        app=context.getApplicationContext();ui=handler;worker=executor;this.changed=changed;
    }
    boolean ready() { Connection c=current;return c!=null&&c.ready; }
    boolean connecting(){Connection c=current;return c!=null&&!c.ready;}
    boolean hasLocal(){return ready()&&(JancarPolicy.known(state)||!title.isEmpty());}
    boolean playing(){return ready()&&state==JancarPolicy.PLAYING;}
    boolean stateKnown(){return ready()&&JancarPolicy.known(state);}
    int playState(){return state;}
    String title(){return title;}
    String artist(){return artist;}

    /** Existing home tick/resume/tap owns reconnection; no independently running poll loop. */
    void start() {
        long now=SystemClock.elapsedRealtime();
        Connection old=current;
        if(old!=null){
            if(!old.ready&&now-old.since>8000L){drop(old,false);changed.run();}
            else return;
        }
        if(now<retryAfter)return;
        retryAfter=now+5000L;
        try {
            PackageManager pm=app.getPackageManager();
            ComponentName target=new ComponentName(PACKAGE,SERVICE);
            ServiceInfo info;
            try {info=pm.getServiceInfo(target,0);}
            catch(PackageManager.NameNotFoundException missing){
                // Accept a differently named endpoint only if it is uniquely advertised for this exact action/package.
                java.util.List<ResolveInfo> found=pm.queryIntentServices(new Intent(ACTION).setPackage(PACKAGE),0);
                if(found.size()!=1||found.get(0).serviceInfo==null)return;
                info=found.get(0).serviceInfo;target=new ComponentName(info.packageName,info.name);
            }
            if(!PACKAGE.equals(info.packageName)||!info.exported||!info.enabled||info.applicationInfo==null)return;
            if(info.permission!=null&&!info.permission.isEmpty()&&app.checkCallingOrSelfPermission(info.permission)!=PackageManager.PERMISSION_GRANTED)return;
            Connection c=new Connection(info.applicationInfo.uid,now);
            current=c;
            c.bound=app.bindService(new Intent(ACTION).setComponent(target),c,Context.BIND_AUTO_CREATE);
            if(!c.bound){current=null;c.live=false;}
        }catch(RuntimeException ignored){current=null;}
    }
    void stop(){stop(false);}
    /** A source switch may pause the known-playing local source, never toggle another source. */
    void stop(boolean pauseLocal) {
        Connection c=current;
        retryAfter=0;
        if(c!=null)drop(c,pauseLocal&&playing());
        clear();
    }
    private void clear(){title=artist="";state=JancarPolicy.UNKNOWN;}
    private boolean submit(Runnable r){
        try{worker.execute(r);return true;}
        catch(RejectedExecutionException ignored){return false;}
    }
    private void drop(Connection c,boolean pauseLocal) {
        if(current!=c)return;
        current=null;c.live=false;c.ready=false;clear();
        retryAfter=SystemClock.elapsedRealtime()+5000L;
        final long at=SystemClock.elapsedRealtime();
        submit(()->{
            IBinder b=c.remote;
            if(b!=null&&c.registered){
                // Only a user source switch can request this idempotent pause, within one second.
                if(pauseLocal&&current==null&&SystemClock.elapsedRealtime()-at<1000L&&JancarPolicy.local(active(b)))
                    transact(b,JancarPolicy.PAUSE,null);
                transact(b,UNREGISTER,c.callback);
                c.registered=false;
            }
        });
        if(c.bound){c.bound=false;try{app.unbindService(c);}catch(RuntimeException ignored){}}
    }
    private void lost(Connection c){if(current==c){drop(c,false);changed.run();}}

    /** Return true only if a command has been queued on a verified, registered endpoint. */
    boolean command(String action,Result result) {
        Connection c=current;
        if(c==null||!c.ready||c.remote==null)return false;
        if(c.pending)return true;
        c.pending=true;
        long at=SystemClock.elapsedRealtime();
        if(!submit(()->{
            int outcome=FAILED;
            IBinder b=c.remote;
            if(c.live&&b!=null&&SystemClock.elapsedRealtime()-at<2000L){
                int active=active(b); // Confirm source immediately before dispatch, not cached metadata.
                if(active==ACTIVE_UNAVAILABLE)outcome=FAILED;
                else if(!JancarPolicy.local(active))outcome=NOT_LOCAL;
                else{
                    int code=JancarPolicy.command(active,c.lastState,action);
                    if(code==JancarPolicy.UNKNOWN){transact(b,REQUEST,null);outcome=WAIT_STATE;}
                    else if(c.live&&transact(b,code,null)){outcome=SENT;transact(b,REQUEST,null);}
                }
            }
            final int reply=outcome;
            ui.post(()->{
                if(current!=c||!c.live)return;
                c.pending=false;result.finished(reply);
            });
        })){c.pending=false;return false;}
        return true;
    }

    private static boolean transact(IBinder b,int code,IBinder argument){
        Parcel in=Parcel.obtain(),out=Parcel.obtain();
        try{
            in.writeInterfaceToken(MEDIA);
            if(argument!=null)in.writeStrongBinder(argument);
            if(!b.transact(code,in,out,0))return false;
            out.readException();return true;
        }catch(RemoteException|RuntimeException ex){return false;}
        finally{in.recycle();out.recycle();}
    }
    private static int active(IBinder b){
        Parcel in=Parcel.obtain(),out=Parcel.obtain();
        try{
            in.writeInterfaceToken(MEDIA);
            if(!b.transact(ACTIVE,in,out,0))return ACTIVE_UNAVAILABLE;
            out.readException();return out.readInt();
        }catch(RemoteException|RuntimeException ex){return ACTIVE_UNAVAILABLE;}
        finally{in.recycle();out.recycle();}
    }

    private final class Connection implements ServiceConnection {
        final long since; final int uid;
        volatile boolean live=true, ready, registered;
        boolean bound,pending;
        volatile IBinder remote;
        volatile int lastState=JancarPolicy.UNKNOWN;
        private int infoType=JancarPolicy.UNKNOWN, stateType=JancarPolicy.UNKNOWN;
        private String lastTitle="",lastArtist="";
        final Binder callback=new Binder(){
            {attachInterface(null,CALLBACK);}
            @Override protected synchronized boolean onTransact(int code,Parcel data,Parcel reply,int flags)throws RemoteException{
                if(code<1||code>4)return super.onTransact(code,data,reply,flags);
                if(Binder.getCallingUid()!=uid)return false;
                try{
                    data.enforceInterface(CALLBACK);
                    if(live&&code==1){
                        int type=data.readInt();
                        String t=JancarPolicy.local(type)?shortText(data.readString()):"";
                        String a=JancarPolicy.local(type)?shortText(data.readString()):"";
                        // Only read the text prefix. Leave cover pixels, position, index etc. untouched.
                        if(!JancarPolicy.local(type))lastState=JancarPolicy.UNKNOWN;
                        if(type!=infoType||!t.equals(lastTitle)||!a.equals(lastArtist)){
                            infoType=type;lastTitle=t;lastArtist=a;
                            ui.post(()->{
                                if(current!=Connection.this||!live)return;
                                title=t;artist=a;
                                if(!JancarPolicy.local(type))state=JancarPolicy.UNKNOWN;
                                if(ready)changed.run();
                            });
                        }
                    }else if(live&&code==2){
                        int type=data.readInt();int raw=data.readInt();
                        int s=JancarPolicy.local(type)&&JancarPolicy.known(raw)?raw:JancarPolicy.UNKNOWN;
                        // Ignore frequent position updates when nothing relevant changed.
                        if(type!=stateType||s!=lastState){
                            stateType=type;lastState=s;
                            if(!JancarPolicy.local(type)){infoType=JancarPolicy.UNKNOWN;lastTitle=lastArtist="";}
                            ui.post(()->{
                                if(current!=Connection.this||!live)return;
                                state=s;
                                if(!JancarPolicy.local(type))title=artist="";
                                if(ready)changed.run();
                            });
                        }
                    }
                    if(reply!=null)reply.writeNoException();
                    return true;
                }catch(RuntimeException invalid){return false;}
            }
        };
        Connection(int uid,long since){this.uid=uid;this.since=since;}
        @Override public void onServiceConnected(ComponentName name,IBinder binder){
            if(current!=this||!live||!PACKAGE.equals(name.getPackageName())||binder==null)return;
            remote=binder;
            if(!submit(()->{
                boolean ok=false;
                try{
                    if(live&&MEDIA.equals(binder.getInterfaceDescriptor())){
                        registered=transact(binder,REGISTER,callback);
                        ok=registered&&live&&transact(binder,REQUEST,null);
                    }
                }catch(RemoteException|RuntimeException ignored){}
                if(!live&&registered){transact(binder,UNREGISTER,callback);registered=false;}
                boolean valid=ok;
                ui.post(()->{
                    if(current!=this||!live)return;
                    if(!valid){lost(this);return;}
                    ready=true;changed.run();
                });
            }))lost(this);
        }
        @Override public void onServiceDisconnected(ComponentName name){lost(this);}
        @Override public void onBindingDied(ComponentName name){lost(this);}
        @Override public void onNullBinding(ComponentName name){lost(this);}
    }
    private static String shortText(String text){return text==null?"":text.substring(0,Math.min(text.length(),256));}
}
