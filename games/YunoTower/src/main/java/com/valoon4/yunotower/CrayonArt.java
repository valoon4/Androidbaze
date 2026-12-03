package com.valoon4.yunotower;

import android.graphics.*;
import java.util.Random;

/** Cached hand-drawn, wax-crayon inspired art. No simulation state or hitboxes. */
final class CrayonArt {
    static final int PAPER=0xFFFFF3D5, INK=0xFF493831, GREEN=0xFF8EC94C,
            ORANGE=0xFFF19A38, BLUE=0xFF65BCD4, PURPLE=0xFFA47AD2;
    private static final Paint P=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    final Bitmap[] aliens=new Bitmap[4];
    final Bitmap[][] towers=new Bitmap[LevelOne.TOWER_COUNT+1][4];
    final Bitmap pad, capsule, specialCapsule, portal, gunShot, slowShot;
    final Bitmap tutorialFrame,tutorialPortal,tutorialPad;
    CrayonArt(android.content.Context context) {
        for(int i=0;i<4;i++) aliens[i]=alien(i%2==1,i>=2);
        for(int t=1;t<=LevelOne.TOWER_COUNT;t++) for(int l=1;l<=3;l++) towers[t][l]=tower(t,l);
        pad=make(c->{box(c,7,10,57,55,7,0xFFCAB896,11); line(c,10,48,53,47,0xFF917C65,2);});
        Bitmap fallback=make(c->{
            box(c,15,3,49,61,12,0xFF87C7D9,30);
            box(c,19,10,45,46,9,0xFFC6ECED,31);
            oval(c,26,15,38,28,0xFFF2C4A0,32);
            box(c,25,29,39,43,5,0xFF8EA8BA,33);
            line(c,23,12,22,25,0xFFFEFFF6,2.5f);
            line(c,24,52,40,52,INK,2);
        });
        capsule=load(context,R.drawable.cryo_standard,fallback);
        specialCapsule=load(context,R.drawable.cryo_special,fallback);
        portal=make(c->{
            box(c,2,7,62,57,9,0xFFBE9CDD,40);
            oval(c,10,11,54,53,0xFF65507D,41);
            oval(c,17,17,47,47,0xFFC6A1E3,42);
            line(c,21,24,42,37,PAPER,2);
            line(c,22,40,43,20,PAPER,2);
        });
        gunShot=make(c->oval(c,10,10,54,54,0xFFEAB84C,51));
        slowShot=make(c->{oval(c,9,9,55,55,BLUE,52);line(c,32,14,32,50,PAPER,3);line(c,14,32,50,32,PAPER,3);});
        // Cropped from the approved mockup; the station bay is empty and pods are drawn live.
        Bitmap atlas=load(context,R.drawable.tutorial_atlas,null);
        if(atlas!=null && atlas.getWidth()==204 && atlas.getHeight()==95) {
            tutorialFrame=Bitmap.createBitmap(atlas,0,0,128,95);
            tutorialPortal=Bitmap.createBitmap(atlas,128,0,44,59);
            tutorialPad=Bitmap.createBitmap(atlas,172,0,32,29);
        } else { tutorialFrame=null; tutorialPortal=portal; tutorialPad=null; }
    }
    private static Bitmap load(android.content.Context context,int id,Bitmap fallback) {
        BitmapFactory.Options options=new BitmapFactory.Options(); options.inScaled=false;
        Bitmap image=BitmapFactory.decodeResource(context.getResources(),id,options);
        return image==null?fallback:image;
    }
    private interface Draw { void draw(Canvas c); }
    private static Bitmap make(Draw f) {
        Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b); c.scale(2,2); f.draw(c); return b;
    }
    static void sprite(Canvas c,Bitmap b,float l,float t,float r,float bot) {
        P.setStyle(Paint.Style.FILL); P.setAlpha(255);
        c.drawBitmap(b,null,new RectF(l,t,r,bot),P);
    }
    static void line(Canvas c,float x,float y,float x2,float y2,int col,float width) {
        P.setColor(col); P.setStyle(Paint.Style.STROKE); P.setStrokeCap(Paint.Cap.ROUND);
        P.setStrokeWidth(width); c.drawLine(x,y,x2,y2,P); P.setStyle(Paint.Style.FILL);
    }
    private static Path poly(float... pts) {
        Path p=new Path(); p.moveTo(pts[0],pts[1]); for(int i=2;i<pts.length;i+=2)p.lineTo(pts[i],pts[i+1]);p.close();return p;
    }
    private static void wax(Canvas c,Path p,int color,int seed) {
        P.setColor(color); P.setStyle(Paint.Style.FILL); c.drawPath(p,P);
        RectF bounds=new RectF();p.computeBounds(bounds,true);
        c.save();c.clipPath(p);
        Random r=new Random(seed);
        int n=(int)(bounds.width()*bounds.height()/8)+12;
        for(int i=0;i<n;i++) {
            float x=bounds.left+r.nextFloat()*bounds.width(), y=bounds.top+r.nextFloat()*bounds.height();
            int col=i%3==0?0x55FFF9DD:0x263E3028;
            line(c,x,y,x+2+r.nextFloat()*9,y-2-r.nextFloat()*5,col,.6f+r.nextFloat()*1.3f);
        }
        c.restore();
        P.setStyle(Paint.Style.STROKE);P.setStrokeJoin(Paint.Join.ROUND);
        P.setStrokeWidth(2.5f);P.setColor(INK);c.drawPath(p,P);
        P.setStrokeWidth(.8f);P.setColor(0x88493831);
        c.save();c.translate(.9f,-.5f);c.drawPath(p,P);c.restore();
        P.setStyle(Paint.Style.FILL);
    }
    private static void oval(Canvas c,float l,float t,float r,float b,int col,int seed) {
        Path p=new Path();p.addOval(l,t,r,b,Path.Direction.CW);wax(c,p,col,seed);
    }
    private static void box(Canvas c,float l,float t,float r,float b,float rad,int col,int seed) {
        Path p=new Path();p.addRoundRect(l,t,r,b,rad,rad,Path.Direction.CW);wax(c,p,col,seed);
    }
    private static Bitmap alien(boolean fast,boolean slowed) {
        return make(c->{
            int color=slowed?BLUE:fast?ORANGE:GREEN;
            if(fast) {
                wax(c,poly(7,28,19,20,7,8,31,16,39,4,43,16,56,24,59,38,48,51,43,61,34,51,19,57,21,45,5,44,15,34),color,101);
            } else {
                oval(c,13,5,24,19,color,102);oval(c,40,4,51,19,color,103);
                oval(c,8,40,22,57,color,104);oval(c,23,46,36,61,color,105);
                oval(c,39,44,52,59,color,106);oval(c,8,10,56,53,color,107);
            }
            oval(c,23,18,53,46,0xFFFFFCF2,108);
            oval(c,34,23,49,41,0xFF7951B0,109);
            oval(c,39,26,48,39,INK,110);
            P.setColor(Color.WHITE);c.drawCircle(40,28,2.6f,P);
            if(fast)line(c,24,20,52,29,INK,3.8f);
        });
    }
    private static Bitmap tower(int type,int tier) {
        return make(c->{
            int[] colors={0,0xFF91A4A4,BLUE,PURPLE,0xFFE88036,0xFFC64F38,0xFF9DDEF2,0xFF7FA43C,0xFF7470C9,0xFFB5A33B};
            int col=colors[type];
            box(c,5,27,59,58,8,0xFFBDAA8D,200);
            box(c,12,17,52,50,9,col,201+type);
            if(type==1) {
                for(int i=0;i<tier;i++){
                    float x=32+(i-(tier-1)/2f)*12;
                    box(c,x-4,3,x+4,30,3,0xFF7F9090,210+i);
                    line(c,x-2,7,x+2,7,INK,3);
                }
            } else if(type==2) {
                oval(c,18,4,46,34,0xFFC0EAF2,220);
                for(int i=0;i<3;i++){
                    double a=i*Math.PI/3;
                    float dx=(float)Math.cos(a)*11,dy=(float)Math.sin(a)*11;
                    line(c,32-dx,19-dy,32+dx,19+dy,0xFF398BAF,2.2f);
                }
            } else if(type==LevelOne.ELECTRIC) {
                box(c,28,5,36,32,3,0xFF8075A1,230);
                for(int i=0;i<tier+1;i++) oval(c,17,7+i*7,47,16+i*7,col,231+i);
                oval(c,27,1,37,11,0xFFE6D3FF,236);
            } else if(type==LevelOne.FIRE) {
                wax(c,poly(18,30,18,16,27,19,32,2,39,14,46,8,49,26,40,35),0xFFFF8733,250);
                wax(c,poly(27,30,30,16,38,25,40,32),0xFFFFD75B,251);
            } else if(type==LevelOne.ROCKET) {
                wax(c,poly(19,31,19,14,32,2,45,14,45,31,38,27,26,27),0xFFE8E1D2,252);
                line(c,20,19,44,19,0xFFC64F38,4);
            } else if(type==LevelOne.ICE) {
                wax(c,poly(17,21,32,2,47,21,32,39),0xFFC6F3FF,253);
                line(c,32,5,32,35,0xFF51AFC9,3);
            } else if(type==LevelOne.POISON) {
                box(c,23,4,41,12,2,INK,254);
                oval(c,16,10,48,38,0xFF8FCA4D,255);
            } else if(type==LevelOne.TIME) {
                oval(c,15,3,49,37,0xFFE3D9FF,257);
                line(c,32,20,32,9,INK,3);line(c,32,20,42,24,INK,3);
            } else if(type==LevelOne.AMP) {
                wax(c,poly(32,2,48,19,40,19,40,34,24,34,24,19,16,19),0xFFFFDF73,258);
            }
            for(int i=0;i<tier;i++)oval(c,19+i*11,43,25+i*11,49,0xFFFFDB7B,240+i);
        });
    }
    static void hudPanel(Canvas c,float l,float t,float r,float b) {
        float cut=Math.min(9,(b-t)/3);
        Path shape=poly(l+cut,t,r-cut,t,r,t+cut,r,b-cut,r-cut,b,l+cut,b,l,b-cut,l,t+cut);
        P.setStyle(Paint.Style.FILL);P.setColor(0xFF101A32);c.drawPath(shape,P);
        P.setShader(new LinearGradient(l,t,l,b,0xFF244C72,0xFF071A37,Shader.TileMode.CLAMP));
        c.drawPath(shape,P);P.setShader(null);
        P.setStyle(Paint.Style.STROKE);P.setStrokeWidth(3.2f);P.setColor(0xFF273D68);c.drawPath(shape,P);
        P.setStrokeWidth(1.3f);P.setColor(0xFF55DDF8);c.drawPath(shape,P);P.setStyle(Paint.Style.FILL);
    }
    static Bitmap tutorialBoard(float[][][] routes) {
        Bitmap b=Bitmap.createBitmap(1280,720,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b);c.scale(2,2);
        P.setStyle(Paint.Style.FILL);
        P.setShader(new LinearGradient(0,0,620,360,0xFFF9B95F,0xFFFFD18B,Shader.TileMode.CLAMP));
        c.drawRect(0,0,640,360,P);P.setShader(null);
        Random r=new Random(122);
        for(int i=0;i<3200;i++){
            float x=r.nextFloat()*640,y=r.nextFloat()*360;
            line(c,x,y,x+2+r.nextFloat()*6,y-2, i%3==0?0x18A65A37:0x20FFF2B0,.65f);
        }
        // Quiet border scenery, clear of the actual road, pads, station and HUD.
        for(float[] p:new float[][]{{22,58},{63,71},{335,64},{18,303},{59,323},{328,310},{370,329},{601,327}}){
            float x=p[0],y=p[1],w=10+r.nextFloat()*12,h=8+r.nextFloat()*9;
            wax(c,poly(x-w,y,x-w*.6f,y-h,x+w*.35f,y-h*1.1f,x+w,y-h*.15f,x+w*.7f,y+h*.45f,x-w*.5f,y+h*.5f),0xFFAB7656,(int)(x+y));
            wax(c,poly(x-w*.6f,y-h,x+w*.35f,y-h*1.1f,x+w,y-h*.15f,x-w*.2f,y-h*.1f),0xFFD49D6C,(int)(x+y+9));
            if(((int)x)%2==0){
                oval(c,x+w-2,y+2,x+w+10,y+13,0xFF648A37,(int)x);
                oval(c,x+w+3,y-1,x+w+15,y+9,0xFF87A744,(int)y);
            }
        }
        float y=routes[0][0][1], end=routes[0][1][0];
        // Straight road, with an unobstructed centerline from portal to docking bay.
        P.setColor(0xFF392D41);c.drawRect(0,y-25,end,y+25,P);
        P.setColor(0xFFC9D2D7);c.drawRect(0,y-22,end,y+22,P);
        P.setColor(0xFF9C9290);c.drawRect(0,y-18,end,y+18,P);
        line(c,0,y-19,end,y-19,0xFFE6F3F4,1.3f);
        line(c,0,y+19,end,y+19,0xFFE6F3F4,1.3f);
        for(float x=4;x<end-8;x+=19) line(c,x,y,Math.min(x+10,end),y,0xFFF9F2D9,2.2f);
        return b;
    }
    static Bitmap board(float[][][] routes) {
        Bitmap b=Bitmap.createBitmap(1280,720,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b);c.scale(2,2);c.drawColor(PAPER);
        for(int y=39;y<360;y+=18)line(c,0,y,640,y,0x22659BB0,.65f);
        Random r=new Random(42);
        for(int i=0;i<4500;i++){
            float x=r.nextFloat()*640,y=38+r.nextFloat()*322;
            line(c,x,y,x+2+r.nextFloat()*6,y-2,0x0C7C5734,.8f);
        }
        Path path=new Path();
        for(float[][] route:routes) {
            path.moveTo(route[0][0],route[0][1]);
            for(int i=1;i<route.length;i++)path.lineTo(route[i][0],route[i][1]);
        }
        P.setStrokeJoin(Paint.Join.ROUND);P.setStrokeCap(Paint.Cap.ROUND);P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(36);P.setColor(0xFF826B56);c.drawPath(path,P);
        P.setStrokeWidth(32);P.setColor(0xFFCDBB9E);c.drawPath(path,P);
        P.setStrokeWidth(25);P.setColor(0xFFE4D1AF);c.drawPath(path,P);
        P.setStrokeWidth(1.7f);P.setColor(0x66826B56);
        P.setPathEffect(new DashPathEffect(new float[]{8,7},0));c.drawPath(path,P);P.setPathEffect(null);P.setStyle(Paint.Style.FILL);
        return b;
    }
    static void panel(Canvas c,float l,float t,float r,float b,int col) {
        P.setColor(INK);P.setStyle(Paint.Style.FILL);c.drawRoundRect(l,t,r,b,6,6,P);
        P.setColor(col);c.drawRoundRect(l+1.5f,t+1.5f,r-1.5f,b-1.5f,5,5,P);
    }
}
