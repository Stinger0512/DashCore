package com.drivelite.launcher;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Small native Canvas icons; neither bitmap packs nor a font library are required. */
final class Glyph extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); String kind; int color;
    Glyph(Context c, String kind, int color) { super(c); this.kind=kind; this.color=color; setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
    void kind(String k) { if (!kind.equals(k)) {kind=k;invalidate();} }
    void color(int value) { if(color!=value){color=value;invalidate();} }
    private void line(Canvas c,float a,float b,float d,float e){c.drawLine(a,b,d,e,p);}
    private void path(Canvas c,float... pts){Path q=new Path();q.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)q.lineTo(pts[i],pts[i+1]);c.drawPath(q,p);}
    private void polygon(Canvas c,float... pts){Path q=new Path();q.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)q.lineTo(pts[i],pts[i+1]);q.close();p.setStyle(Paint.Style.FILL);c.drawPath(q,p);p.setStyle(Paint.Style.STROKE);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float s=Math.min(getWidth(),getHeight())/32f;c.save();c.translate((getWidth()-32*s)/2,(getHeight()-32*s)/2);c.scale(s,s);p.setColor(color);p.setStrokeWidth(2.1f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
        switch(kind){
        case "moon": {
          Path m=new Path();m.moveTo(20,3);m.cubicTo(6,1,0,14,8,24);m.cubicTo(13,30,24,29,29,20);m.cubicTo(17,23,10,11,20,3);m.close();p.setStyle(Paint.Style.FILL);c.drawPath(m,p);break;
        }
        case "browser": c.drawCircle(16,16,13,p);c.drawOval(10,3,22,29,p);line(c,3,16,29,16);break;
        case "more":p.setStyle(Paint.Style.FILL);for(int x=6;x<=26;x+=10)c.drawCircle(x,16,2.2f,p);break;
        case "wifi":c.drawArc(new RectF(0,3,32,35),225,90,false,p);c.drawArc(new RectF(7,10,25,28),225,90,false,p);c.drawArc(new RectF(12,15,20,23),225,90,false,p);p.setStyle(Paint.Style.FILL);c.drawCircle(16,24,2,p);break;
        case "bluetooth":path(c,11,7,23,22,16,28,16,4,23,10,11,25);break;
        case "location": {
          Path pin=new Path();pin.moveTo(16,29);pin.cubicTo(12,23,5,18,5,13);pin.cubicTo(5,0,27,0,27,13);pin.cubicTo(27,18,20,23,16,29);pin.close();c.drawPath(pin,p);c.drawCircle(16,13,4,p);break;
        }
        case "download":path(c,16,4,16,22,9,15);line(c,16,22,23,15);path(c,4,21,4,28,28,28,28,21);break;
        case "bell":path(c,6,23,10,18,10,12,13,7,19,7,22,12,22,18,26,23,6,23);c.drawArc(new RectF(12,22,20,30),0,180,false,p);break;
        case "mute": case "volume":path(c,4,12,10,12,17,6,17,26,10,20,4,20,4,12);if(kind.equals("mute")){line(c,21,12,29,20);line(c,29,12,21,20);}else{c.drawArc(new RectF(8,8,26,24),-55,110,false,p);c.drawArc(new RectF(5,3,32,29),-55,110,false,p);}break;
        case "usb":path(c,16,28,16,4,12,8);line(c,16,4,20,8);path(c,16,22,8,16,8,11);c.drawCircle(8,9,2,p);path(c,16,18,24,13,24,8);c.drawRect(22,4,26,8,p);c.drawCircle(16,28,2,p);break;
        case "folder":path(c,3,9,12,9,16,13,29,13,29,26,3,26,3,9);break;
        case "back":path(c,19,6,9,16,19,26);break;
        case "maps": polygon(c,16,3,28,27,16,22,4,27);break;
        case "music": path(c,12,24,12,7,26,4,26,20);line(c,12,12,26,9);c.drawOval(5,20,12,26,p);c.drawOval(19,16,26,22,p);break;
        case "video":c.drawRoundRect(new RectF(3,6,29,26),4,4,p);polygon(c,13,10,22,16,13,22);break;
        case "apps":for(int y=4;y<=18;y+=14)for(int x=4;x<=18;x+=14)c.drawRoundRect(new RectF(x,y,x+10,y+10),2,2,p);break;
        case "settings":c.drawCircle(16,16,9,p);c.drawCircle(16,16,3.5f,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;line(c,16+(float)Math.cos(a)*10,16+(float)Math.sin(a)*10,16+(float)Math.cos(a)*14,16+(float)Math.sin(a)*14);}break;
        case "prev":polygon(c,6,16,22,6,22,26);line(c,5,6,5,26);break;
        case "next":polygon(c,26,16,10,6,10,26);line(c,27,6,27,26);break;
        case "play":polygon(c,10,5,27,16,10,27);break;
        case "pause":p.setStrokeWidth(5);line(c,11,7,11,25);line(c,21,7,21,25);break;
        case "sun":c.drawCircle(16,16,6.4f,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;line(c,16+(float)Math.cos(a)*10,16+(float)Math.sin(a)*10,16+(float)Math.cos(a)*14,16+(float)Math.sin(a)*14);}break;
        case "rain": case "snow": case "cloud":
          Path q=new Path();q.moveTo(8,22);q.cubicTo(0,22,1,10,10,11);q.cubicTo(11,2,24,1,25,13);q.cubicTo(34,13,33,22,25,22);q.close();c.drawPath(q,p);if(kind.equals("rain")){line(c,10,25,8,29);line(c,18,25,16,29);line(c,26,25,24,29);}else if(kind.equals("snow")){c.drawCircle(9,27,1,p);c.drawCircle(17,29,1,p);c.drawCircle(24,27,1,p);}break;
        case "refresh": c.drawArc(new RectF(5,5,27,27),-55,310,false,p);path(c,25,3,25,11,17,11);break;
        default: c.drawCircle(16,16,11,p);break;
        }c.restore();
    }
}
