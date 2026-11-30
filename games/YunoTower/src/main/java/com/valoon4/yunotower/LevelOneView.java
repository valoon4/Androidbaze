package com.valoon4.yunotower;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

final class LevelOneView extends View {
    private static final float MAP_W=640f, MAP_H=360f;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape=new Path();
    private final LevelOne sim;
    private final Runnable waveReady;
    private final Runnable ended;
    private boolean running, reported, choosing;
    private long lastFrame;
    private int playbackSpeed=1;
    LevelOneView(Context context,int level,boolean slowUnlocked,boolean electricUnlocked,Runnable ended,Runnable waveReady) {
        super(context); this.sim=new LevelOne(level,slowUnlocked,electricUnlocked); this.ended=ended; this.waveReady=waveReady; setBackgroundColor(0xFF202020);
    }
    boolean won() { return sim.won(); }
    int cycleSpeed() {
        playbackSpeed=playbackSpeed==4?1:playbackSpeed*2;
        return playbackSpeed;
    }
    void startWave() { sim.start(); invalidate(); }
    void resume() {
        if(running || sim.finished()) return;
        running=true; lastFrame=SystemClock.uptimeMillis(); invalidate();
    }
    void pause() { running=false; }
    @Override protected void onDetachedFromWindow() { pause(); super.onDetachedFromWindow(); }
    private float scale() { return Math.min(getWidth()/MAP_W,getHeight()/MAP_H); }
    private void drawRoute(Canvas c) {
        float[][] route=sim.route;
        shape.reset(); shape.moveTo(route[0][0],route[0][1]);
        for(int i=1;i<route.length;i++) shape.lineTo(route[i][0],route[i][1]);
        paint.setColor(0xFF777777); paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(34); paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND); c.drawPath(shape,paint);
        paint.setStyle(Paint.Style.FILL);
    }
    private void drawAlien(Canvas c,LevelOne.Alien a) {
        float x=a.x,y=a.y;
        c.save();
        if(a.boss) c.scale(1.7f,1.7f,x,y);
        shape.reset();
        if(a.fast) {
            shape.moveTo(x,y-10); shape.lineTo(x+8,y); shape.lineTo(x,y+9); shape.lineTo(x-8,y);
        } else {
            shape.moveTo(x,y-10); shape.lineTo(x+9,y-3);
            shape.lineTo(x+6,y+9); shape.lineTo(x-6,y+9); shape.lineTo(x-9,y-3);
        }
        shape.close();
        paint.setColor(a.slowRemaining>0?0xFF49C7E9:a.fast?0xFFFF9933:0xFF77CC44);
        c.drawPath(shape,paint);
        paint.setColor(Color.WHITE); c.drawCircle(x,y-2,4,paint);
        paint.setColor(Color.BLACK); c.drawCircle(x+1,y-2,2,paint);
        paint.setColor(0xFFAA3333); c.drawRect(x-9,y-15,x+9,y-12,paint);
        paint.setColor(0xFF66DD55); c.drawRect(x-9,y-15,x-9+18f*a.hp/a.maxHp,y-12,paint);
        c.restore();
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction()==MotionEvent.ACTION_DOWN) return true;
        if(event.getAction()!=MotionEvent.ACTION_UP) return true;
        performClick();
        if(choosing || sim.finished() || scale()<=0) return true;
        float s=scale();
        float x=(event.getX()-(getWidth()-MAP_W*s)/2)/s;
        float y=(event.getY()-(getHeight()-MAP_H*s)/2)/s;
        for(int i=0;i<sim.pads.length;i++) {
            float[] p=sim.pads[i];
            if(Math.abs(x-p[0])<=19 && Math.abs(y-p[1])<=19) {
                showTowerMenu(i);
                break;
            }
        }
        return true;
    }
    private void showTowerMenu(int pad) {
        choosing=true;
        AlertDialog.Builder builder=new AlertDialog.Builder(getContext());
        if(sim.towers[pad]==LevelOne.EMPTY) {
            String[] options=sim.electricUnlocked
                    ? new String[]{"Kugelturm – 100 $","Slow-Turm – 100 $","Elektroturm – 150 $"}
                    : sim.slowUnlocked ? new String[]{"Kugelturm – 100 $","Slow-Turm – 100 $"}
                    : new String[]{"Kugelturm – 100 $"};
            builder.setTitle("Turm auswählen").setItems(options,(d,which)->{
                if(!sim.build(pad,which+1)) noMoney();
            });
        } else {
            boolean gun=sim.towers[pad]==LevelOne.GUN;
            boolean electric=sim.towers[pad]==LevelOne.ELECTRIC;
            int tier=sim.tiers[pad], cost=sim.upgradeCost(pad);
            String sell="Verkaufen – +"+sim.sellValue(pad)+" $";
            builder.setTitle((gun?"Kugelturm":electric?"Elektroturm":"Slow-Turm")+" – Stufe "+tier);
            builder.setMessage(gun
                    ? "Schaden: "+tier+" | Reichweite: "+(int)LevelOne.GUN_RANGE[tier]
                        +" | Intervall: "+LevelOne.GUN_INTERVAL[tier]+" s"
                    : electric ? "1 Schaden je Treffer | ganze Map | bis zu "+LevelOne.ELECTRIC_TARGETS[tier]+" Aliens | "+LevelOne.ELECTRIC_INTERVALS[tier]+" s"
                    : "0 Schaden | "+Math.round(100*(1-LevelOne.SLOW_FACTORS[tier]))+" % langsamer für "+LevelOne.SLOW_DURATIONS[tier]+" s | Reichweite "+(int)LevelOne.SLOW_RANGES[tier]);
            // Use dialog buttons because a message and list cannot be displayed together reliably.
            if(cost>0) builder.setPositiveButton("Upgrade – "+cost+" $",(d,w)->{
                if(!sim.upgrade(pad)) noMoney();
            });
            builder.setNeutralButton(sell,(d,w)->sim.sell(pad));
        }
        AlertDialog dialog=builder.setNegativeButton("Abbrechen",null).create();
        dialog.setOnDismissListener(d->{choosing=false; lastFrame=SystemClock.uptimeMillis(); invalidate();});
        dialog.show();
    }
    private void noMoney() {
        android.widget.Toast.makeText(getContext(),"Nicht genug Geld",android.widget.Toast.LENGTH_SHORT).show();
    }
    @Override public boolean performClick() { super.performClick(); return true; }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        if(running) {
            long now=SystemClock.uptimeMillis();
            boolean wasStarted=sim.started();
            if(!choosing) {
                float dt=Math.min(.05f,(now-lastFrame)/1000f);
                for(int i=0;i<playbackSpeed && sim.started() && !sim.finished();i++) sim.advance(dt);
            }
            if(wasStarted && !sim.started() && !sim.finished()) post(waveReady);
            lastFrame=now;
        }
        float s=scale(); if(s<=0) return;
        c.save(); c.translate((getWidth()-MAP_W*s)/2,(getHeight()-MAP_H*s)/2); c.scale(s,s);
        paint.setColor(0xFF31412D); c.drawRect(0,38,MAP_W,MAP_H,paint);
        drawRoute(c);
        paint.setColor(0xFF999999); c.drawRect(0,53,26,99,paint);
        paint.setColor(0xFF555555);
        boolean spiral=sim.level==2 || sim.level==3;
        boolean doubleCurve=sim.level>=4;
        if(doubleCurve) c.drawRect(550,150,630,250,paint);
        else c.drawRect(270,spiral?175:145,410,spiral?231:237,paint);
        for(int i=0;i<sim.capsules();i++) {
            float x=doubleCurve?560+(i%2)*34:280+(i%5)*24;
            float y=doubleCurve?155+(i/2)*19:spiral?180+(i/5)*25:154+(i/5)*37;
            paint.setColor(0xFF49C7E9);
            c.drawRect(x,y,x+(doubleCurve?24:17),y+(doubleCurve?15:spiral?20:29),paint);
        }
        for(int i=0;i<sim.pads.length;i++) {
            float x=sim.pads[i][0],y=sim.pads[i][1];
            paint.setColor(sim.towers[i]==LevelOne.ELECTRIC?0xFFBB88FF:sim.towers[i]==LevelOne.SLOW?0xFF49C7E9:sim.towers[i]==LevelOne.GUN?0xFFAAAAAA:0xFF555555);
            c.drawRect(x-15,y-15,x+15,y+15,paint);
            if(sim.towers[i]!=LevelOne.EMPTY) {
                paint.setColor(0xFF222222); c.drawRect(x-5,y-19,x+5,y+5,paint);
                paint.setColor(Color.BLACK); paint.setTextSize(11);
                c.drawText((sim.towers[i]==LevelOne.SLOW?"S":sim.towers[i]==LevelOne.ELECTRIC?"E":"")+sim.tiers[i],x-7,y+12,paint);
            } else {
                paint.setColor(sim.canBuild(i)?Color.WHITE:0xFF999999);
                c.drawRect(x-8,y-2,x+8,y+2,paint);
                c.drawRect(x-2,y-8,x+2,y+8,paint);
            }
        }
        for(LevelOne.Alien a:sim.aliens) if(a.active) drawAlien(c,a);
        for(LevelOne.Bullet b:sim.bullets) {
            paint.setColor(b.slow?0xFF49C7E9:0xFFFFFF33);
            c.drawCircle(b.x,b.y,3,paint);
        }
        paint.setColor(0xFFDD99FF); paint.setStrokeWidth(2.5f);
        for(LevelOne.Arc arc:sim.arcs) {
            float mx=(arc.x1+arc.x2)/2, my=(arc.y1+arc.y2)/2;
            c.drawLine(arc.x1,arc.y1,mx+4,my-4,paint);
            c.drawLine(mx+4,my-4,arc.x2,arc.y2,paint);
        }
        paint.setColor(Color.WHITE); paint.setTextSize(15);
        c.drawText("Kapseln: "+sim.capsules()+"/10",12,24,paint);
        c.drawText("Aliens: "+sim.spawned()+"/"+sim.enemyCount(),165,24,paint);
        c.drawText("$ "+sim.money(),330,24,paint);
        c.drawText(sim.waveCount==1?"Tutorial":(sim.bossWave()?"BOSS ":"Welle ")+sim.wave()+"/"+sim.waveCount,500,24,paint);
        if(!sim.started()) {
            paint.setColor(Color.WHITE); paint.setTextSize(14);
            String hint=sim.bossWave()?"Bosswelle: große Zyklopen mit 30 HP!"
                    :sim.wave()>1?"Weitere Türme bauen oder nächste Welle starten."
                    :sim.level==4?"Neu: Slow-Turm bremst Aliens. Kombiniere ihn mit Kugeltürmen!"
                    :sim.level==7?"Neu: Elektroturm trifft mehrere Aliens über die ganze Map."
                    :sim.level==5?"Neu: Orange Aliens sind schneller, haben aber weniger HP."
                    :"+ antippen, Kugelturm auswählen, dann Welle starten.";
            c.drawText(hint,85,355,paint);
        }
        if(sim.finished()) {
            paint.setColor(0xFF202020); c.drawRect(216,112,424,147,paint);
            paint.setColor(sim.won()?0xFF77CC44:0xFFFF5555); paint.setTextSize(25);
            c.drawText(sim.won()?"GESCHAFFT":"GAME OVER",240,139,paint);
        }
        c.restore();
        if(sim.finished() && !reported) { reported=true; running=false; post(ended); }
        else if(running) postInvalidateOnAnimation();
    }
}
