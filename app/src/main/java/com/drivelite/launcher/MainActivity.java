package com.drivelite.launcher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.location.*;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.*;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DriveLite: landscape-first home activity, Android platform widgets only.
 * Nothing is installed as a system app. No root, OEM MCU commands or background GPS.
 */
public final class MainActivity extends Activity {
    private static final String MUSIC="music", VIDEO="video", MAPS="maps", BROWSER="browser", AUTO="auto";
    private static final int LOCATION_REQUEST=702;
    private static final int FILE_REQUEST=703;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService weatherWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService appWorker=Executors.newSingleThreadExecutor();
    private android.content.SharedPreferences prefs;
    private AudioManager audio;
    private LinearLayout root;
    private TextView clock, ampm, date, temperature, city, track, artist, muteLabel;
    private Glyph weatherIcon, playIcon, muteIcon;
    private LinearLayout notifications;
    private MediaController controller;
    private String page="home";
    private boolean active, destroyed, night, weatherBusy, locationBusy;
    private int background, card, card2, foreground, secondary, accent, stroke;
    private float scale=1f;
    private float downX,downY;
    private boolean swipeEligible;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private long lastWeatherAttempt;
    private double lat=Double.NaN, lon=Double.NaN, degrees=Double.NaN;
    private long sunrise,sunset,weatherUpdated;
    private int weatherCode=-1;
    private String place="",weatherStatus="";
    private int drawerToken=0;
    private String lastStorageSummary="";
    private static final class AppEntry {
        final String label,pkg,cls;
        AppEntry(String label,String pkg,String cls){this.label=label;this.pkg=pkg;this.cls=cls;}
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(!active||destroyed)return;
        boolean expectedNight=calculateNight();
        if(night!=expectedNight&&!page.equals("saver")) render(page);
        updateClockAndWeather();
        if(page.equals("home"))refreshMedia();
        if(page.equals("panel"))refreshNotifications();
        if(page.equals("more")&&!lastStorageSummary.equals(storageSummary()))showMore(false);
        maybeWeather(false);
        ui.postDelayed(this,page.equals("home")?5000L:page.equals("panel")?5000L:page.equals("more")?5000L:15000L);
    }};
    private final Runnable saver=new Runnable(){public void run(){
        if(active && page.equals("home") && prefs.getInt("saverDelay",120)>0)showSaver();
    }};
    private final Runnable locationTimeout=new Runnable(){public void run(){
        if(locationBusy){stopLocation();toast("No location fix. Enter a city in Settings.");}
    }};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("drivelite",MODE_PRIVATE);
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        restoreWeather();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        showHome();
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);showHome();}
    @Override protected void onResume(){
        super.onResume();active=true;immersive();
        if(page.equals("saver"))showHome();else render(page);
        ui.removeCallbacks(tick);ui.post(tick);resetIdle();
    }
    @Override protected void onPause(){
        active=false;ui.removeCallbacks(tick);ui.removeCallbacks(saver);stopLocation();
        super.onPause();
    }
    @Override protected void onDestroy(){
        destroyed=true;ui.removeCallbacksAndMessages(null);stopLocation();
        weatherWorker.shutdownNow();appWorker.shutdownNow();super.onDestroy();
    }
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();}
    @Override public void onBackPressed(){
        if(!page.equals("home"))showHome();
        else if(!isCurrentHome()){super.onBackPressed();}
    }
    private boolean isCurrentHome(){
        Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo r=getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
        return r!=null&&r.activityInfo!=null&&getPackageName().equals(r.activityInfo.packageName);
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|
            View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            if(page.equals("saver")){showHome();return true;}
            downX=e.getX();downY=e.getY();swipeEligible=page.equals("home")&&downY<px(55);resetIdle();
        }else if(e.getAction()==MotionEvent.ACTION_UP && swipeEligible){
            swipeEligible=false;
            if(e.getY()-downY>px(65)&&Math.abs(e.getX()-downX)<px(100)&&page.equals("home")){
                MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);cancel.recycle();showPanel();return true;
            }
        }
        if(e.getAction()==MotionEvent.ACTION_CANCEL)swipeEligible=false;
        return super.dispatchTouchEvent(e);
    }
    @Override public void onUserInteraction(){super.onUserInteraction();resetIdle();}
    private void resetIdle(){
        ui.removeCallbacks(saver);
        int seconds=prefs==null?0:prefs.getInt("saverDelay",120);
        if(active&&page.equals("home")&&seconds>0)ui.postDelayed(saver,seconds*1000L);
    }
    private void sizeScale(){
        android.util.DisplayMetrics m=getResources().getDisplayMetrics();
        float w=m.widthPixels/m.density,h=m.heightPixels/m.density;
        scale=Math.max(.55f,Math.min(1.65f,Math.min(w/850f,h/420f)));
    }
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private int px(float value){return dp(value*scale);}
    private boolean calculateNight(){return DashboardLogic.night(prefs.getString("theme","auto"),new Date(),sunrise,sunset);}
    private void palette(){
        night=calculateNight();
        if(night){background=0xff101214;card=0xff1d2022;card2=0xff292c2e;foreground=0xfff6eddc;secondary=0xffbcb6ab;accent=0xffe7c481;stroke=0xff373a3c;}
        else{background=0xfff4f0e8;card=0xffe8e2d8;card2=0xffdcd4c7;foreground=0xff202020;secondary=0xff625b51;accent=0xff986727;stroke=0xffd2c9bb;}
    }
    private void brightness(boolean saverMode){
        WindowManager.LayoutParams w=getWindow().getAttributes();
        int percent=saverMode?prefs.getInt("saverBrightness",12):prefs.getInt("brightness",-1);
        w.screenBrightness=percent<0?-1f:Math.max(.02f,Math.min(1f,percent/100f));
        getWindow().setAttributes(w);
    }
    private void resetPage(String name){
        page=name;drawerToken++;swipeEligible=false;sizeScale();palette();brightness(name.equals("saver"));
        clock=ampm=date=temperature=city=track=artist=muteLabel=null;
        weatherIcon=playIcon=muteIcon=null;notifications=null;controller=null;
        root=column();root.setBackgroundColor(background);root.setPadding(px(18),px(8),px(18),px(16));
        setContentView(root);immersive();resetIdle();
    }
    private void render(String name){
        switch(name){
            case "panel":showPanel();break;
            case "more":showMore(false);break;
            case "hidden":showMore(true);break;
            case "settings":showSettings();break;
            case "saver":showSaver();break;
            default:showHome();
        }
    }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView label(String value,float size,int color,boolean bold){
        TextView v=new TextView(this);
        v.setText(value);v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,size*scale);v.setTextColor(color);
        v.setIncludeFontPadding(false);v.setGravity(Gravity.CENTER_VERTICAL);
        if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return v;
    }
    private void single(TextView t){t.setSingleLine(true);t.setEllipsize(TextUtils.TruncateAt.END);}
    private LinearLayout.LayoutParams fill(){return new LinearLayout.LayoutParams(-1,-2);}
    private LinearLayout.LayoutParams weighted(int height){return new LinearLayout.LayoutParams(0,height,1f);}
    private void gap(LinearLayout l,int amount){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(l.getOrientation()==LinearLayout.VERTICAL?1:px(amount),l.getOrientation()==LinearLayout.VERTICAL?px(amount):1));}
    private void stretch(LinearLayout l){l.addView(new View(this),l.getOrientation()==LinearLayout.HORIZONTAL?new LinearLayout.LayoutParams(0,1,1):new LinearLayout.LayoutParams(1,0,1));}
    private GradientDrawable rounded(int color,float radius,boolean border){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(px(radius));if(border)d.setStroke(Math.max(1,dp(1)),stroke);return d;
    }
    private void clickable(View v,int color,float radius,Runnable action){
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x33ffffff:0x22000000),rounded(color,radius,true),null));
        v.setOnClickListener(x->action.run());
        v.setFocusable(true);
    }
    private Glyph glyph(String icon,int color){return new Glyph(this,icon,color);}
    private LinearLayout iconButton(String icon,String description,int color,Runnable click){
        LinearLayout l=row();l.setGravity(Gravity.CENTER);l.addView(glyph(icon,color),new LinearLayout.LayoutParams(px(27),px(27)));
        l.setContentDescription(description);clickable(l,card,10,click);return l;
    }
    private LinearLayout tile(String icon,String title,Runnable action){
        LinearLayout l=column();l.setGravity(Gravity.CENTER);
        l.setPadding(px(4),px(5),px(4),px(5));l.addView(glyph(icon,accent),new LinearLayout.LayoutParams(px(29),px(29)));gap(l,8);
        TextView v=label(title,16,foreground,true);single(v);v.setGravity(Gravity.CENTER);l.addView(v,fill());
        l.setContentDescription(title);clickable(l,card,11,action);return l;
    }
    private void tileRow(LinearLayout parent,String[] icons,String[] labels,Runnable[] actions,String[] shortcuts,int height){
        LinearLayout line=row();for(int i=0;i<labels.length;i++){
            if(i>0)gap(line,9);LinearLayout t=tile(icons[i],labels[i],actions[i]);line.addView(t,weighted(px(height)));
            if(shortcuts!=null&&shortcuts[i]!=null){final String key=shortcuts[i];t.setOnLongClickListener(v->{chooseShortcut(key);return true;});}
        }parent.addView(line,new LinearLayout.LayoutParams(-1,px(height)));
    }
    private void addTime(LinearLayout parent,int large,int small,int color,boolean center){
        LinearLayout time=row();if(center)time.setGravity(Gravity.CENTER);
        clock=label("",large,color,false);clock.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));clock.setSingleLine(true);
        time.addView(clock,new LinearLayout.LayoutParams(-2,-2));gap(time,7);
        ampm=label("",small,color,true);time.addView(ampm,new LinearLayout.LayoutParams(-2,-2));
        parent.addView(time,fill());
    }
    private void showHome(){
        resetPage("home");
        LinearLayout header=row();stretch(header);
        LinearLayout wifi=iconButton("wifi","Wi-Fi settings",accent,()->settingsIntent(Settings.ACTION_WIFI_SETTINGS));
        LinearLayout bt=iconButton("bluetooth","Bluetooth settings",accent,()->settingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS));
        LinearLayout bell=iconButton("bell","Notifications and quick controls",accent,this::showPanel);
        header.addView(wifi,new LinearLayout.LayoutParams(px(45),px(38)));gap(header,6);
        header.addView(bt,new LinearLayout.LayoutParams(px(45),px(38)));gap(header,6);
        header.addView(bell,new LinearLayout.LayoutParams(px(45),px(38)));
        root.addView(header,new LinearLayout.LayoutParams(-1,px(40)));gap(root,8);
        LinearLayout main=row();main.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout left=column();left.setGravity(Gravity.CENTER_VERTICAL);left.setPadding(px(13),0,px(7),0);
        addTime(left,83,23,foreground,false);
        date=label("",22,foreground,false);single(date);left.addView(date,fill());gap(left,10);
        LinearLayout w=row();weatherIcon=glyph("cloud",accent);w.addView(weatherIcon,new LinearLayout.LayoutParams(px(43),px(43)));gap(w,10);
        LinearLayout info=column();temperature=label("",28,foreground,true);city=label("",15,secondary,false);city.setMaxLines(2);city.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(temperature,fill());gap(info,3);info.addView(city,fill());w.addView(info,new LinearLayout.LayoutParams(0,-2,1));left.addView(w,fill());
        w.setOnClickListener(v->weatherDialog());w.setContentDescription("Weather and city settings");
        main.addView(left,new LinearLayout.LayoutParams(0,-1,.89f));gap(main,9);
        View divider=new View(this);divider.setBackgroundColor(stroke);main.addView(divider,new LinearLayout.LayoutParams(Math.max(1,dp(1)),-1));gap(main,16);
        LinearLayout player=column();player.setGravity(Gravity.CENTER_VERTICAL);player.setPadding(px(16),px(12),px(16),px(12));player.setBackground(rounded(card,14,false));
        LinearLayout details=row();LinearLayout emblem=row();emblem.setGravity(Gravity.CENTER);emblem.setBackground(rounded(card2,12,false));emblem.addView(glyph("music",accent),new LinearLayout.LayoutParams(px(44),px(44)));details.addView(emblem,new LinearLayout.LayoutParams(px(75),px(75)));gap(details,16);
        LinearLayout metadata=column();TextView caption=label("Now playing",14,secondary,true);metadata.addView(caption,fill());gap(metadata,5);
        track=label("Nothing playing",24,foreground,true);single(track);metadata.addView(track,fill());gap(metadata,5);
        artist=label("Open music player",17,secondary,false);single(artist);metadata.addView(artist,fill());
        details.addView(metadata,new LinearLayout.LayoutParams(0,-2,1));details.setOnClickListener(v->launchShortcut(MUSIC));details.setContentDescription("Open music player");
        player.addView(details,fill());gap(player,12);
        LinearLayout controls=row();LinearLayout prev=iconButton("prev","Previous track",foreground,()->transport("prev"));
        LinearLayout play=row();play.setGravity(Gravity.CENTER);playIcon=glyph("play",night?0xff181818:0xfff8f3ea);play.addView(playIcon,new LinearLayout.LayoutParams(px(25),px(25)));clickable(play,accent,50,()->transport("toggle"));play.setContentDescription("Play or pause");
        LinearLayout next=iconButton("next","Next track",foreground,()->transport("next"));
        controls.addView(prev,weighted(px(44)));gap(controls,7);controls.addView(play,new LinearLayout.LayoutParams(px(49),px(49)));gap(controls,7);controls.addView(next,weighted(px(44)));gap(controls,9);
        View split=new View(this);split.setBackgroundColor(stroke);controls.addView(split,new LinearLayout.LayoutParams(Math.max(1,dp(1)),px(40)));gap(controls,9);
        LinearLayout mute=row();mute.setGravity(Gravity.CENTER);muteIcon=glyph("volume",foreground);mute.addView(muteIcon,new LinearLayout.LayoutParams(px(24),px(24)));gap(mute,7);muteLabel=label("Mute",15,foreground,true);single(muteLabel);mute.addView(muteLabel);clickable(mute,card2,10,this::toggleMute);mute.setContentDescription("Mute or restore media audio");
        controls.addView(mute,new LinearLayout.LayoutParams(px(107),px(44)));player.addView(controls,fill());
        main.addView(player,new LinearLayout.LayoutParams(0,-1,1.11f));root.addView(main,new LinearLayout.LayoutParams(-1,0,1));gap(root,15);
        LinearLayout aa=row();aa.setGravity(Gravity.CENTER);aa.addView(glyph("maps",accent),new LinearLayout.LayoutParams(px(32),px(32)));gap(aa,12);aa.addView(label("Android Auto",24,foreground,true));clickable(aa,card,11,()->launchShortcut(AUTO));aa.setOnLongClickListener(v->{chooseShortcut(AUTO);return true;});
        root.addView(aa,new LinearLayout.LayoutParams(-1,px(54)));gap(root,10);
        tileRow(root,new String[]{"music","maps","video","browser","settings","more"},new String[]{"Music","Maps","Videos","Browser","Settings","More"},
            new Runnable[]{()->launchShortcut(MUSIC),()->launchShortcut(MAPS),()->launchShortcut(VIDEO),()->launchShortcut(BROWSER),this::showSettings,()->showMore(false)},new String[]{MUSIC,MAPS,VIDEO,BROWSER,null,null},90);
        updateClockAndWeather();refreshMedia();resetIdle();
    }
    private void titleBar(String heading,Runnable back){
        LinearLayout line=row();LinearLayout b=iconButton("back","Back",accent,back);line.addView(b,new LinearLayout.LayoutParams(px(54),px(46)));gap(line,12);
        TextView text=label(heading,27,foreground,true);line.addView(text,new LinearLayout.LayoutParams(0,-2,1));root.addView(line,fill());gap(root,12);
    }
    private LinearLayout scrollContent(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);
        LinearLayout items=column();scroll.addView(items,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return items;
    }
    private void showPanel(){
        resetPage("panel");
        LinearLayout head=row();LinearLayout dates=column();addTime(dates,44,20,foreground,false);date=label("",18,secondary,false);dates.addView(date,fill());head.addView(dates,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout settings=iconButton("settings","Launcher settings",accent,this::showSettings);head.addView(settings,new LinearLayout.LayoutParams(px(50),px(46)));gap(head,9);head.addView(iconButton("back","Close panel",accent,this::showHome),new LinearLayout.LayoutParams(px(50),px(46)));
        root.addView(head,fill());gap(root,12);
        tileRow(root,new String[]{"wifi","bluetooth",isMuted()?"mute":"volume","maps",night?"moon":"sun","settings"},new String[]{"Wi-Fi","Bluetooth",isMuted()?"Unmute":"Mute","Android Auto",night?"Day mode":"Night mode","Settings"},
            new Runnable[]{()->settingsIntent(Settings.ACTION_WIFI_SETTINGS),()->settingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS),()->{toggleMute();showPanel();},()->launchShortcut(AUTO),()->{prefs.edit().putString("theme",night?"day":"night").apply();showPanel();},this::showSettings},null,79);
        gap(root,10);
        int brightness=prefs.getInt("brightness",-1);if(brightness<0)try{brightness=Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS)*100/255;}catch(Exception e){brightness=65;}
        slider(root,"sun","Launcher brightness",100,brightness,v->{prefs.edit().putInt("brightness",Math.max(2,v)).apply();brightness(false);});
        int max=audio==null?15:audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);int vol=audio==null?0:audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        slider(root,"volume","Media volume",max,vol,v->{try{if(audio!=null)audio.setStreamVolume(AudioManager.STREAM_MUSIC,v,0);}catch(RuntimeException e){toast("Volume unavailable on this unit");}});
        LinearLayout bar=row();bar.addView(label("Notifications",20,foreground,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView clear=label("Clear all",16,accent,true);clear.setPadding(px(14),px(12),px(14),px(12));clear.setOnClickListener(v->{MediaAccess.clearDismissible();refreshNotifications();});bar.addView(clear);root.addView(bar,fill());
        notifications=scrollContent();refreshNotifications();updateClockAndWeather();
    }
    private interface IntChange{void changed(int value);}
    private void slider(LinearLayout target,String icon,String name,int max,int current,IntChange change){
        LinearLayout r=row();r.addView(glyph(icon,accent),new LinearLayout.LayoutParams(px(31),px(31)));gap(r,12);
        SeekBar seek=new SeekBar(this);seek.setMax(Math.max(1,max));seek.setProgress(Math.max(0,Math.min(max,current)));seek.setProgressTintList(ColorStateList.valueOf(accent));seek.setThumbTintList(ColorStateList.valueOf(accent));seek.setContentDescription(name);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){if(user)change.changed(p);}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        r.addView(seek,new LinearLayout.LayoutParams(0,px(37),1));target.addView(r,fill());
    }
    private String notificationSignature="";
    private void refreshNotifications(){
        if(notifications==null)return;
        StatusBarNotification[] all=MediaAccess.snapshot();
        String usb=storageSummary();StringBuilder signature=new StringBuilder(usb).append(MediaAccess.instance!=null);
        int count=0;
        if(all!=null)for(StatusBarNotification n:all){if(n==null||n.getNotification()==null)continue;Notification no=n.getNotification();if((no.flags&Notification.FLAG_GROUP_SUMMARY)!=0)continue;Bundle x=no.extras;signature.append(n.getKey()).append(n.getPostTime()).append(x==null?"":x.getCharSequence(Notification.EXTRA_TITLE));if(++count>=12)break;}
        String sig=signature.toString();
        if(notifications.getChildCount()>0&&notificationSignature.equals(sig))return;
        notificationSignature=sig;notifications.removeAllViews();
        if(!usb.isEmpty())item(notifications,"usb",usb,"Open File Manager",this::openFiles,null);
        if(MediaAccess.instance==null){item(notifications,"bell","Enable notification access","Optional • also allows music information",this::notificationPermission,null);return;}
        count=0;
        if(all!=null)for(StatusBarNotification n:all){
            if(n==null||getPackageName().equals(n.getPackageName()))continue;Notification no=n.getNotification();if(no==null||(no.flags&Notification.FLAG_GROUP_SUMMARY)!=0)continue;
            Bundle e=no.extras;String title=e==null?"":String.valueOf(e.getCharSequence(Notification.EXTRA_TITLE,""));
            String app=appLabel(n.getPackageName());
            // Show application and title only; no message bodies or notification history stored.
            if(title.trim().isEmpty())title=app;
            final android.app.PendingIntent intent=no.contentIntent;final String pkg=n.getPackageName();
            item(notifications,"bell",title,app,()->{try{if(intent!=null)intent.send();else launchPackage(pkg);}catch(Exception ex){toast("Notification no longer available");}},null);
            if(++count>=12)break;
        }
        if(count==0&&usb.isEmpty())notifications.addView(label("No notifications",17,secondary,false),fill());
    }
    private void showSaver(){
        resetPage("saver");root.setBackgroundColor(Color.BLACK);root.setPadding(px(12),px(12),px(12),px(12));root.setGravity(Gravity.CENTER);
        int dim=0xffa69278;
        LinearLayout center=column();center.setGravity(Gravity.CENTER);addTime(center,115,39,dim,true);
        gap(center,8);date=label("",25,dim,false);date.setGravity(Gravity.CENTER);center.addView(date,fill());gap(center,13);
        LinearLayout w=row();w.setGravity(Gravity.CENTER);weatherIcon=glyph("moon",dim);w.addView(weatherIcon,new LinearLayout.LayoutParams(px(35),px(35)));gap(w,10);temperature=label("",31,dim,true);w.addView(temperature);
        center.addView(w,fill());root.addView(center,fill());updateClockAndWeather();
    }
    private void showSettings(){
        resetPage("settings");titleBar("Settings",this::showHome);LinearLayout list=scrollContent();
        item(list,"moon","Appearance",themeLabel(),()->choice("Appearance",new String[]{"Automatic · sunrise / sunset","Light · day","Dark · night"},new String[]{"auto","day","night"},prefs.getString("theme","auto"),s->{prefs.edit().putString("theme",s).apply();showSettings();}),null);
        int delay=prefs.getInt("saverDelay",120);item(list,"sun","Screensaver",delay==0?"Off":delay+" seconds · tap to wake",()->choice("Screensaver delay",new String[]{"Off","30 seconds","1 minute","2 minutes","5 minutes","10 minutes"},new String[]{"0","30","60","120","300","600"},String.valueOf(delay),s->{prefs.edit().putInt("saverDelay",Integer.parseInt(s)).apply();showSettings();}),null);
        item(list,"moon","Screensaver brightness",prefs.getInt("saverBrightness",12)+"% · black background",()->choice("Screensaver brightness",new String[]{"5%","10%","12%","20%","30%"},new String[]{"5","10","12","20","30"},String.valueOf(prefs.getInt("saverBrightness",12)),s->{prefs.edit().putInt("saverBrightness",Integer.parseInt(s)).apply();showSettings();}),null);
        item(list,"sun","Preview screensaver","Tap anywhere or press Back to return",this::showSaver,null);
        item(list,"cloud","Weather location",place.isEmpty()?"Choose city or use approximate location":place,this::weatherDialog,null);
        item(list,"bell","Music and notification access",MediaAccess.instance==null?"Not granted · optional":"Connected",this::notificationPermission,null);
        item(list,"settings","App shortcuts","Choose the installed app for each button",this::shortcutSettings,null);
        item(list,"sun","Use system brightness","Reset launcher-only brightness override",()->{prefs.edit().putInt("brightness",-1).apply();brightness(false);toast("Using system brightness");},null);
        item(list,"apps","Default Home app","Choose DriveLite after testing",()->settingsIntent(Settings.ACTION_HOME_SETTINGS),null);
        item(list,"settings","Android settings","Wi-Fi, Bluetooth, sound, apps and system controls",()->settingsIntent(Settings.ACTION_SETTINGS),null);
        item(list,"settings","Device information","Android "+Build.VERSION.RELEASE+" · API "+Build.VERSION.SDK_INT+" · "+Build.MODEL, this::deviceInfo,null);
    }
    private void deviceInfo(){
        android.util.DisplayMetrics m=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(m);
        android.app.ActivityManager.MemoryInfo mem=new android.app.ActivityManager.MemoryInfo();
        ((android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mem);
        String message="Model: "+Build.MODEL+"\nAndroid release: "+Build.VERSION.RELEASE+"\nAPI: "+Build.VERSION.SDK_INT+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\nKernel: "+System.getProperty("os.version")+"\nDisplay: "+m.widthPixels+" × "+m.heightPixels+"\nReported total RAM: "+(mem.totalMem/1048576)+" MB\nAvailable: "+(mem.availMem/1048576)+" MB\n\nFirmware fields can be modified by vendors.";
        new AlertDialog.Builder(this).setTitle("DriveLite diagnostics").setMessage(message).setPositiveButton("OK",null).show();
    }
    private String themeLabel(){String t=prefs.getString("theme","auto");return t.equals("day")?"Light":t.equals("night")?"Dark":"Automatic · sunset / sunrise";}
    private interface StringChange{void changed(String value);}
    private void choice(String title,String[] names,String[] values,String current,StringChange change){
        int selected=Arrays.asList(values).indexOf(current);
        new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(names,selected,(d,i)->{d.dismiss();change.changed(values[i]);}).setNegativeButton("Cancel",null).show();
    }
    private void item(LinearLayout list,String icon,String name,String detail,Runnable click,Runnable longClick){
        LinearLayout row=row();row.setPadding(px(12),px(9),px(12),px(9));row.setMinimumHeight(px(59));
        LinearLayout square=row();square.setGravity(Gravity.CENTER);square.setBackground(rounded(card2,9,false));square.addView(glyph(icon,accent),new LinearLayout.LayoutParams(px(26),px(26)));row.addView(square,new LinearLayout.LayoutParams(px(42),px(42)));gap(row,13);
        LinearLayout info=column();TextView title=label(name,19,foreground,true);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);info.addView(title,fill());
        if(detail!=null&&!detail.isEmpty()){gap(info,3);TextView sub=label(detail,14,secondary,false);sub.setMaxLines(2);sub.setEllipsize(TextUtils.TruncateAt.END);info.addView(sub,fill());}
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));clickable(row,card,10,click);if(longClick!=null)row.setOnLongClickListener(v->{longClick.run();return true;});
        LinearLayout.LayoutParams lp=fill();lp.bottomMargin=px(7);list.addView(row,lp);
    }
    private void showMore(boolean hiddenOnly){
        resetPage(hiddenOnly?"hidden":"more");titleBar(hiddenOnly?"Hidden apps":"More",hiddenOnly?()->showMore(false):this::showHome);
        LinearLayout list=scrollContent();
        if(!hiddenOnly){String s=storageSummary();lastStorageSummary=s;item(list,"folder","File Manager",s.isEmpty()?"Internal storage and USB drives":s,this::openFiles,null);item(list,"apps","Hidden apps","Manage apps hidden from this launcher",()->showMore(true),null);}
        TextView loading=label("Loading apps…",17,secondary,false);list.addView(loading,fill());
        int token=drawerToken;
        appWorker.execute(()->{List<AppEntry> apps=listApps();ui.post(()->{
            if(destroyed||token!=drawerToken)return;list.removeView(loading);Set<String> hidden=hiddenApps();int total=0;
            // Render a compact two-column grid without loading heavyweight app icons.
            LinearLayout pair=null;
            for(AppEntry entry:apps){
                if(hidden.contains(entry.pkg)!=hiddenOnly)continue;
                if(total%2==0){pair=row();LinearLayout.LayoutParams p=fill();p.bottomMargin=px(7);list.addView(pair,p);}else gap(pair,8);
                LinearLayout cell=row();cell.setPadding(px(11),px(10),px(11),px(10));
                TextView monogram=label(entry.label.isEmpty()?"?":entry.label.substring(0,entry.label.offsetByCodePoints(0,1)).toUpperCase(Locale.ROOT),22,accent,true);monogram.setGravity(Gravity.CENTER);monogram.setBackground(rounded(card2,9,false));cell.addView(monogram,new LinearLayout.LayoutParams(px(43),px(43)));gap(cell,9);
                TextView title=label(entry.label,18,foreground,true);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);cell.addView(title,new LinearLayout.LayoutParams(0,-2,1));
                clickable(cell,card,10,()->{if(hiddenOnly)appMenu(entry,true);else launchEntry(entry);});cell.setOnLongClickListener(v->{appMenu(entry,hiddenOnly);return true;});
                pair.addView(cell,weighted(px(65)));total++;
            }
            if(total%2==1&&pair!=null){gap(pair,8);pair.addView(new View(this),weighted(px(65)));}
            if(total==0)list.addView(label(hiddenOnly?"No hidden apps":"No launchable apps found",17,secondary,false),fill());
        });});
    }
    private Set<String> hiddenApps(){return new HashSet<>(prefs.getStringSet("hidden",Collections.emptySet()));}
    private void appMenu(AppEntry app,boolean hidden){
        String[] actions={hidden?"Show in More":"Hide from More","Android app info","Open app"};
        new AlertDialog.Builder(this).setTitle(app.label).setItems(actions,(d,i)->{
            if(i==0){Set<String> s=hiddenApps();if(hidden)s.remove(app.pkg);else s.add(app.pkg);prefs.edit().putStringSet("hidden",s).apply();showMore(hidden);}
            if(i==1)open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+app.pkg)));
            if(i==2)launchEntry(app);
        }).setNegativeButton("Cancel",null).show();
    }
    private List<AppEntry> listApps(){
        List<AppEntry> entries=new ArrayList<>();Set<String> seen=new HashSet<>();
        try{
            Intent query=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            PackageManager pm=getPackageManager();
            for(ResolveInfo r:pm.queryIntentActivities(query,0)){
                if(r.activityInfo==null)continue;String pkg=r.activityInfo.packageName;if(getPackageName().equals(pkg)||!seen.add(pkg))continue;
                CharSequence title=r.loadLabel(pm);entries.add(new AppEntry(title==null?pkg:title.toString(),pkg,r.activityInfo.name));
            }
        }catch(RuntimeException ignored){}
        Collections.sort(entries,(a,b)->{int n=a.label.compareToIgnoreCase(b.label);return n!=0?n:a.pkg.compareTo(b.pkg);});return entries;
    }
    private void launchEntry(AppEntry a){
        Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(a.pkg,a.cls);if(!open(i))toast("Cannot open "+a.label);
    }
    private String shortcutName(String key){
        switch(key){case MUSIC:return "Music";case VIDEO:return "Videos";case MAPS:return "Maps";case BROWSER:return "Browser";default:return "Android Auto";}
    }
    private String defaultPackage(String key){
        switch(key){case MUSIC:return "org.schabi.newpipe";case VIDEO:return "com.metrolist.music";case MAPS:return "com.google.android.apps.maps";case BROWSER:return "mark.via.gp";default:return "com.andrerinas.headunitrevived";}
    }
    private String shortcutPackage(String key){return prefs.getString("shortcut_"+key,defaultPackage(key));}
    private void launchShortcut(String key){
        String pkg=shortcutPackage(key);if(launchPackage(pkg))return;
        // OEM builds and forks sometimes use a different package. Try an installed label first.
        if(!prefs.contains("shortcut_"+key))for(AppEntry a:listApps()){
            String label=a.label.toLowerCase(Locale.ROOT);
            boolean match=(key.equals(AUTO)&&(label.contains("headunit revived")||label.contains("open headunit")))||
                (key.equals(MUSIC)&&label.equals("newpipe"))||(key.equals(VIDEO)&&label.equals("metrolist"))||
                (key.equals(BROWSER)&&label.equals("via"))||(key.equals(MAPS)&&label.equals("google maps"));
            if(match){launchEntry(a);return;}
        }
        if(key.equals(MAPS)&&!prefs.contains("shortcut_"+key)&&open(new Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q="))))return;
        new AlertDialog.Builder(this).setTitle(shortcutName(key)+" app not found").setMessage("Install the preferred app or choose another app already on your stereo.")
            .setPositiveButton("Choose app",(d,w)->chooseShortcut(key)).setNegativeButton("Cancel",null).show();
    }
    private void shortcutSettings(){
        String[] keys={MUSIC,VIDEO,MAPS,BROWSER,AUTO};String[] names=new String[keys.length];for(int i=0;i<keys.length;i++)names[i]=shortcutName(keys[i])+" · "+appLabel(shortcutPackage(keys[i]));
        new AlertDialog.Builder(this).setTitle("App shortcuts").setItems(names,(d,i)->chooseShortcut(keys[i])).setNegativeButton("Close",null).show();
    }
    private void chooseShortcut(String key){
        if(destroyed)return;
        final List<AppEntry> apps=listApps();
        if(apps.isEmpty()){toast("No apps available");return;}
        String[] names=new String[apps.size()+1];names[0]="Restore default";for(int i=0;i<apps.size();i++)names[i+1]=apps.get(i).label+"  ·  "+apps.get(i).pkg;
        new AlertDialog.Builder(this).setTitle("Choose "+shortcutName(key)).setItems(names,(d,i)->{
            if(i==0)prefs.edit().remove("shortcut_"+key).apply();else prefs.edit().putString("shortcut_"+key,apps.get(i-1).pkg).apply();toast("Shortcut updated");
        }).setNegativeButton("Cancel",null).show();
    }
    private String appLabel(String pkg){try{PackageManager pm=getPackageManager();return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg,0)));}catch(Exception e){return pkg;}}
    private boolean launchPackage(String pkg){
        try{Intent i=getPackageManager().getLaunchIntentForPackage(pkg);return i!=null&&open(i);}catch(RuntimeException e){return false;}
    }
    private boolean open(Intent intent){try{startActivity(intent);return true;}catch(ActivityNotFoundException|SecurityException e){return false;}}
    private void settingsIntent(String action){if(!open(new Intent(action))&&!open(new Intent(Settings.ACTION_SETTINGS)))toast("Settings unavailable");}
    private void toast(String s){if(!destroyed)Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void notificationPermission(){settingsIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);}
    private void openFiles(){
        String preferred=prefs.getString("fileManager","");
        if(!preferred.isEmpty()&&launchPackage(preferred))return;
        List<AppEntry> candidates=new ArrayList<>();
        for(AppEntry p:listApps()){String n=p.label.toLowerCase(Locale.ROOT);if(n.contains("file manager")||n.contains("file explorer")||n.equals("files")||n.contains("文件管理"))candidates.add(p);}
        if(candidates.size()==1){launchEntry(candidates.get(0));return;}
        if(candidates.size()>1){String[] names=new String[candidates.size()+1];for(int i=0;i<candidates.size();i++)names[i]=candidates.get(i).label;names[names.length-1]="Android file picker";new AlertDialog.Builder(this).setTitle("Open files").setItems(names,(d,i)->{if(i==candidates.size())systemFiles();else{prefs.edit().putString("fileManager",candidates.get(i).pkg).apply();launchEntry(candidates.get(i));}}).show();return;}
        systemFiles();
    }
    private void systemFiles(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        try{startActivityForResult(i,FILE_REQUEST);}catch(RuntimeException e){toast("No file manager detected. Open More and select one.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==FILE_REQUEST && result==RESULT_OK && data!=null&&data.getData()!=null){
            Uri uri=data.getData();String type=getContentResolver().getType(uri);Intent i=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,type==null?"*/*":type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if(!open(i))toast("No installed app can open this file");
        }
    }
    private String storageSummary(){
        if(Build.VERSION.SDK_INT<24)return "";
        try{StorageManager m=(StorageManager)getSystemService(STORAGE_SERVICE);List<String> connected=new ArrayList<>();
            for(StorageVolume v:m.getStorageVolumes())if(v.isRemovable() && (Environment.MEDIA_MOUNTED.equals(v.getState())||Environment.MEDIA_MOUNTED_READ_ONLY.equals(v.getState()))){
                String name=v.getDescription(this);
                if(Build.VERSION.SDK_INT>=30){java.io.File path=v.getDirectory();if(path!=null&&path.getTotalSpace()>0)name+=String.format(Locale.US," · %.1f GB free / %.1f GB",path.getUsableSpace()/1e9,path.getTotalSpace()/1e9);}
                connected.add(name);
            }
            if(!connected.isEmpty())return TextUtils.join(", ",connected)+" connected";
            // USB enumeration requires no device connection. Do not claim a detected drive is mounted.
            android.hardware.usb.UsbManager usb=(android.hardware.usb.UsbManager)getSystemService(USB_SERVICE);
            if(usb!=null)for(android.hardware.usb.UsbDevice d:usb.getDeviceList().values()){
                if(d.getDeviceClass()==android.hardware.usb.UsbConstants.USB_CLASS_MASS_STORAGE)return "USB storage detected · open Files";
                for(int x=0;x<d.getInterfaceCount();x++)if(d.getInterface(x).getInterfaceClass()==android.hardware.usb.UsbConstants.USB_CLASS_MASS_STORAGE)return "USB storage detected · open Files";
            }
            return "";
        }catch(RuntimeException e){return "";}
    }
    private boolean isMuted(){try{return audio==null||audio.getStreamVolume(AudioManager.STREAM_MUSIC)==0||(Build.VERSION.SDK_INT>=23&&audio.isStreamMute(AudioManager.STREAM_MUSIC));}catch(RuntimeException e){return false;}}
    private void toggleMute(){
        if(audio==null)return;
        try{
            int previous=audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            if(isMuted()){
                if(Build.VERSION.SDK_INT>=23)audio.adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_UNMUTE,0);
                audio.setStreamVolume(AudioManager.STREAM_MUSIC,DashboardLogic.restoredVolume(prefs.getInt("previousVolume",5),audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)),0);
            }else{prefs.edit().putInt("previousVolume",previous).apply();audio.setStreamVolume(AudioManager.STREAM_MUSIC,0,0);}
            refreshMute();
        }catch(RuntimeException e){toast("Mute unavailable on this stereo");}
    }
    private void refreshMute(){boolean muted=isMuted();if(muteIcon!=null)muteIcon.kind(muted?"mute":"volume");if(muteLabel!=null)muteLabel.setText(muted?"Unmute":"Mute");}
    private MediaController selectMedia(){
        if(MediaAccess.instance==null)return null;
        try{
            MediaSessionManager m=(MediaSessionManager)getSystemService(MEDIA_SESSION_SERVICE);
            List<MediaController> sessions=m.getActiveSessions(new ComponentName(this,MediaAccess.class));
            MediaController preferred=null,first=null;
            for(MediaController c:sessions){if(c==null)continue;PlaybackState p=c.getPlaybackState();if(p!=null&&p.getState()==PlaybackState.STATE_PLAYING)return c;
                if(first==null)first=c;if(shortcutPackage(MUSIC).equals(c.getPackageName())||shortcutPackage(VIDEO).equals(c.getPackageName()))preferred=c;}
            return preferred!=null?preferred:first;
        }catch(RuntimeException e){return null;}
    }
    private void refreshMedia(){
        if(track==null)return;controller=selectMedia();
        if(controller==null){
            track.setText("Nothing playing");artist.setText(MediaAccess.instance==null?"Enable music access":"Open music player");playIcon.kind("play");
        }else try{
            MediaMetadata meta=controller.getMetadata();String title=meta==null?null:meta.getString(MediaMetadata.METADATA_KEY_TITLE);String a=meta==null?null:meta.getString(MediaMetadata.METADATA_KEY_ARTIST);
            track.setText(title==null||title.isEmpty()?"Music player":title);artist.setText(a==null||a.isEmpty()?appLabel(controller.getPackageName()):a);PlaybackState state=controller.getPlaybackState();playIcon.kind(state!=null&&state.getState()==PlaybackState.STATE_PLAYING?"pause":"play");
        }catch(RuntimeException e){controller=null;track.setText("Music player unavailable");artist.setText("Open music player");playIcon.kind("play");}
        refreshMute();
    }
    private void transport(String action){
        controller=selectMedia();
        if(controller!=null)try{
            MediaController.TransportControls c=controller.getTransportControls();
            if(action.equals("prev"))c.skipToPrevious();else if(action.equals("next"))c.skipToNext();else{PlaybackState s=controller.getPlaybackState();if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING)c.pause();else c.play();}
            ui.postDelayed(()->{if(active&&page.equals("home"))refreshMedia();},350);return;
        }catch(RuntimeException ignored){}
        if(MediaAccess.instance==null){new AlertDialog.Builder(this).setTitle("Music controls").setMessage("Enable optional notification access for playback controls and song details.")
            .setPositiveButton("Enable",(d,i)->notificationPermission()).setNeutralButton("Open music",(d,i)->launchShortcut(MUSIC)).setNegativeButton("Cancel",null).show();}
        else launchShortcut(MUSIC);
    }
    private void updateClockAndWeather(){
        Date now=new Date();boolean mode24=android.text.format.DateFormat.is24HourFormat(this);
        if(clock!=null)clock.setText(DashboardLogic.time(now,mode24));if(ampm!=null){ampm.setText(DashboardLogic.ampm(now,mode24));ampm.setVisibility(mode24?View.GONE:View.VISIBLE);}
        if(date!=null)date.setText(DashboardLogic.date(now));
        if(temperature!=null){
            boolean hasWeather=weatherUpdated>0&&!Double.isNaN(degrees);
            temperature.setText(DashboardLogic.temperature(hasWeather?degrees:Double.NaN)+(hasWeather&&DashboardLogic.stale(now.getTime(),weatherUpdated)?"*":""));
            if(weatherIcon!=null)weatherIcon.kind(DashboardLogic.weatherGlyph(weatherCode,night));
            if(city!=null){
                String detail=place.isEmpty()?"Set weather city":place;
                if(hasWeather){detail+=" · "+DashboardLogic.weather(weatherCode);if(DashboardLogic.stale(now.getTime(),weatherUpdated))detail+=" · Cached";}
                else if(weatherBusy)detail+=" · Updating…";else if(!weatherStatus.isEmpty())detail+=" · "+weatherStatus;
                city.setText(detail);
            }
        }
    }
    private void restoreWeather(){
        place=prefs.getString("place","");lat=Double.longBitsToDouble(prefs.getLong("lat",Double.doubleToLongBits(Double.NaN)));lon=Double.longBitsToDouble(prefs.getLong("lon",Double.doubleToLongBits(Double.NaN)));
        degrees=Double.longBitsToDouble(prefs.getLong("temp",Double.doubleToLongBits(Double.NaN)));weatherCode=prefs.getInt("weatherCode",-1);weatherUpdated=prefs.getLong("weatherUpdated",0);
        sunrise=prefs.getLong("sunrise",0);sunset=prefs.getLong("sunset",0);
    }
    private void setPlace(WeatherClient.Place p){
        place=p.name;lat=p.lat;lon=p.lon;degrees=Double.NaN;weatherCode=-1;weatherUpdated=0;sunrise=0;sunset=0;lastWeatherAttempt=0;weatherStatus="";
        prefs.edit().putString("place",place).putLong("lat",Double.doubleToLongBits(lat)).putLong("lon",Double.doubleToLongBits(lon)).remove("temp").remove("weatherCode").remove("weatherUpdated").remove("sunrise").remove("sunset").apply();
    }
    private void weatherDialog(){
        String summary=place.isEmpty()?"Location not configured":place;
        new AlertDialog.Builder(this).setTitle("Weather · "+summary).setItems(new String[]{"Enter city","Use current approximate location","Refresh weather","Disable weather"},(d,i)->{
            if(weatherBusy||locationBusy){toast("Weather request in progress");return;}
            if(i==0)enterCity();
            if(i==1)requestLocation();
            if(i==2){if(place.isEmpty())enterCity();else maybeWeather(true);}
            if(i==3){setPlace(new WeatherClient.Place("",Double.NaN,Double.NaN));updateClockAndWeather();if(page.equals("settings"))showSettings();}
        }).setNegativeButton("Cancel",null).show();
    }
    private void enterCity(){
        EditText field=new EditText(this);field.setSingleLine(true);field.setHint("e.g. Auraiya");field.setText(place.isEmpty()?"":place.split(",")[0]);field.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle("Enter city").setMessage("Open-Meteo geocoding finds the city. An internet connection is required.").setView(field).setPositiveButton("Find",(d,i)->{
            String value=field.getText().toString().trim();if(value.length()<2){toast("Enter a city name");return;}if(weatherBusy)return;
            weatherBusy=true;updateClockAndWeather();
            weatherWorker.execute(()->{try{WeatherClient.Place p=WeatherClient.city(value);ui.post(()->{if(destroyed)return;weatherBusy=false;if(!active){updateClockAndWeather();return;}new AlertDialog.Builder(this).setTitle("Use this city?").setMessage(p.name).setPositiveButton("Use",(a,b)->{if(destroyed)return;setPlace(p);updateClockAndWeather();maybeWeather(true);if(page.equals("settings"))showSettings();}).setNegativeButton("Cancel",null).show();});}catch(Exception e){ui.post(()->{if(destroyed)return;weatherBusy=false;toast("City lookup failed. Check internet or spelling.");updateClockAndWeather();});}});
        }).setNegativeButton("Cancel",null).show();
    }
    private void requestLocation(){
        if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},LOCATION_REQUEST);return;}
        try{
            locationManager=(LocationManager)getSystemService(LOCATION_SERVICE);
            if(locationManager==null){toast("Location service unavailable");return;}
            Location best=null;
            for(String provider:locationManager.getProviders(true)){try{Location l=locationManager.getLastKnownLocation(provider);if(l!=null && System.currentTimeMillis()-l.getTime()<30*60*1000L && (best==null||l.getTime()>best.getTime()))best=l;}catch(SecurityException ignored){}}
            if(best!=null){useLocation(best);return;}
            if(!locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)){toast("No approximate location provider. Enter a city instead.");return;}
            locationBusy=true;locationListener=new LocationListener(){public void onLocationChanged(Location l){stopLocation();useLocation(l);}public void onStatusChanged(String p,int s,Bundle b){}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){stopLocation();}};
            locationManager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER,locationListener,getMainLooper());ui.postDelayed(locationTimeout,15000L);
        }catch(RuntimeException e){stopLocation();toast("Location unavailable. Enter city instead.");}
    }
    private void stopLocation(){ui.removeCallbacks(locationTimeout);if(locationManager!=null&&locationListener!=null)try{locationManager.removeUpdates(locationListener);}catch(RuntimeException ignored){}locationListener=null;locationBusy=false;}
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==LOCATION_REQUEST){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)requestLocation();else toast("Location denied. You can enter a city.");}}
    private void useLocation(Location loc){
        if(weatherBusy||destroyed)return;final double a=Math.round(loc.getLatitude()*100.0)/100.0,b=Math.round(loc.getLongitude()*100.0)/100.0;
        weatherBusy=true;weatherWorker.execute(()->{
            String name="Local area";
            try{Geocoder g=new Geocoder(this,Locale.ENGLISH);if(Geocoder.isPresent()){List<Address> all=g.getFromLocation(a,b,1);if(all!=null&&!all.isEmpty()){Address x=all.get(0);String n=x.getLocality();if(n==null)n=x.getSubAdminArea();if(n==null)n=x.getAdminArea();if(n!=null)name=n;}}}catch(Exception ignored){}
            final String cityName=name;
            ui.post(()->{if(destroyed)return;weatherBusy=false;setPlace(new WeatherClient.Place(cityName,a,b));maybeWeather(true);if(page.equals("settings"))showSettings();});
        });
    }
    private void maybeWeather(boolean force){
        if(!active||destroyed||weatherBusy||Double.isNaN(lat)||Double.isNaN(lon))return;
        long now=System.currentTimeMillis();
        if(!force&&weatherUpdated>0&&now>=weatherUpdated&&now-weatherUpdated<DashboardLogic.WEATHER_INTERVAL)return;
        if(!force&&lastWeatherAttempt>0&&now>=lastWeatherAttempt&&now-lastWeatherAttempt<DashboardLogic.WEATHER_INTERVAL)return;
        lastWeatherAttempt=now;weatherBusy=true;updateClockAndWeather();final double a=lat,b=lon;
        weatherWorker.execute(()->{
            try{WeatherClient.Reading r=WeatherClient.read(a,b);ui.post(()->{
                if(destroyed)return;weatherBusy=false;degrees=r.temperature;weatherCode=r.code;sunrise=r.sunrise;sunset=r.sunset;weatherUpdated=r.fetched;weatherStatus="";
                prefs.edit().putLong("temp",Double.doubleToLongBits(degrees)).putInt("weatherCode",weatherCode).putLong("sunrise",sunrise).putLong("sunset",sunset).putLong("weatherUpdated",weatherUpdated).apply();
                if(active&&!page.equals("saver")&&calculateNight()!=night)render(page);updateClockAndWeather();
            });}catch(Exception e){ui.post(()->{if(destroyed)return;weatherBusy=false;weatherStatus="Offline";updateClockAndWeather();if(force)toast("Weather unavailable. Check internet.");});}
        });
    }
}
