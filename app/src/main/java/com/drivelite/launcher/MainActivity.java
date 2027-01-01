package com.drivelite.launcher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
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
import android.media.session.PlaybackState;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import java.io.File;
import android.os.*;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * DashCore: landscape-first home activity, Android platform widgets only.
 * Nothing is installed as a system app. No root, OEM MCU commands or background GPS.
 */
public final class MainActivity extends Activity {
    private static final String MUSIC="music", VIDEO="video", MAPS="maps", BROWSER="browser", AUTO="auto";
    private static final int LOCATION_REQUEST=702;
    private static final int BLUETOOTH_REQUEST=704;
    private static final int INSTALL_PERMISSION_REQUEST=705;
    private static final int HOME_ROLE_REQUEST=706;
    private static final int ESSENTIAL_PERMISSION_REQUEST=707;
    private static final int ESSENTIAL_INSTALL_REQUEST=708;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService weatherWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService appWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService updateWorker=Executors.newSingleThreadExecutor();
    private android.content.SharedPreferences prefs;
    private AudioManager audio;
    private LinearLayout root;
    private TextView clock, ampm, date, temperature, city, track, artist, muteLabel, mediaCaption, updateDetail;
    private TextView onlineSource,offlineSource;
    private Glyph weatherIcon, playIcon, muteIcon;
    private Glyph wifiGlyph, bluetoothGlyph, locationGlyph;
    private View wifiTile, bluetoothTile, locationTile;
    private boolean saverNightShown, saverPreview, updateBusy, awaitingInstallPermission;
    private String updateStatus="";
    private AlertDialog updateProgress;
    private boolean updateProgressHidden;
    private MediaMonitor mediaMonitor;
    private JancarMediaClient jancar;
    private int musicGrant=MediaPolicy.ACCESS_UNKNOWN;
    private int observedJancarCapabilities;
    private MediaResume resumeAttempt;
    private String resumePackage="";
    private String mediaFeedback="";
    private final Runnable clearMediaFeedback=()->{mediaFeedback="";refreshMedia();};
    private final Runnable reconcileMedia=this::reconcileMediaNow;
    private UpdateClient.Release availableUpdate;
    private File pendingUpdate;
    private EssentialPolicy.App downloadingEssential,pendingEssential;
    private Future<?> essentialWork;
    private int essentialRequest;
    private String essentialStatus="";
    private MediaController controller;
    private String page="home";
    private boolean active, destroyed, night, weatherBusy, locationBusy;
    private int background, card, card2, foreground, secondary, accent, stroke;
    private float scale=1f;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private long lastWeatherAttempt;
    private double lat=Double.NaN, lon=Double.NaN, degrees=Double.NaN;
    private long sunrise,sunset,weatherUpdated;
    private int weatherCode=-1;
    private String place="",weatherStatus="";
    private int drawerToken=0;
    private static final class AppEntry {
        final String label,pkg,cls;
        AppEntry(String label,String pkg,String cls){this.label=label;this.pkg=pkg;this.cls=cls;}
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(!active||destroyed)return;
        boolean expectedNight=calculateNight();
        if(page.equals("saver")){if(saverNightShown!=saverNight())showSaver();}
        else if(night!=expectedNight)render(page);
        updateClockAndWeather();
        if(page.equals("home")){
            ensureMediaListening();refreshMute();refreshToggles();
        }
        maybeWeather(false);
        // Align clock updates to the next minute, with a light foreground-only status check.
        ui.postDelayed(this, Math.min(page.equals("home")?15000L:60000L,
            60000L-System.currentTimeMillis()%60000L));
    }};
    private final Runnable saver=new Runnable(){public void run(){
        if(active && hasWindowFocus() && page.equals("home") && prefs.getInt("saverDelay",120)>0)showSaver();
    }};
    private final Runnable locationTimeout=new Runnable(){public void run(){
        if(locationBusy){stopLocation();toast("No location fix. Enter a city in Settings.");}
    }};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("drivelite",MODE_PRIVATE);
        migrateMediaShortcuts();
        migrateV05();
        mediaMonitor=new MediaMonitor(this,ui,()->{mediaFeedback="";ui.removeCallbacks(clearMediaFeedback);refreshMedia();});
        jancar=new JancarMediaClient(this,ui,appWorker,()->{mediaFeedback="";ui.removeCallbacks(clearMediaFeedback);refreshMedia();});
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        restoreWeather();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        showHome();
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);saverPreview=false;showHome();}
    @Override protected void onResume(){
        super.onResume();active=true;immersive();finishEssentialIfInstalled();
        musicGrant=MediaAccess.grant(this);MediaAccess.reconnect(this,musicGrant);
        if(page.equals("saver"))exitSaver();else render(page);
        ui.removeCallbacks(tick);ui.post(tick);resetIdle();
        ui.postDelayed(this::offerHomeSetup, 650);
    }
    @Override protected void onPause(){
        active=false;ui.removeCallbacks(tick);ui.removeCallbacks(saver);stopLocation();cancelEssentialDownload();
        stopMediaListening();
        if(updateProgress!=null)updateProgressHidden=true;
        dismissUpdateProgress();
        super.onPause();
    }
    @Override protected void onDestroy(){
        destroyed=true;cancelEssentialDownload();stopMediaListening();dismissUpdateProgress();ui.removeCallbacksAndMessages(null);stopLocation();
        weatherWorker.shutdownNow();appWorker.shutdown();updateWorker.shutdownNow();super.onDestroy();
    }
    @Override public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus){immersive();refreshToggles();resetIdle();ui.postDelayed(this::offerHomeSetup,650);}
        else ui.removeCallbacks(saver);
    }
    @Override public void onBackPressed(){
        if(page.equals("saver"))exitSaver();
        else if(page.equals("hidden")||page.equals("saver_settings")||page.equals("essential"))showSettings();
        else if(!page.equals("home"))showHome();
        else if(!isCurrentHome()){super.onBackPressed();}
    }
    private boolean isCurrentHome(){return HomeSetup.isDefault(this);}
    private void offerHomeSetup(){
        if(!active||destroyed||!page.equals("home")||!hasWindowFocus()||isCurrentHome()
                ||prefs.getBoolean("homeSetupOfferedV4",false))return;
        prefs.edit().putBoolean("homeSetupOfferedV4",true).apply();
        new AlertDialog.Builder(this).setTitle("Make DashCore your Home")
            .setMessage("Choose DashCore as the default Home app so the Home button returns here. Some car stereos may override this selection after a restart.")
            .setPositiveButton("Choose Home",(d,i)->requestHome()).setNegativeButton("Later",null).show();
    }
    private void requestHome(){
        if(!HomeSetup.request(this,HOME_ROLE_REQUEST))toast("Home settings unavailable on this firmware");
    }
    private String homeStatus(){
        if(isCurrentHome())return "Selected · tap to change";
        String pkg=HomeSetup.resolvedPackage(this);
        return "Not selected"+(pkg.isEmpty()?"":" · "+appLabel(pkg))+" · tap to set";
    }
    private void bootAssistSettings(){
        if(Build.VERSION.SDK_INT>=29){
            new AlertDialog.Builder(this).setTitle("Startup assistance")
                .setMessage("This Android version restricts background launches. Choose DashCore as default Home instead.")
                .setPositiveButton("Choose Home",(d,i)->requestHome()).setNegativeButton("Close",null).show();return;
        }
        choice("Startup assist · full boot only",new String[]{"Off","On · attempt once after full boot"},
            new String[]{"off","on"},prefs.getBoolean("bootAssist",false)?"on":"off",s->{
                prefs.edit().putBoolean("bootAssist",s.equals("on")).apply();showSettings();
            });
    }
    /** Native transient system bars; no replacement shade, root or global system changes. */
    private boolean fullscreen(){return page.equals("saver")||prefs==null||prefs.getBoolean("fullscreen",true);}
    private void immersive(){
        boolean hide=fullscreen();
        View decor=getWindow().getDecorView();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setStatusBarColor(hide?Color.BLACK:night||Build.VERSION.SDK_INT<23?0xff101214:background);
        getWindow().setNavigationBarColor(0xff101214);
        if(Build.VERSION.SDK_INT>=30){
            getWindow().setDecorFitsSystemWindows(!hide);
            WindowInsetsController bars=getWindow().getInsetsController();
            if(bars!=null){
                bars.setSystemBarsAppearance(!night&&!hide?WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS:0,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
                if(hide){
                    bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    bars.hide(WindowInsets.Type.systemBars());
                }else bars.show(WindowInsets.Type.systemBars());
                return;
            }
        }
        int flags=View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        if(hide)flags|=View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|
            View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        else if(!night&&Build.VERSION.SDK_INT>=23)flags|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decor.setSystemUiVisibility(flags);
    }
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            if(page.equals("saver")){exitSaver();return true;}
            resetIdle();
        }
        return super.dispatchTouchEvent(e);
    }
    @Override public void onUserInteraction(){super.onUserInteraction();resetIdle();}
    private void resetIdle(){
        ui.removeCallbacks(saver);
        int seconds=prefs==null?0:prefs.getInt("saverDelay",120);
        if(active&&hasWindowFocus()&&page.equals("home")&&seconds>0)ui.postDelayed(saver,seconds*1000L);
    }
    private void sizeScale(){
        android.util.DisplayMetrics m=getResources().getDisplayMetrics();
        float w=m.widthPixels/m.density,h=m.heightPixels/m.density;
        if(fullscreen()){
            android.util.DisplayMetrics real=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(real);
            w=real.widthPixels/real.density;h=real.heightPixels/real.density;
        }else{
            android.util.DisplayMetrics real=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(real);
            int status=getResources().getIdentifier("status_bar_height","dimen","android");
            int nav=getResources().getIdentifier("navigation_bar_height","dimen","android");
            int bars=(status>0?getResources().getDimensionPixelSize(status):dp(24))+(nav>0?getResources().getDimensionPixelSize(nav):dp(24));
            h=Math.min(h,(real.heightPixels-bars)/m.density);
        }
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
    private boolean saverNight(){return DashboardLogic.night("auto",new Date(),sunrise,sunset);}
    private int daySaverBrightness(){return prefs.getInt("saverDayBrightness",45);}
    private int nightSaverBrightness(){return prefs.getInt("saverNightBrightness",prefs.getInt("saverBrightness",12));}
    private void brightness(boolean saverMode){
        WindowManager.LayoutParams w=getWindow().getAttributes();
        int percent=saverMode?DashboardLogic.saverBrightness(saverNight(),daySaverBrightness(),nightSaverBrightness()):-1;
        w.screenBrightness=percent<0?-1f:Math.max(.02f,Math.min(1f,percent/100f));
        getWindow().setAttributes(w);
    }
    private void resetPage(String name){
        if(!name.equals("essential"))cancelEssentialDownload();
        if(!name.equals("home"))stopMediaListening();
        page=name;drawerToken++;sizeScale();palette();brightness(name.equals("saver"));
        clock=ampm=date=temperature=city=track=artist=muteLabel=mediaCaption=updateDetail=null;
        onlineSource=offlineSource=null;
        weatherIcon=playIcon=muteIcon=null;wifiGlyph=bluetoothGlyph=locationGlyph=null;wifiTile=bluetoothTile=locationTile=null;controller=null;
        root=column();root.setBackgroundColor(background);root.setPadding(px(18),px(8),px(18),px(16));
        setContentView(root);immersive();resetIdle();
    }
    private void render(String name){
        switch(name){
            case "more":showMore(false);break;
            case "hidden":showMore(true);break;
            case "settings":showSettings();break;
            case "saver_settings":showSaverSettings();break;
            case "essential":showEssentialApps();break;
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
    private void tileRow(LinearLayout parent,String[] icons,String[] labels,Runnable[] actions,int height){
        LinearLayout line=row();for(int i=0;i<labels.length;i++){
            if(i>0)gap(line,9);LinearLayout t=tile(icons[i],labels[i],actions[i]);line.addView(t,weighted(px(height)));
            if(i==0)t.setOnLongClickListener(v->{chooseMusicPlayer(true);return true;});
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
        saverPreview=false;resetPage("home");
        LinearLayout header=row();
        TextView badge=label(carName(),17,accent,true);badge.setLetterSpacing(.10f);single(badge);
        badge.setPadding(px(10),0,0,0);header.addView(badge,new LinearLayout.LayoutParams(0,-2,1));gap(header,10);
        LinearLayout wifi=iconButton("wifi","Wi-Fi",secondary,this::toggleWifi);
        LinearLayout bt=iconButton("bluetooth","Bluetooth",secondary,this::toggleBluetooth);
        LinearLayout loc=iconButton("location","Location settings",secondary,()->settingsIntent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
        wifiTile=wifi;bluetoothTile=bt;locationTile=loc;
        wifiGlyph=(Glyph)wifi.getChildAt(0);bluetoothGlyph=(Glyph)bt.getChildAt(0);locationGlyph=(Glyph)loc.getChildAt(0);
        wifi.setOnLongClickListener(v->{settingsIntent(Settings.ACTION_WIFI_SETTINGS);return true;});
        bt.setOnLongClickListener(v->{settingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS);return true;});
        header.addView(wifi,new LinearLayout.LayoutParams(px(45),px(38)));gap(header,6);
        header.addView(bt,new LinearLayout.LayoutParams(px(45),px(38)));gap(header,6);
        header.addView(loc,new LinearLayout.LayoutParams(px(45),px(38)));
        refreshToggles();
        root.addView(header,new LinearLayout.LayoutParams(-1,px(40)));gap(root,8);
        LinearLayout main=row();main.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout left=column();left.setGravity(Gravity.CENTER_VERTICAL);left.setPadding(px(13),0,px(7),0);
        addTime(left,83,23,foreground,false);
        date=label("",22,foreground,false);single(date);left.addView(date,fill());gap(left,10);
        LinearLayout w=row();weatherIcon=glyph("cloud",accent);w.addView(weatherIcon,new LinearLayout.LayoutParams(px(43),px(43)));gap(w,10);
        LinearLayout info=column();temperature=label("",28,foreground,true);city=label("",15,secondary,false);city.setMaxLines(2);city.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(temperature,fill());gap(info,3);info.addView(city,fill());
        TextView credit=label("Weather: Open-Meteo.com",11,secondary,false);single(credit);
        credit.setOnClickListener(v->weatherSource());info.addView(credit,fill());w.addView(info,new LinearLayout.LayoutParams(0,-2,1));left.addView(w,fill());
        w.setOnClickListener(v->weatherDialog());w.setContentDescription("Weather and city settings");
        main.addView(left,new LinearLayout.LayoutParams(0,-1,.89f));gap(main,9);
        View divider=new View(this);divider.setBackgroundColor(stroke);main.addView(divider,new LinearLayout.LayoutParams(Math.max(1,dp(1)),-1));gap(main,16);
        LinearLayout player=column();player.setGravity(Gravity.CENTER_VERTICAL);player.setPadding(px(16),px(8),px(16),px(8));player.setBackground(rounded(card,14,false));
        LinearLayout details=row();LinearLayout emblem=row();emblem.setGravity(Gravity.CENTER);emblem.setBackground(rounded(card2,12,false));emblem.addView(glyph("music",accent),new LinearLayout.LayoutParams(px(44),px(44)));details.addView(emblem,new LinearLayout.LayoutParams(px(75),px(75)));gap(details,16);
        LinearLayout metadata=column();LinearLayout sourceRow=row();
        mediaCaption=label("Now playing",14,secondary,true);single(mediaCaption);sourceRow.addView(mediaCaption,new LinearLayout.LayoutParams(0,-2,1));gap(sourceRow,5);
        onlineSource=musicSourceButton("Online",false);offlineSource=musicSourceButton("Offline",true);
        sourceRow.addView(onlineSource,new LinearLayout.LayoutParams(px(68),px(34)));gap(sourceRow,4);
        sourceRow.addView(offlineSource,new LinearLayout.LayoutParams(px(72),px(34)));
        metadata.addView(sourceRow,fill());gap(metadata,5);refreshSourceButtons();
        track=label("Nothing playing",24,foreground,true);single(track);metadata.addView(track,fill());gap(metadata,5);
        artist=label("Open music player",17,secondary,false);single(artist);metadata.addView(artist,fill());
        details.addView(metadata,new LinearLayout.LayoutParams(0,-2,1));details.setOnClickListener(v->openCurrentPlayer());details.setContentDescription("Open music player");
        player.addView(details,fill());gap(player,12);
        LinearLayout controls=row();LinearLayout prev=iconButton("prev","Previous track",foreground,()->transport("prev"));
        LinearLayout play=row();play.setGravity(Gravity.CENTER);playIcon=glyph("play",night?0xff181818:0xfff8f3ea);play.addView(playIcon,new LinearLayout.LayoutParams(px(25),px(25)));clickable(play,accent,50,()->transport("toggle"));play.setContentDescription("Play or pause");
        LinearLayout next=iconButton("next","Next track",foreground,()->transport("next"));
        controls.addView(prev,weighted(px(44)));gap(controls,7);controls.addView(play,new LinearLayout.LayoutParams(px(49),px(49)));gap(controls,7);controls.addView(next,weighted(px(44)));gap(controls,9);
        View split=new View(this);split.setBackgroundColor(stroke);controls.addView(split,new LinearLayout.LayoutParams(Math.max(1,dp(1)),px(40)));gap(controls,9);
        LinearLayout mute=row();mute.setGravity(Gravity.CENTER);muteIcon=glyph("volume",foreground);mute.addView(muteIcon,new LinearLayout.LayoutParams(px(24),px(24)));gap(mute,7);muteLabel=label("Mute",15,foreground,true);single(muteLabel);mute.addView(muteLabel);clickable(mute,card2,10,this::toggleMute);mute.setContentDescription("Mute or restore media audio");
        controls.addView(mute,new LinearLayout.LayoutParams(px(107),px(44)));player.addView(controls,fill());
        main.addView(player,new LinearLayout.LayoutParams(0,-1,1.11f));root.addView(main,new LinearLayout.LayoutParams(-1,0,1));gap(root,15);
        LinearLayout aa=row();aa.setGravity(Gravity.CENTER);aa.addView(glyph("maps",accent),new LinearLayout.LayoutParams(px(32),px(32)));gap(aa,12);aa.addView(label("Android Auto",24,foreground,true));clickable(aa,card,11,()->launchShortcut(AUTO));
        root.addView(aa,new LinearLayout.LayoutParams(-1,px(54)));gap(root,10);
        tileRow(root,new String[]{"music","maps","video","browser","settings","more"},new String[]{"Music","Maps","Videos","Browser","Settings","More"},
            new Runnable[]{this::openSelectedMusic,()->launchShortcut(MAPS),()->launchShortcut(VIDEO),()->launchShortcut(BROWSER),this::showSettings,()->showMore(false)},90);
        updateClockAndWeather();ensureMediaListening();refreshMedia();resetIdle();
    }
    private TextView musicSourceButton(String text,boolean offline){
        TextView button=label(text,13,foreground,true);button.setGravity(Gravity.CENTER);single(button);
        button.setOnClickListener(v->switchMusicSource(offline));button.setFocusable(true);
        return button;
    }
    private void refreshSourceButtons(){
        boolean offline=offlineSelected();
        styleSource(onlineSource,!offline,"Online music · Metrolist");
        styleSource(offlineSource,offline,"Offline music · installed player");
    }
    private void styleSource(TextView button,boolean selected,String description){
        if(button==null)return;
        button.setSelected(selected);button.setTextColor(selected?(night?0xff181818:0xfff8f3ea):foreground);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x33ffffff:0x22000000),
            rounded(selected?accent:card2,8,true),null));
        button.setContentDescription(description+(selected?" · selected":""));
    }
    private void switchMusicSource(boolean offline){
        if(offline){
            try{if(offlinePackage().isEmpty()||getPackageManager().getLaunchIntentForPackage(offlinePackage())==null){chooseOfflinePlayer(false,false);return;}}
            catch(RuntimeException ex){chooseOfflinePlayer(false,false);return;}
        }
        // Explicit source selection is not autoplay; Play resumes the chosen player.
        selectMusic(offline,false);
    }
    private void titleBar(String heading,Runnable back){
        LinearLayout line=row();LinearLayout b=iconButton("back","Back",accent,back);line.addView(b,new LinearLayout.LayoutParams(px(54),px(46)));gap(line,12);
        TextView text=label(heading,27,foreground,true);line.addView(text,new LinearLayout.LayoutParams(0,-2,1));root.addView(line,fill());gap(root,12);
    }
    private LinearLayout scrollContent(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);
        LinearLayout items=column();scroll.addView(items,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return items;
    }
    private WifiManager wifiManager(){return (WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);}
    private BluetoothAdapter bluetoothAdapter(){
        try{BluetoothManager manager=(BluetoothManager)getSystemService(BLUETOOTH_SERVICE);return manager==null?null:manager.getAdapter();}
        catch(RuntimeException e){return null;}
    }
    private boolean bluetoothPermission(){
        return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;
    }
    private int wifiState(){
        try{WifiManager w=wifiManager();if(w==null)return -1;int state=w.getWifiState();
            return state==WifiManager.WIFI_STATE_ENABLED?1:state==WifiManager.WIFI_STATE_DISABLED?0:state==WifiManager.WIFI_STATE_ENABLING||state==WifiManager.WIFI_STATE_DISABLING?2:-1;
        }catch(RuntimeException e){return -1;}
    }
    private int btState(){
        if(!bluetoothPermission())return -1;
        try{BluetoothAdapter b=bluetoothAdapter();if(b==null)return -1;int state=b.getState();
            return state==BluetoothAdapter.STATE_ON?1:state==BluetoothAdapter.STATE_OFF?0:state==BluetoothAdapter.STATE_TURNING_ON||state==BluetoothAdapter.STATE_TURNING_OFF?2:-1;
        }catch(RuntimeException e){return -1;}
    }
    private int locationState(){
        try{LocationManager m=(LocationManager)getSystemService(LOCATION_SERVICE);if(m==null)return -1;
            if(Build.VERSION.SDK_INT>=28)return m.isLocationEnabled()?1:0;
            return Settings.Secure.getInt(getContentResolver(),Settings.Secure.LOCATION_MODE,Settings.Secure.LOCATION_MODE_OFF)!=Settings.Secure.LOCATION_MODE_OFF?1:0;
        }catch(RuntimeException e){return -1;}
    }
    private void paintToggle(Glyph icon,View tile,int state,String name){
        if(icon==null||tile==null)return;
        icon.color(state==1?accent:state==2?foreground:night?0xff7d8185:0xff79736c);
        tile.setContentDescription(name+" "+(state==1?"on":state==0?"off":state==2?"changing":"status unavailable"));
    }
    private void refreshToggles(){
        if(!page.equals("home")||wifiGlyph==null)return;
        paintToggle(wifiGlyph,wifiTile,wifiState(),"Wi-Fi");
        paintToggle(bluetoothGlyph,bluetoothTile,btState(),"Bluetooth");
        paintToggle(locationGlyph,locationTile,locationState(),"Location · opens settings");
    }
    private void refreshToggleSoon(){
        refreshToggles();ui.postDelayed(this::refreshToggles,600);ui.postDelayed(this::refreshToggles,1800);
    }
    private void toggleWifi(){
        int state=wifiState();
        if(state==2){toast("Wi-Fi is changing…");return;}
        if(Build.VERSION.SDK_INT<29&&state>=0)try{
            WifiManager w=wifiManager();if(w!=null&&w.setWifiEnabled(state!=1)){refreshToggleSoon();return;}
        }catch(RuntimeException ignored){}
        if(Build.VERSION.SDK_INT>=29&&open(new Intent(Settings.Panel.ACTION_WIFI)))return;
        settingsIntent(Settings.ACTION_WIFI_SETTINGS);
    }
    private void toggleBluetooth(){
        if(!bluetoothPermission()){
            if(Build.VERSION.SDK_INT>=31){requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},BLUETOOTH_REQUEST);return;}
        }
        int state=btState();if(state==2){toast("Bluetooth is changing…");return;}
        if(Build.VERSION.SDK_INT<33&&state>=0)try{
            BluetoothAdapter b=bluetoothAdapter();if(b!=null&&(state==1?b.disable():b.enable())){refreshToggleSoon();return;}
        }catch(RuntimeException ignored){}
        settingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS);
    }

    private void showSaver(){
        resetPage("saver");root.setBackgroundColor(Color.BLACK);root.setPadding(px(12),px(12),px(12),px(12));root.setGravity(Gravity.CENTER);
        saverNightShown=saverNight();
        int dim=saverNightShown?0xffa69278:0xffeee3d0;
        LinearLayout center=column();center.setGravity(Gravity.CENTER);addTime(center,115,39,dim,true);
        gap(center,8);date=label("",25,dim,false);date.setGravity(Gravity.CENTER);center.addView(date,fill());gap(center,13);
        LinearLayout w=row();w.setGravity(Gravity.CENTER);weatherIcon=glyph("moon",dim);w.addView(weatherIcon,new LinearLayout.LayoutParams(px(35),px(35)));gap(w,10);temperature=label("",31,dim,true);w.addView(temperature);
        center.addView(w,fill());
        TextView source=label("Open-Meteo.com",11,dim,false);source.setGravity(Gravity.CENTER);center.addView(source,fill());
        root.addView(center,fill());updateClockAndWeather();
    }
    private void showSettings(){
        resetPage("settings");titleBar("Settings",this::showHome);LinearLayout list=scrollContent();
        item(list,"moon","Appearance",themeLabel(),()->choice("Appearance",new String[]{"Automatic · sunrise / sunset","Light · day","Dark · night"},new String[]{"auto","day","night"},prefs.getString("theme","auto"),s->{prefs.edit().putString("theme",s).apply();showSettings();}),null);
        item(list,"apps","System bars",fullscreen()?"Auto-hide · swipe from screen edge":"Always visible · firmware fallback",()->choice("System bars",new String[]{"Auto-hide (fullscreen)","Always visible"},new String[]{"auto","visible"},fullscreen()?"auto":"visible",s->{prefs.edit().putBoolean("fullscreen",s.equals("auto")).apply();showSettings();}),null);
        item(list,"maps","Car name",carName(),this::editCarName,null);
        int delay=prefs.getInt("saverDelay",120);
        item(list,"sun","Screensaver",delay==0?"Off":delay+" seconds · brightness & preview",this::showSaverSettings,null);
        item(list,"sun","Brightness","System display settings",()->settingsIntent(Settings.ACTION_DISPLAY_SETTINGS),null);
        item(list,"cloud","Weather location",place.isEmpty()?"Choose city or use approximate location":place,this::weatherDialog,null);
        item(list,"music","Music player",musicSummary(),()->chooseMusicPlayer(false),null);
        item(list,"download","Essential apps","Install official apps · no browser needed",this::showEssentialApps,null);
        item(list,"apps","Hidden apps","Manage apps hidden from More",()->showMore(true),null);
        updateDetail=item(list,"download","Software update",updateDescription(),this::softwareUpdate,null);
        item(list,"apps","Default Home app",homeStatus(),this::requestHome,null);
        item(list,"apps","Startup assist",Build.VERSION.SDK_INT>=29?"Use default Home · OS restriction":prefs.getBoolean("bootAssist",false)?"On · one attempt after full boot":"Off · optional full-boot fallback",this::bootAssistSettings,null);
        item(list,"settings","Android settings","Wi-Fi, Bluetooth, sound, apps and system controls",()->settingsIntent(Settings.ACTION_SETTINGS),null);
        item(list,"settings","Device information","Android "+Build.VERSION.RELEASE+" · API "+Build.VERSION.SDK_INT+" · "+Build.MODEL, this::deviceInfo,null);
    }
    private void showEssentialApps(){
        resetPage("essential");titleBar("Essential apps",this::showSettings);
        LinearLayout list=scrollContent();
        TextView intro=label("Install recommended apps while parked. Downloads use the official publishers; Android asks for confirmation.",14,secondary,false);
        intro.setPadding(px(4),0,px(4),px(10));list.addView(intro,fill());
        for(EssentialPolicy.App app:EssentialPolicy.App.values()){
            boolean installed=EssentialClient.installed(this,app);
            boolean unsupported=Build.VERSION.SDK_INT<app.minApi;
            String detail=app.role+" · "+(installed?(app==EssentialPolicy.App.VANILLA?"Installed · tap to use offline":"Installed · tap to open"):unsupported?"Requires Android API "+app.minApi:
                downloadingEssential==app?"Downloading & verifying… tap to cancel":
                pendingEssential==app?"Ready · tap to install":"Tap to install");
            item(list,"download",app.title,detail,()->essentialAppClicked(app),null);
        }
        if(!essentialStatus.isEmpty()){TextView status=label(essentialStatus,14,secondary,false);status.setPadding(px(4),px(3),px(4),0);list.addView(status,fill());}
    }
    private void essentialAppClicked(EssentialPolicy.App app){
        if(EssentialClient.installed(this,app)){
            if(app==EssentialPolicy.App.VANILLA){selectMusic(true,true,app.pkg);return;}
            if(!launchPackage(app.pkg))toast("Installed app cannot be opened");
            return;
        }
        if(Build.VERSION.SDK_INT<app.minApi){toast("This release requires a newer Android version");return;}
        if(downloadingEssential==app){cancelEssentialDownload();essentialStatus="Download cancelled";showEssentialApps();return;}
        if(downloadingEssential!=null||updateBusy){toast("Wait for the current download or cancel it");return;}
        if(pendingEssential==app&&EssentialClient.installedFile(this).isFile()){offerEssentialInstall(app);return;}
        new AlertDialog.Builder(this).setTitle("Install "+app.title+"?")
            .setMessage("Source: "+app.source()+"\n\n"+(app==EssentialPolicy.App.VIA?
                "The publisher offers a direct APK over HTTPS; a public SHA-256 digest is not supplied. DashCore checks the signed package identity.":
                app==EssentialPolicy.App.VANILLA?"DashCore downloads the pinned F-Droid 1.3.2 APK, checks its exact SHA-256, version and signed package identity. It remains a separate app.":
                "DashCore selects the official stable APK and verifies its published SHA-256 and signed package identity.")+
                "\nAndroid will ask for installation confirmation. Internet and storage are required.")
            .setPositiveButton("Download & install",(d,w)->downloadEssential(app))
            .setNegativeButton("Cancel",null).show();
    }
    private void downloadEssential(EssentialPolicy.App app){
        if(destroyed||!active||!page.equals("essential")||downloadingEssential!=null||updateBusy)return;
        downloadingEssential=app;pendingEssential=null;essentialStatus="";int request=++essentialRequest;
        showEssentialApps();
        essentialWork=updateWorker.submit(()->{
            try{
                EssentialClient.download(getApplicationContext(),app);
                ui.post(()->{
                    if(destroyed||essentialRequest!=request)return;
                    downloadingEssential=null;essentialWork=null;pendingEssential=app;
                    essentialStatus=app.title+" · downloaded";
                    if(active&&page.equals("essential")){showEssentialApps();offerEssentialInstall(app);}
                });
            }catch(Exception ex){
                ui.post(()->{
                    if(destroyed||essentialRequest!=request)return;
                    downloadingEssential=null;essentialWork=null;pendingEssential=null;
                    essentialStatus=ex instanceof SecurityException?"APK verification failed; installation blocked.":
                        "Download failed or APK is incompatible. Check internet, storage and Android version.";
                    if(active&&page.equals("essential"))showEssentialApps();
                });
            }
        });
    }
    private void cancelEssentialDownload(){
        if(downloadingEssential==null)return;
        essentialRequest++;downloadingEssential=null;essentialStatus="Download cancelled";
        if(essentialWork!=null){essentialWork.cancel(true);essentialWork=null;}
    }
    private void offerEssentialInstall(EssentialPolicy.App app){
        if(destroyed||!active||!page.equals("essential")||pendingEssential!=app)return;
        if(EssentialClient.installed(this,app)){pendingEssential=null;showEssentialApps();return;}
        if(!canInstallUpdates()){
            new AlertDialog.Builder(this).setTitle("Allow app installation")
                .setMessage("Android requires permission for DashCore to open its verified download in the package installer. Enable Allow from this source, then return. You can turn this permission off again after installation.")
                .setPositiveButton("Open permission settings",(d,w)->{
                    try{startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),ESSENTIAL_PERMISSION_REQUEST);}
                    catch(RuntimeException e){toast("Installer permission settings unavailable");}
                }).setNegativeButton("Later",null).show();
        }else launchEssentialInstaller();
    }
    private void finishEssentialIfInstalled(){
        if(pendingEssential!=null&&EssentialClient.installed(this,pendingEssential)){
            essentialStatus=pendingEssential.title+(pendingEssential==EssentialPolicy.App.VANILLA?" installed · tap to use offline":" installed");pendingEssential=null;
            EssentialClient.installedFile(this).delete();
        }
    }
    private void launchEssentialInstaller(){
        EssentialPolicy.App app=pendingEssential;
        if(destroyed||!page.equals("essential")||app==null||!EssentialClient.installedFile(this).isFile()||!canInstallUpdates())return;
        if(EssentialClient.installed(this,app)){pendingEssential=null;showEssentialApps();return;}
        Uri uri=UpdateFileProvider.ESSENTIAL_URI;
        Intent installer=new Intent(Intent.ACTION_INSTALL_PACKAGE,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        installer.putExtra(Intent.EXTRA_RETURN_RESULT,true);
        installer.setClipData(ClipData.newRawUri("Essential app",uri));
        try{startActivityForResult(installer,ESSENTIAL_INSTALL_REQUEST);}
        catch(ActivityNotFoundException|SecurityException e){
            Intent fallback=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,UpdateClient.MIME).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            fallback.setClipData(ClipData.newRawUri("Essential app",uri));
            if(!open(fallback))toast("Android package installer unavailable");
        }
    }
    private String installedVersion(){
        try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(Exception e){return "0.6.3";}
    }
    private boolean canInstallUpdates(){
        try{return Build.VERSION.SDK_INT<26||getPackageManager().canRequestPackageInstalls();}
        catch(RuntimeException e){return false;}
    }
    private String updateDescription(){return installedVersion()+" · "+(updateStatus.isEmpty()?"Check GitHub for a newer version":updateStatus);}
    private void updateUi(String status){
        updateStatus=status;
        if(active&&page.equals("settings")&&updateDetail!=null)updateDetail.setText(updateDescription());
    }
    private void showUpdateProgress(){
        if(destroyed||!active||!page.equals("settings"))return;
        if(updateProgress!=null&&updateProgress.isShowing())return;
        updateProgressHidden=false;
        LinearLayout content=row();content.setPadding(dp(24),dp(18),dp(24),dp(18));gap(content,4);
        ProgressBar progress=new ProgressBar(this);progress.setIndeterminate(true);
        content.addView(progress,new LinearLayout.LayoutParams(dp(36),dp(36)));gap(content,16);
        TextView message=new TextView(this);message.setText(updateStatus);message.setTextSize(16);
        content.addView(message,new LinearLayout.LayoutParams(0,-2,1));
        updateProgress=new AlertDialog.Builder(this).setTitle("Software update").setView(content)
            .setNegativeButton("Hide",(d,i)->{updateProgressHidden=true;}).create();
        updateProgress.setOnCancelListener(d->updateProgressHidden=true);
        updateProgress.show();
    }
    private void dismissUpdateProgress(){
        if(updateProgress!=null){updateProgress.dismiss();updateProgress=null;}
    }
    private boolean showUpdateResult(){return active&&!destroyed&&page.equals("settings")&&!updateProgressHidden;}

    private void softwareUpdate(){
        if(downloadingEssential!=null){toast("Finish the app download first");return;}
        if(updateBusy){showUpdateProgress();return;}
        if(pendingUpdate!=null&&pendingUpdate.isFile()){offerInstall();return;}
        if(availableUpdate!=null){offerDownload(availableUpdate);return;}
        String current=installedVersion();updateBusy=true;updateUi("Checking for update…");showUpdateProgress();
        updateWorker.execute(()->{
            try{UpdateClient.Release release=UpdateClient.latest(current);ui.post(()->{
                if(destroyed)return;updateBusy=false;dismissUpdateProgress();availableUpdate=release;
                updateUi(release==null?"Up to date":"Version "+release.version()+" available");
                if(!showUpdateResult())return;
                if(release==null)new AlertDialog.Builder(this).setTitle("DashCore is up to date").setMessage("Installed version "+current).setPositiveButton("OK",null).show();
                else offerDownload(release);
            });}catch(Exception ex){ui.post(()->{if(destroyed)return;updateBusy=false;dismissUpdateProgress();updateUi("Could not check for updates");if(showUpdateResult())updateError("Check internet connection and try again.");});}
        });
    }
    private void offerDownload(UpdateClient.Release release){
        if(!active||destroyed)return;
        new AlertDialog.Builder(this).setTitle("DashCore "+release.version()+" available")
            .setMessage("Installed: "+installedVersion()+"\nNew version: "+release.version()+"\nDownload: "+String.format(Locale.US,"%.0f KB",release.size/1024f)+"\n\nDownload from the official DashCore GitHub release. Android will ask for installation confirmation.")
            .setPositiveButton("Download & install",(d,w)->downloadUpdate(release))
            .setNeutralButton("Release page",(d,w)->open(new Intent(Intent.ACTION_VIEW,Uri.parse(UpdatePolicy.REPO+"/releases/tag/"+release.tag))))
            .setNegativeButton("Later",(d,w)->{availableUpdate=null;}).show();
    }
    private void downloadUpdate(UpdateClient.Release release){
        if(updateBusy||destroyed)return;updateBusy=true;updateUi("Downloading & verifying…");showUpdateProgress();
        updateWorker.execute(()->{
            try{File file=UpdateClient.download(this,release);ui.post(()->{
                if(destroyed)return;updateBusy=false;dismissUpdateProgress();pendingUpdate=file;availableUpdate=release;updateUi("Update verified · ready to install");
                if(showUpdateResult())offerInstall();
            });}catch(Exception ex){ui.post(()->{if(destroyed)return;updateBusy=false;dismissUpdateProgress();pendingUpdate=null;availableUpdate=null;updateUi("Update verification or download failed");
                if(showUpdateResult())updateError(ex instanceof SecurityException?"APK did not match the expected package, checksum or signing certificate. It will not be installed.":"Download failed. Check your connection and retry.");
            });}
        });
    }
    private void updateError(String message){
        new AlertDialog.Builder(this).setTitle("Software update").setMessage(message)
            .setPositiveButton("OK",null)
            .setNeutralButton("Open GitHub Releases",(d,w)->open(new Intent(Intent.ACTION_VIEW,Uri.parse(UpdatePolicy.REPO+"/releases")))).show();
    }
    private void offerInstall(){
        if(pendingUpdate==null||!pendingUpdate.isFile()||destroyed||!active)return;
        if(!canInstallUpdates()){
            new AlertDialog.Builder(this).setTitle("Allow app updates")
                .setMessage("Android requires permission for DashCore to install its verified update. Enable Allow from this source, then return. You can turn this permission off again after the update.")
                .setNegativeButton("Later",null).setPositiveButton("Open permission settings",(d,w)->{
                    try{awaitingInstallPermission=true;startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),INSTALL_PERMISSION_REQUEST);}
                    catch(RuntimeException ex){awaitingInstallPermission=false;updateError("Installer permission settings are unavailable on this firmware.");}
                }).show();
        }else launchUpdateInstaller();
    }
    private void launchUpdateInstaller(){
        if(pendingUpdate==null||!pendingUpdate.isFile())return;
        if(!canInstallUpdates()){offerInstall();return;}
        Uri uri=UpdateFileProvider.URI;
        Intent installer=new Intent(Intent.ACTION_VIEW).setDataAndType(uri,UpdateClient.MIME).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        installer.setClipData(ClipData.newRawUri("DashCore update",uri));
        if(!open(installer)){
            Intent fallback=new Intent(Intent.ACTION_INSTALL_PACKAGE,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            fallback.setClipData(ClipData.newRawUri("DashCore update",uri));
            if(!open(fallback)){updateError("Android package installer is unavailable. Download the release in your browser instead.");return;}
        }
        // Keep the cache APK until the installer has finished reading it.
        pendingUpdate=null;availableUpdate=null;updateStatus="Check GitHub for a newer version";
    }
    private String carName(){return DashboardLogic.carName(prefs.getString("carName",DashboardLogic.DEFAULT_CAR));}
    private void editCarName(){
        EditText input=new EditText(this);input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(32)});
        input.setText(carName());input.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle("Car name").setView(input)
            .setPositiveButton("Save",(d,w)->{prefs.edit().putString("carName",DashboardLogic.carName(input.getText().toString())).apply();showSettings();})
            .setNeutralButton("Reset",(d,w)->{prefs.edit().remove("carName").apply();showSettings();})
            .setNegativeButton("Cancel",null).show();
    }
    private void weatherSource(){
        if(!open(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open-meteo.com/"))))toast("Weather data: Open-Meteo.com · CC BY 4.0");
    }
    private void showSaverSettings(){
        resetPage("saver_settings");titleBar("Screensaver",this::showSettings);LinearLayout list=scrollContent();
        int delay=prefs.getInt("saverDelay",120);
        item(list,"sun","Activation delay",delay==0?"Off":delay+" seconds",()->choice("Screensaver delay",
            new String[]{"Off","30 seconds","1 minute","2 minutes","5 minutes","10 minutes"},
            new String[]{"0","30","60","120","300","600"},String.valueOf(delay),s->{prefs.edit().putInt("saverDelay",Integer.parseInt(s)).apply();showSaverSettings();}),null);
        item(list,"sun","Day brightness",daySaverBrightness()+"%",()->brightnessChoice("Day brightness","saverDayBrightness",daySaverBrightness(),false),null);
        item(list,"moon","Night brightness",nightSaverBrightness()+"%",()->brightnessChoice("Night brightness","saverNightBrightness",nightSaverBrightness(),true),null);
        item(list,"sun","Preview screensaver","Tap anywhere or Back to return",()->{saverPreview=true;showSaver();},null);
    }
    private void exitSaver(){
        boolean preview=saverPreview;saverPreview=false;
        if(preview)showSaverSettings();else showHome();
    }
    private void brightnessChoice(String title,String key,int value,boolean dim){
        String[] names=dim?new String[]{"5%","10%","12%","15%","20%","30%","45%"}:new String[]{"15%","30%","45%","60%","75%","90%","100%"};
        String[] values=dim?new String[]{"5","10","12","15","20","30","45"}:new String[]{"15","30","45","60","75","90","100"};
        choice(title,names,values,String.valueOf(value),s->{prefs.edit().putInt(key,Integer.parseInt(s)).apply();showSaverSettings();});
    }
    private void deviceInfo(){
        android.util.DisplayMetrics m=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(m);
        android.app.ActivityManager.MemoryInfo mem=new android.app.ActivityManager.MemoryInfo();
        ((android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mem);
        String message="Model: "+Build.MODEL+"\nAndroid release: "+Build.VERSION.RELEASE+"\nAPI: "+Build.VERSION.SDK_INT+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\nKernel: "+System.getProperty("os.version")+"\nDisplay: "+m.widthPixels+" × "+m.heightPixels+"\nReported total RAM: "+(mem.totalMem/1048576)+" MB\nAvailable: "+(mem.availMem/1048576)+" MB\n\nFirmware fields can be modified by vendors.";
        long boot=prefs.getLong("lastBootTime",0);
        message+="\n\nDefault Home: "+(isCurrentHome()?"DashCore":HomeSetup.resolvedPackage(this))+
            "\nUptime: "+(SystemClock.elapsedRealtime()/60000)+" min"+
            "\nLast boot event: "+(boot==0?"Not observed":new Date(boot)+" · "+prefs.getString("lastBootResult",""))+ "\nLast update relaunch: "+prefs.getString("lastUpdateRelaunch","Not observed");
        new AlertDialog.Builder(this).setTitle("DashCore diagnostics").setMessage(message).setPositiveButton("OK",null).show();
    }
    private String themeLabel(){String t=prefs.getString("theme","auto");return t.equals("day")?"Light":t.equals("night")?"Dark":"Automatic · sunset / sunrise";}
    private interface StringChange{void changed(String value);}
    private void choice(String title,String[] names,String[] values,String current,StringChange change){
        int selected=Arrays.asList(values).indexOf(current);
        new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(names,selected,(d,i)->{d.dismiss();change.changed(values[i]);}).setNegativeButton("Cancel",null).show();
    }
    private TextView item(LinearLayout list,String icon,String name,String detail,Runnable click,Runnable longClick){
        LinearLayout row=row();row.setPadding(px(12),px(9),px(12),px(9));row.setMinimumHeight(px(59));
        LinearLayout square=row();square.setGravity(Gravity.CENTER);square.setBackground(rounded(card2,9,false));square.addView(glyph(icon,accent),new LinearLayout.LayoutParams(px(26),px(26)));row.addView(square,new LinearLayout.LayoutParams(px(42),px(42)));gap(row,13);
        LinearLayout info=column();TextView title=label(name,19,foreground,true);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);info.addView(title,fill());
        TextView sub=null;
        if(detail!=null&&!detail.isEmpty()){gap(info,3);sub=label(detail,14,secondary,false);sub.setMaxLines(2);sub.setEllipsize(TextUtils.TruncateAt.END);info.addView(sub,fill());}
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));clickable(row,card,10,click);if(longClick!=null)row.setOnLongClickListener(v->{longClick.run();return true;});
        LinearLayout.LayoutParams lp=fill();lp.bottomMargin=px(7);list.addView(row,lp);return sub;
    }
    private void showMore(boolean hiddenOnly){
        resetPage(hiddenOnly?"hidden":"more");titleBar(hiddenOnly?"Hidden apps":"More",hiddenOnly?this::showSettings:this::showHome);
        LinearLayout list=scrollContent();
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
        switch(key){case MUSIC:case VIDEO:return MediaPolicy.defaultMediaPackage(key);case MAPS:return "com.google.android.apps.maps";case BROWSER:return "mark.via.gp";default:return "com.andrerinas.headunitrevived";}
    }
    private void migrateMediaShortcuts(){
        if(prefs.getBoolean("mediaMappingV03",false))return;
        android.content.SharedPreferences.Editor edit=prefs.edit();
        for(String key:new String[]{MUSIC,VIDEO}){
            if(MediaPolicy.legacyDefault(key,prefs.getString("shortcut_"+key,"")))edit.remove("shortcut_"+key);
        }
        edit.putBoolean("mediaMappingV03",true).apply();
    }
    private void migrateV05(){
        if(prefs.getBoolean("settingsV05",false))return;
        String old=prefs.getString("preferredMusicPlayer",prefs.getString("shortcut_music",MediaPolicy.METROLIST));
        SharedPreferences.Editor e=prefs.edit().remove("brightness").remove("preferredMusicPlayer").remove("shortcut_music");
        if(MediaPolicy.isOfflineChoice(old)){
            e.putString("offlinePlayer",old).putBoolean("offlineSelected",true);
        }
        e.putBoolean("settingsV05",true).apply();
    }
    private String shortcutPackage(String key){return prefs.getString("shortcut_"+key,defaultPackage(key));}
    private boolean offlineSelected(){return prefs.getBoolean("offlineSelected",false);}
    private String offlinePackage(){return prefs.getString("offlinePlayer","");}
    private String preferredMusicPackage(){return MediaPolicy.selectedPackage(offlineSelected(),offlinePackage());}
    private boolean jancarSelected(){return JancarPolicy.selected(offlineSelected(),preferredMusicPackage());}
    private String musicSummary(){
        String pkg=preferredMusicPackage();return offlineSelected()?"Offline · "+(pkg.isEmpty()?"Choose player":appLabel(pkg)):"Online · Metrolist";
    }
    private void openSelectedMusic(){
        if(MediaAccess.instance!=null)MediaAccess.instance.cancelHandoff();
        if(offlineSelected()&&offlinePackage().isEmpty()){chooseOfflinePlayer(true,false);return;}
        String pkg=preferredMusicPackage();
        if(launchPackage(pkg))return;
        if(offlineSelected()){chooseOfflinePlayer(true,false);return;}
        for(AppEntry a:listApps())if(a.label.equalsIgnoreCase("Metrolist")){launchEntry(a);return;}
        toast("Install Metrolist, or long-press Music to choose offline");
    }
    private void chooseMusicPlayer(boolean launchAfter){
        ArrayList<String> choices=new ArrayList<>();
        choices.add("Online · Metrolist");choices.add("Offline · "+(offlinePackage().isEmpty()?"Choose installed player":appLabel(offlinePackage())));
        choices.add("Change offline player");
        choices.add("Check offline player compatibility");
        musicGrant=MediaAccess.grant(this);
        choices.add("Music controls access · "+(musicGrant==MediaPolicy.ACCESS_GRANTED?"Granted":musicGrant==MediaPolicy.ACCESS_DENIED?"Not enabled":"Unconfirmed"));
        new AlertDialog.Builder(this).setTitle("Music player")
            .setItems(choices.toArray(new String[0]),(d,i)->{
                if(i==0){selectMusic(false,launchAfter);}
                else if(i==1){if(offlinePackage().isEmpty())chooseOfflinePlayer(launchAfter,false);else selectMusic(true,launchAfter);}
                else if(i==2)chooseOfflinePlayer(launchAfter,false);
                else if(i==3)showOfflineCompatibility();
                else notificationPermission();
            }).setNegativeButton("Cancel",null).show();
    }
    private void selectMusic(boolean offline,boolean launchAfter){selectMusic(offline,launchAfter,offlinePackage());}
    private void selectMusic(boolean offline,boolean launchAfter,String offlinePlayer){
        if(MediaAccess.instance!=null)MediaAccess.instance.cancelHandoff();
        if(resumeAttempt!=null){resumeAttempt.cancel();resumeAttempt=null;resumePackage="";}
        String previous=preferredMusicPackage(),selected=MediaPolicy.selectedPackage(offline,offlinePlayer);
        if(!previous.equals(selected))observedJancarCapabilities=0;
        if(JancarPolicy.PLAYER.equals(previous)&&!previous.equals(selected)&&jancar!=null)jancar.stop(true);
        if(!previous.equals(selected)&&mediaMonitor!=null){
            for(MediaController old:mediaMonitor.sessions())try{
                if(previous.equals(old.getPackageName())){
                    PlaybackState state=old.getPlaybackState();
                    if(MediaResume.starting(state)&&(state.getActions()&(PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE))!=0)
                        old.getTransportControls().pause();
                }
            }catch(RuntimeException ignored){}
        }
        prefs.edit().putString("offlinePlayer",offlinePlayer).putBoolean("offlineSelected",offline).putBoolean("musicSourcePinned",true).apply();
        controller=null;mediaFeedback="";refreshSourceButtons();ensureMediaListening();
        MediaAccess.reconnect(this,musicGrant);
        if(mediaMonitor!=null)mediaMonitor.refresh();refreshMedia();
        if(launchAfter)openSelectedMusic();else if(page.equals("settings"))showSettings();
    }
    /** Show identifiable local music apps first. Never silently assume a vendor package. */
    private void chooseOfflinePlayer(boolean launchAfter,boolean all){
        List<AppEntry> apps=listApps();ArrayList<AppEntry> candidates=new ArrayList<>();
        for(AppEntry a:apps){
            if(!MediaPolicy.isOfflineChoice(a.pkg))continue;
            if(all||EssentialPolicy.VANILLA_PKG.equals(a.pkg)||MediaPolicy.likelyOfflineLabel(a.label))candidates.add(a);
        }
        if(candidates.isEmpty()&&!all){chooseOfflinePlayer(launchAfter,true);return;}
        if(candidates.isEmpty()){recommendedOfflinePlayer();return;}
        String[] names=new String[candidates.size()+(all?1:2)];
        for(int i=0;i<candidates.size();i++)names[i]=candidates.get(i).label+" · "+candidates.get(i).pkg;
        if(!all)names[candidates.size()]="Show other installed apps…";
        names[names.length-1]="Recommended: Vanilla Music";
        new AlertDialog.Builder(this).setTitle("Choose offline music player").setItems(names,(d,i)->{
            if(i==names.length-1){recommendedOfflinePlayer();return;}
            if(i==candidates.size()){chooseOfflinePlayer(launchAfter,true);return;}
            selectMusic(true,launchAfter,candidates.get(i).pkg);
        }).setNegativeButton("Cancel",null).show();
    }
    private void recommendedOfflinePlayer(){
        if(EssentialClient.installed(this,EssentialPolicy.App.VANILLA)){
            new AlertDialog.Builder(this).setTitle("Use Vanilla Music?")
                .setMessage("Select the installed offline player and open its library.")
                .setPositiveButton("Use player",(d,w)->selectMusic(true,true,EssentialPolicy.VANILLA_PKG))
                .setNegativeButton("Cancel",null).show();
        }else{
            showEssentialApps();
            essentialAppClicked(EssentialPolicy.App.VANILLA);
        }
    }
    private int advertisedCapabilities(MediaController c){
        try{
            MediaMetadata m=c.getMetadata();PlaybackState state=c.getPlaybackState();
            long actions=state==null?0:state.getActions();
            return MusicCompatibility.capabilities(m!=null&&!TextUtils.isEmpty(m.getString(MediaMetadata.METADATA_KEY_TITLE)),
                state!=null&&state.getState()!=PlaybackState.STATE_NONE&&state.getState()!=PlaybackState.STATE_ERROR,
                (actions&(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PLAY_PAUSE))!=0,
                (actions&(PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE))!=0,
                (actions&PlaybackState.ACTION_SKIP_TO_PREVIOUS)!=0,(actions&PlaybackState.ACTION_SKIP_TO_NEXT)!=0);
        }catch(RuntimeException e){return 0;}
    }
    private void showOfflineCompatibility(){
        String pkg=offlinePackage();
        boolean installed=false;
        try{installed=!pkg.isEmpty()&&getPackageManager().getLaunchIntentForPackage(pkg)!=null;}catch(RuntimeException ignored){}
        musicGrant=MediaAccess.grant(this);
        List<MediaController> sessions=installed&&mediaMonitor!=null?mediaMonitor.snapshot():null;
        int flags=0;boolean detected=false,vendorObserved=false;
        if(sessions!=null)for(MediaController c:sessions)try{
            if(pkg.equals(c.getPackageName())){
                detected=true;int candidate=advertisedCapabilities(c);
                if(Integer.bitCount(candidate)>Integer.bitCount(flags))flags=candidate;
            }
        }catch(RuntimeException ignored){}
        if(JancarPolicy.PLAYER.equals(pkg)&&!MusicCompatibility.has(flags,MusicCompatibility.COMPLETE)&&observedJancarCapabilities!=0){
            flags=observedJancarCapabilities;detected=true;vendorObserved=true;
        }
        String summary;
        if(!installed)summary="Choose an installed offline player, or install Vanilla Music.";
        else if(!detected)summary=sessions==null&&musicGrant==MediaPolicy.ACCESS_DENIED&&!JancarPolicy.PLAYER.equals(pkg)?
            "Music access is disabled. Enable it, start a song, then check again.":
            "No active compatible session detected. Start a local song, return Home, then check again. Some factory players only support opening their own app.";
        else {
            summary=(vendorObserved?"Jancar · last observed on Home":MusicCompatibility.rating(flags)==MusicCompatibility.READY?"Compatible actions advertised":"Partial support detected")
                +"\n\nSong details: "+capabilityLabel(flags,MusicCompatibility.TITLE)
                +"\nPlayback state: "+capabilityLabel(flags,MusicCompatibility.STATE)
                +"\nPlay / Pause: "+capabilityLabel(flags,MusicCompatibility.PLAY|MusicCompatibility.PAUSE)
                +"\nPrevious / Next: "+capabilityLabel(flags,MusicCompatibility.PREVIOUS|MusicCompatibility.NEXT)
                +"\n\nTry controls on Home while parked. Detection does not guarantee the player executes every action.";
        }
        final boolean needsAccess=installed&&!detected&&sessions==null&&musicGrant==MediaPolicy.ACCESS_DENIED&&!JancarPolicy.PLAYER.equals(pkg);
        final boolean canOpen=installed;
        new AlertDialog.Builder(this).setTitle(installed?"Compatibility · "+appLabel(pkg):"Offline music compatibility")
            .setMessage(summary)
            .setPositiveButton(needsAccess?"Enable access":canOpen?"Open player":"Choose player",(d,w)->{
                if(needsAccess)notificationPermission();else if(canOpen)launchPackage(pkg);else chooseOfflinePlayer(false,false);
            })
            .setNeutralButton("Change player",(d,w)->chooseOfflinePlayer(false,false))
            .setNegativeButton("Vanilla Music",(d,w)->recommendedOfflinePlayer()).show();
    }
    private String capabilityLabel(int flags,int required){return MusicCompatibility.has(flags,required)?"Detected":"Not detected";}
    private void launchShortcut(String key){
        if(key.equals(MUSIC)){openSelectedMusic();return;}
        String pkg=shortcutPackage(key);if(launchPackage(pkg))return;
        // Fall back to the documented apps' common labels on OEM variants.
        for(AppEntry a:listApps()){
            String label=a.label.toLowerCase(Locale.ROOT);
            boolean match=(key.equals(AUTO)&&(label.contains("headunit revived")||label.contains("open headunit")))||
                (key.equals(VIDEO)&&label.equals("newpipe"))||(key.equals(BROWSER)&&label.equals("via"))||
                (key.equals(MAPS)&&(label.equals("google maps")||label.equals("maps")));
            if(match){launchEntry(a);return;}
        }
        if(key.equals(MAPS)&&open(new Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q="))))return;
        new AlertDialog.Builder(this).setTitle(shortcutName(key)+" app not found")
            .setMessage("Install the corresponding app, or open an installed app from More.")
            .setPositiveButton("More",(d,w)->showMore(false)).setNegativeButton("Cancel",null).show();
    }
    private String appLabel(String pkg){try{PackageManager pm=getPackageManager();return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg,0)));}catch(Exception e){return pkg;}}
    private boolean launchPackage(String pkg){
        try{Intent i=getPackageManager().getLaunchIntentForPackage(pkg);return i!=null&&open(i);}catch(RuntimeException e){return false;}
    }
    private boolean open(Intent intent){try{startActivity(intent);return true;}catch(ActivityNotFoundException|SecurityException e){return false;}}
    private void settingsIntent(String action){if(!open(new Intent(action))&&!open(new Intent(Settings.ACTION_SETTINGS)))toast("Settings unavailable");}
    private void toast(String s){if(!destroyed)Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void notificationPermission(){settingsIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==HOME_ROLE_REQUEST){toast(isCurrentHome()?"DashCore is default Home":"Home selection unchanged");return;}
        if(request==ESSENTIAL_PERMISSION_REQUEST){
            if(canInstallUpdates()&&pendingEssential!=null&&page.equals("essential"))launchEssentialInstaller();
            else toast("Allow app installation, then tap the app again.");
            return;
        }
        if(request==ESSENTIAL_INSTALL_REQUEST){
            finishEssentialIfInstalled();
            if(pendingEssential!=null)essentialStatus="Installation not completed · tap app to retry";
            if(active&&page.equals("essential"))showEssentialApps();
            return;
        }
        if(request==INSTALL_PERMISSION_REQUEST){
            awaitingInstallPermission=false;
            if(pendingUpdate!=null&&canInstallUpdates())launchUpdateInstaller();
            else toast("Allow app installation, then tap Software update again.");
            return;
        }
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
    private void ensureMediaListening(){
        if(!active||destroyed||!page.equals("home")||mediaMonitor==null)return;
        if(jancar!=null){if(jancarSelected())jancar.start();else jancar.stop();}
        int before=musicGrant;musicGrant=MediaAccess.grant(this);
        if(musicGrant==MediaPolicy.ACCESS_DENIED){
            if(mediaMonitor.isListening()){mediaMonitor.stop();refreshMedia();}
        }else if(!mediaMonitor.isListening())mediaMonitor.start();
        else if(!mediaMonitor.isSubscribed())mediaMonitor.refresh();
        if(before!=musicGrant)refreshMedia();
    }
    private boolean needsMusicPermission(){
        return MediaPolicy.promptForAccess(musicGrant,mediaMonitor!=null&&mediaMonitor.isListening());
    }
    private String noSessionHint(boolean cached){
        if(jancarSelected())return jancar!=null&&jancar.connecting()?"Connecting to local music…":jancar!=null&&jancar.ready()?"Tap Play for local music":"Open local music player";
        if(needsMusicPermission())return "Enable music access";
        if(preferredMusicPackage().isEmpty())return "Choose offline music player";
        if(offlineSelected())return "Open player · check compatibility in Settings";
        if(mediaMonitor!=null&&!mediaMonitor.isListening())return "Music access reconnecting · tap Play";
        return cached?"Press Play to resume":appLabel(preferredMusicPackage())+" · press Play";
    }
    private void stopMediaListening(){
        if(jancar!=null)jancar.stop();
        if(mediaMonitor!=null)mediaMonitor.stop();
        if(resumeAttempt!=null){resumeAttempt.cancel();resumeAttempt=null;}
        resumePackage="";mediaFeedback="";ui.removeCallbacks(clearMediaFeedback);ui.removeCallbacks(reconcileMedia);
    }
    private MediaController selectMedia(){
        if(mediaMonitor==null)return null;
        MediaController best=null;int rank=-1;
        String preferred=preferredMusicPackage(),last=prefs.getString("lastPlayer","");
        for(MediaController c:mediaMonitor.sessions())try{
            PlaybackState state=c.getPlaybackState();MediaMetadata meta=c.getMetadata();
            boolean playing=MediaResume.playing(state),starting=MediaResume.starting(state)&&!playing;
            boolean hasSong=meta!=null&&!TextUtils.isEmpty(meta.getString(MediaMetadata.METADATA_KEY_TITLE));
            int r=MediaPolicy.rankForSource(c.getPackageName(),preferred,last,playing,starting,hasSong,jancarSelected()||prefs.getBoolean("musicSourcePinned",false));
            if(r>rank){rank=r;best=c;}
        }catch(RuntimeException ignored){}
        return best;
    }
    private void openCurrentPlayer(){
        if(controller!=null&&launchPackage(controller.getPackageName()))return;
        openSelectedMusic();
    }
    private void openPreferredPlayer(String pkg){
        if(!TextUtils.isEmpty(pkg)&&launchPackage(pkg))return;
        openSelectedMusic();
    }
    private void rememberMedia(String pkg,String title,String name){
        if(TextUtils.isEmpty(title))return;
        if(pkg.equals(prefs.getString("lastPlayer",""))&&title.equals(prefs.getString("lastTitle",""))&&name.equals(prefs.getString("lastArtist","")))return;
        prefs.edit().putString("lastPlayer",pkg).putString("lastTitle",title).putString("lastArtist",name).apply();
    }
    private void refreshMedia(){
        if(track==null||!page.equals("home")||destroyed)return;
        controller=selectMedia();
        if(resumeAttempt!=null){
            for(MediaController c:mediaMonitor.sessions()){
                if(resumeAttempt==null)break;
                resumeAttempt.observe(c);
            }
            if(resumeAttempt!=null){
                mediaCaption.setText("Starting player…");
                artist.setText("Resuming "+appLabel(resumePackage));playIcon.kind("play");refreshMute();return;
            }
        }
        if(controller==null&&jancarSelected()&&jancar!=null&&jancar.hasLocal()){
            String title=jancar.title(),name=jancar.artist();
            if(jancar.playing())rememberMedia(JancarPolicy.PLAYER,title,name);
            observedJancarCapabilities=MusicCompatibility.capabilities(!title.isEmpty(),jancar.stateKnown(),
                jancar.stateKnown(),jancar.stateKnown(),jancar.stateKnown(),jancar.stateKnown());
            mediaCaption.setText(!jancar.stateKnown()?"Local music":jancar.playing()?"Now playing":jancar.playState()==JancarPolicy.PAUSED?"Paused":"Stopped");
            track.setText(title.isEmpty()?"Local music":title);
            artist.setText(!mediaFeedback.isEmpty()?mediaFeedback:name.isEmpty()?appLabel(JancarPolicy.PLAYER):name);
            playIcon.kind(jancar.playing()?"pause":"play");refreshMute();return;
        }
        if(controller==null){
            String last=prefs.getString("lastPlayer",""),title=prefs.getString("lastTitle","");
            boolean cached=last.equals(preferredMusicPackage())&&!title.isEmpty();
            mediaCaption.setText(cached?"Last played":"Now playing");
            track.setText(cached?title:"Nothing playing");
            artist.setText(!mediaFeedback.isEmpty()?mediaFeedback:noSessionHint(cached));
            playIcon.kind("play");
        }else try{
            MediaMetadata meta=controller.getMetadata();String title=meta==null?null:meta.getString(MediaMetadata.METADATA_KEY_TITLE);String name=meta==null?null:meta.getString(MediaMetadata.METADATA_KEY_ARTIST);
            String pkg=controller.getPackageName(),displayArtist=TextUtils.isEmpty(name)?appLabel(pkg):name;
            PlaybackState state=controller.getPlaybackState();boolean playing=MediaResume.playing(state),starting=MediaResume.starting(state)&&!playing;
            if(playing)rememberMedia(pkg,title,displayArtist);
            mediaCaption.setText(starting?"Buffering…":playing?"Now playing":"Paused");
            track.setText(TextUtils.isEmpty(title)?appLabel(pkg):title);
            artist.setText(mediaFeedback.isEmpty()?displayArtist:mediaFeedback);
            playIcon.kind(playing||starting?"pause":"play");
        }catch(RuntimeException e){
            controller=null;mediaCaption.setText("Now playing");track.setText("Music player unavailable");artist.setText("Open music player");playIcon.kind("play");
        }
        refreshMute();
    }
    private void reconcileMediaNow(){
        if(active&&!destroyed&&page.equals("home")&&mediaMonitor!=null){ensureMediaListening();mediaMonitor.refresh();}
    }
    private void reconcileSoon(){
        ui.removeCallbacks(reconcileMedia);
        ui.postDelayed(reconcileMedia,300);ui.postDelayed(reconcileMedia,1200);
    }
    private void feedback(String message){
        mediaFeedback=message;ui.removeCallbacks(clearMediaFeedback);refreshMedia();
        ui.postDelayed(clearMediaFeedback,1800);
    }
    private void transport(String action){
        if(resumeAttempt!=null){toast("Starting music player…");return;}
        if(MediaAccess.instance!=null)MediaAccess.instance.cancelHandoff();
        ensureMediaListening();MediaAccess.reconnect(this,musicGrant);
        // Fresh registry snapshot on a user tap; no dependence on NLS instance.
        if(mediaMonitor!=null)mediaMonitor.refresh();
        controller=selectMedia();
        String preferred=preferredMusicPackage();
        boolean offline=offlineSelected();
        if(controller!=null)try{
            MediaController.TransportControls c=controller.getTransportControls();
            PlaybackState state=controller.getPlaybackState();
            long actions=state==null?0:state.getActions();
            long expected=action.equals("prev")?PlaybackState.ACTION_SKIP_TO_PREVIOUS:
                action.equals("next")?PlaybackState.ACTION_SKIP_TO_NEXT:
                MediaResume.starting(state)?PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE:
                PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PLAY_PAUSE;
            // Old local players may advertise a session but not transport actions.
            if(offline&&(actions&expected)==0){
                if(MediaButtons.session(controller,preferred,action)){feedback("Command sent…");reconcileSoon();return;}
            }else{
                if(action.equals("prev")){c.skipToPrevious();feedback("Previous track…");}
                else if(action.equals("next")){c.skipToNext();feedback("Next track…");}
                else if(MediaResume.starting(state)){c.pause();feedback("Pausing…");}
                else{startResume(controller.getPackageName(),controller);return;}
                reconcileSoon();return;
            }
        }catch(RuntimeException ignored){}
        if(preferred.isEmpty()){chooseOfflinePlayer(true,false);return;}
        if(jancarSelected()){
            if(jancar!=null&&jancar.command(action,result->{
                if(!active||destroyed||!page.equals("home")||!jancarSelected())return;
                if(result==JancarMediaClient.SENT){feedback("Command sent…");}
                else if(result==JancarMediaClient.NOT_LOCAL&&action.equals("toggle"))openPreferredPlayer(preferred);
                else if(result==JancarMediaClient.WAIT_STATE)feedback("Waiting for local music state");
                else feedback("Use local music player");
            }))return;
            if(action.equals("toggle"))openPreferredPlayer(preferred);
            else feedback("Open local music player first");
            return;
        }
        // For an OEM player without a session, try its own exported media endpoint.
        // An accepted command is not proof of actual playback, so do not fake metadata.
        if(offline&&MediaButtons.send(this,preferred,action)){
            feedback("Command sent · player controls");reconcileSoon();return;
        }
        if(offline&&needsMusicPermission()){showOfflineCompatibility();return;}
        if(needsMusicPermission()){
            new AlertDialog.Builder(this).setTitle("Music controls").setMessage("Enable optional notification access for playback controls and song details.")
                .setPositiveButton("Enable",(d,i)->notificationPermission()).setNeutralButton("Open music",(d,i)->openPreferredPlayer(preferred)).setNegativeButton("Cancel",null).show();return;
        }
        if(offline){
            // A vendor player may expose neither public interface. Keep its working shortcut.
            if(action.equals("toggle")){
                toast("Opening local player · dashboard controls not available");
                openPreferredPlayer(preferred);
            }else showOfflineCompatibility();
            return;
        }
        if(!action.equals("toggle")){toast("Press Play to start the music player");return;}
        // Preserve the working online cold-resume path.
        if(openForResume(preferred))return;
        startResume(preferred,null);
    }
    private boolean openForResume(String pkg){
        if(!launchPackage(pkg))return false;
        MediaAccess access=MediaAccess.instance;
        if(access!=null)access.requestHandoff(pkg);
        toast("Opening "+appLabel(pkg)+" to resume playback…");
        return true;
    }
    private void startResume(String pkg,MediaController existing){
        resumePackage=pkg;
        resumeAttempt=new MediaResume(this,ui,pkg,started->{
            resumeAttempt=null;resumePackage="";
            if(!active||destroyed||!page.equals("home"))return;
            if(started){mediaFeedback="";refreshMedia();}
            else{
                refreshMedia();toast("Opening player to restore its queue…");
                // Arm only after a successful, user-initiated launch of the exact player.
                if(!openForResume(pkg))openSelectedMusic();
            }
        });
        refreshMedia();if(resumeAttempt!=null)resumeAttempt.start(existing);
        reconcileSoon();
    }
    private void updateClockAndWeather(){
        Date now=new Date();boolean mode24=android.text.format.DateFormat.is24HourFormat(this);
        if(clock!=null)clock.setText(DashboardLogic.time(now,mode24));if(ampm!=null){ampm.setText(DashboardLogic.ampm(now,mode24));ampm.setVisibility(mode24?View.GONE:View.VISIBLE);}
        if(date!=null)date.setText(DashboardLogic.date(now));
        if(temperature!=null){
            boolean hasWeather=weatherUpdated>0&&!Double.isNaN(degrees);
            temperature.setText(DashboardLogic.temperature(hasWeather?degrees:Double.NaN)+(hasWeather&&DashboardLogic.stale(now.getTime(),weatherUpdated)?"*":""));
            if(weatherIcon!=null)weatherIcon.kind(DashboardLogic.weatherGlyph(weatherCode,page.equals("saver")?saverNightShown:night));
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
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==LOCATION_REQUEST){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)requestLocation();else toast("Location denied. You can enter a city.");}
        else if(request==BLUETOOTH_REQUEST){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)toggleBluetooth();else settingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS);}}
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
