package com.valoon4.yunotower;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

final class LevelOneView extends View {
    private static final float MAP_W=640f, MAP_H=360f;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CrayonArt art;
    private final Bitmap board;
    private final LevelOne sim;
    private final Runnable waveReady;
    private final Runnable ended;
    private boolean running, reported, choosing;
    private long lastFrame;
    private int playbackSpeed=1;
    LevelOneView(Context context,int world,int level,int clearedThrough,boolean testAllTowers,Runnable ended,Runnable waveReady) {
        super(context); this.art=new CrayonArt(context); this.sim=new LevelOne(world,level,clearedThrough,testAllTowers); this.ended=ended; this.waveReady=waveReady; board=sim.tutorial?CrayonArt.tutorialBoard(sim.routes):CrayonArt.board(sim.routes); setBackgroundColor(CrayonArt.PAPER); paint.setTypeface(Typeface.create("casual",Typeface.BOLD));
    }
    boolean won() { return sim.won(); }
    boolean finished() { return sim.finished(); }
    boolean started() { return sim.started(); }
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
    // Fill the available board area; use the same transform for rendering and input.
    private float scaleX() { return getWidth()/MAP_W; }
    private float scaleY() { return getHeight()/MAP_H; }
    // Keep individual sprites proportional while preserving full board and input geometry.
    private void sprite(Canvas c,Bitmap bitmap,float l,float t,float r,float b) {
        float cx=(l+r)/2,cy=(t+b)/2,uniform=Math.min(scaleX(),scaleY());
        c.save(); c.scale(uniform/scaleX(),uniform/scaleY(),cx,cy);
        CrayonArt.sprite(c,bitmap,l,t,r,b); c.restore();
    }
    private void drawAlien(Canvas c,LevelOne.Alien a) {
        float x=a.x,y=a.y;
        c.save();
        if(a.revivalLeft>0) {
            paint.setColor(0xFF776653);c.drawOval(x-12,y-5,x+12,y+5,paint);
            paint.setTextSize(12);paint.setColor(CrayonArt.INK);
            c.drawText("Z "+(int)Math.ceil(a.revivalLeft),x-12,y-9,paint);c.restore();return;
        }
        if(a.underground()) {
            paint.setColor(0xFF887056);c.drawOval(x-13,y-7,x+13,y+7,paint);
            paint.setTextSize(11);paint.setColor(CrayonArt.INK);c.drawText("B",x-3,y+3,paint);
            c.restore();return;
        }
        float size=a.kind==LevelOne.TITAN?1.9f:a.boss?1.7f:a.kind==LevelOne.TANK?1.3f:a.kind==LevelOne.MINI?.65f:a.kind==LevelOne.SPLITTER?1.15f:1;
        c.scale(size,size,x,y);
        if(a.kind==LevelOne.TANK || a.kind==LevelOne.SPLITTER || a.kind==LevelOne.TITAN) {
            paint.setColor(a.kind==LevelOne.TANK?0xFF677D8A:a.kind==LevelOne.SPLITTER?0xFFB88CDA:0xFFAB6947);
            c.drawCircle(x,y,18,paint);
        }
        if(a.shield>0) {
            paint.setColor(0xFF4A9FDF); paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);
            c.drawCircle(x,y,20,paint);paint.setStyle(Paint.Style.FILL);
        }
        int idx=(a.fast?1:0)+(a.slowRemaining>0 || a.iceLeft>0 || a.auraFactor<1?2:0);
        if(a.kind==LevelOne.FLYER) {
            paint.setColor(0xFFB7DAE7);c.drawOval(x-26,y-11,x-7,y+6,paint);c.drawOval(x+7,y-11,x+26,y+6,paint);
        }
        if(a.kind==LevelOne.MOTHERSHIP) {
            paint.setColor(0xFF9A8AAE);c.drawOval(x-25,y-9,x+25,y+13,paint);
        }
        sprite(c,art.aliens[idx],x-18,y-18,x+18,y+18);
        if(a.fireLeft>0) { paint.setColor(0xFFFF7628); c.drawCircle(x+12,y+11,4,paint); }
        if(a.poisonDamage>0) { paint.setColor(0xFF6D9E27); c.drawCircle(x-12,y+11,4,paint); }
        if(a.iceLeft>0) { paint.setColor(0xFF51C9F0); c.drawCircle(x,y+15,4,paint); }
        paint.setColor(CrayonArt.INK); c.drawRoundRect(x-14,y-24,x+14,y-18,1,1,paint);
        paint.setColor(0xFF8D4C47); c.drawRect(x-13,y-23,x+13,y-19,paint);
        paint.setColor(0xFF82BD43); c.drawRect(x-13,y-23,x-13+26f*a.hp/a.maxHp,y-19,paint);
        if(a.traits!=0 || a.kind>=LevelOne.TANK) {
            StringBuilder badge=new StringBuilder();
            if(a.kind>=LevelOne.TANK) badge.append(a.kind==LevelOne.ZOMBIE?"Zo":a.kind==LevelOne.CLONER?"Kl":a.kind==LevelOne.SABOTEUR?"Sa":a.kind==LevelOne.MOTHERSHIP?"Mu":a.kind==LevelOne.FLYER?"Fl":a.kind==LevelOne.DIGGER?"Bu":LevelOne.ALIEN_NAMES[a.kind].substring(0,2));
            for(int i=0;i<LevelOne.TRAIT_MARKS.length;i++) if(a.has(1<<i)) {
                if(badge.length()>0) badge.append("/");
                badge.append(LevelOne.TRAIT_MARKS[i]);
            }
            paint.setTextSize(8);paint.setColor(CrayonArt.INK);
            c.drawText(badge.toString(),x-paint.measureText(badge.toString())/2,y+24,paint);
        }
        c.restore();
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction()==MotionEvent.ACTION_DOWN) return true;
        if(event.getAction()!=MotionEvent.ACTION_UP) return true;
        performClick();
        if(choosing || sim.finished() || scaleX()<=0 || scaleY()<=0) return true;
        float x=event.getX()/scaleX();
        float y=event.getY()/scaleY();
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
            java.util.ArrayList<Integer> types=new java.util.ArrayList<>();
            java.util.ArrayList<String> labels=new java.util.ArrayList<>();
            for(int t=1;t<=LevelOne.TOWER_COUNT;t++) if(sim.available(t)) {
                types.add(t);
                String extra=t==LevelOne.AMP?" ("+sim.ampNeighbors(pad,1,false)+" Nachbarplätze)":"";
                labels.add(LevelOne.NAMES[t]+" – "+LevelOne.buildCost(t)+" $"+extra);
            }
            builder.setTitle("Turm auswählen").setItems(labels.toArray(new String[0]),(d,which)->{
                if(!sim.build(pad,types.get(which))) noMoney();
            });
        } else {
            int type=sim.towers[pad], tier=sim.tiers[pad], cost=sim.upgradeCost(pad);
            String sell="Verkaufen – +"+sim.sellValue(pad)+" $";
            builder.setTitle(LevelOne.NAMES[type]+" – Stufe "+tier);
            String range=type==LevelOne.ELECTRIC?"Global":LevelOne.percent(LevelOne.range(type,tier))+" % Radius";
            String detail="";
            switch(type) {
                case LevelOne.GUN: detail=tier+" Schaden | "+LevelOne.GUN_INTERVAL[tier]+" s"; break;
                case LevelOne.SLOW: detail=Math.round(100*(1-LevelOne.SLOW_FACTORS[tier]))+" % langsamer | "+LevelOne.SLOW_DURATIONS[tier]+" s"; break;
                case LevelOne.ELECTRIC: detail="1 Schaden | bis zu "+LevelOne.ELECTRIC_TARGETS[tier]+" Aliens"; break;
                case LevelOne.FIRE: detail="1 HP/s | "+LevelOne.DOT_DURATION[tier]+" s Brand"; break;
                case LevelOne.ROCKET: detail=(2*tier)+" Schaden | Mindestabstand 25 %"; break;
                case LevelOne.ICE: detail="0,5 HP/s | "+Math.round(100*(1-LevelOne.ICE_FACTOR[tier]))+" % langsamer | "+LevelOne.DOT_DURATION[tier]+" s"; break;
                case LevelOne.POISON: detail=LevelOne.POISON_DAMAGE[tier]+" Treffer + alle 2 s Gift (dauerhaft)"; break;
                case LevelOne.TIME: detail=Math.round(100*(1-LevelOne.TIME_FACTOR[tier]))+" % langsamer in der Zone"; break;
                case LevelOne.AMP: detail="+"+Math.round(100*(LevelOne.AMP_RATE[tier]-1))+" % Angriffsrate | "+sim.ampNeighbors(pad,tier,true)+" aktive / "+sim.ampNeighbors(pad,tier,false)+" mögliche Nachbarn"; break;
            }
            builder.setMessage(range+" | "+detail);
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
    private void drawHud(Canvas c) {
        CrayonArt.hudPanel(c,12,3,475,36);
        CrayonArt.hudPanel(c,478,3,628,36);
        sprite(c,art.capsule,26,6,49,33);
        // Alien and currency pictograms, not extra textual labels.
        sprite(c,art.aliens[0],177,7,202,32);
        paint.setColor(0xFF7E4B20);c.drawCircle(329,19,12,paint);
        paint.setColor(0xFFFFC541);c.drawCircle(329,19,10,paint);
        paint.setColor(0xFFFFED8C);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);c.drawCircle(329,19,7.5f,paint);paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setTextSize(15);paint.setColor(0xFF9A5A19);c.drawText("$",325,24,paint);
        paint.setColor(Color.WHITE);paint.setTextSize(18);
        c.drawText(sim.capsules()+"/10",56,26,paint);
        c.drawText(sim.spawned()+"/"+sim.enemyCount(),208,26,paint);
        c.drawText("$"+sim.money(),347,26,paint);
        CrayonArt.line(c,153,9,145,30,0xFF3977A4,1.5f);
        CrayonArt.line(c,306,9,298,30,0xFF3977A4,1.5f);
        String stage="W"+sim.world+" L"+sim.level+(sim.waveCount>1?" · "+sim.wave()+"/"+sim.waveCount:"");
        paint.setTextSize(15);
        c.drawText(stage,553-paint.measureText(stage)/2,25,paint);
        paint.setTypeface(Typeface.create("casual",Typeface.BOLD));
    }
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
        float sx=scaleX(),sy=scaleY(); if(sx<=0 || sy<=0) return;
        c.save(); c.scale(sx,sy);
        CrayonArt.sprite(c,board,0,0,MAP_W,MAP_H);
        if(sim.tutorial) {
            sprite(c,art.tutorialPortal,6,137,70,223);
            if(art.tutorialFrame!=null) CrayonArt.sprite(c,art.tutorialFrame,382,89,638,279);
            else CrayonArt.hudPanel(c,382,89,638,279);
            for(int slot=0;slot<10;slot++) {
                if(!LevelOne.podVisible(sim.capsules(),slot)) continue;
                Bitmap pod=slot==9?art.specialCapsule:art.capsule;
                float cx=447+(slot%5)*37.5f,cy=167+(slot/5)*48;
                float factor=Math.min(36f/pod.getWidth(),45f/pod.getHeight());
                float hw=pod.getWidth()*factor/2,hh=pod.getHeight()*factor/2;
                sprite(c,pod,cx-hw,cy-hh,cx+hw,cy+hh);
            }
        } else {
            for(float[][] path:sim.routes) {
                float x=path[0][0],y=path[0][1];
                sprite(c,art.portal,Math.max(0,x-17),y-27,Math.max(0,x-17)+34,y+27);
            }
            boolean spiral=sim.layout==1;
            boolean doubleCurve=sim.layout>=2;
            if(doubleCurve) CrayonArt.panel(c,550,150,630,250,0xFFB4B5AF);
            else CrayonArt.panel(c,270,spiral?175:145,410,spiral?231:237,0xFFB4B5AF);
            for(int slot=0;slot<10;slot++) {
                if(!LevelOne.podVisible(sim.capsules(),slot)) continue;
                float x=doubleCurve?560+(slot%2)*34:280+(slot%5)*24;
                float y=doubleCurve?155+(slot/2)*19:spiral?180+(slot/5)*25:154+(slot/5)*37;
                Bitmap pod=slot==9?art.specialCapsule:art.capsule;
                float width=doubleCurve?31:23,height=doubleCurve?19:spiral?24:33;
                float factor=Math.min(width/pod.getWidth(),height/pod.getHeight());
                float cx=x-3+width/2,cy=y-2+height/2;
                float hw=pod.getWidth()*factor/2,hh=pod.getHeight()*factor/2;
                sprite(c,pod,cx-hw,cy-hh,cx+hw,cy+hh);
            }
        }
        for(int i=0;i<sim.pads.length;i++) {
            int type=sim.towers[i];
            if((type!=LevelOne.TIME && type!=LevelOne.AMP) || sim.disabled[i]>0) continue;
            float radius=LevelOne.range(type,sim.tiers[i]);
            float x=sim.pads[i][0],y=sim.pads[i][1];
            paint.setColor(type==LevelOne.TIME?0x226E68D9:0x2291A92C);
            c.drawCircle(x,y,radius,paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);
            paint.setColor(type==LevelOne.TIME?0x886E68D9:0x8891A92C);
            c.drawCircle(x,y,radius,paint);paint.setStyle(Paint.Style.FILL);
            if(type==LevelOne.AMP) for(int j=0;j<sim.pads.length;j++) {
                if(j==i || !LevelOne.inRange(type,sim.tiers[i],(float)Math.hypot(x-sim.pads[j][0],y-sim.pads[j][1]))) continue;
                if(sim.towers[j]!=LevelOne.EMPTY && sim.towers[j]!=LevelOne.TIME && sim.towers[j]!=LevelOne.AMP)
                    CrayonArt.line(c,x,y,sim.pads[j][0],sim.pads[j][1],0xAA8DAB26,3);
                else if(sim.towers[j]==LevelOne.EMPTY) {
                    paint.setColor(0xAA8DAB26);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);
                    c.drawCircle(sim.pads[j][0],sim.pads[j][1],20,paint);paint.setStyle(Paint.Style.FILL);
                }
            }
        }
        for(int i=0;i<sim.pads.length;i++) {
            float x=sim.pads[i][0],y=sim.pads[i][1];
            boolean newPad=sim.tutorial && art.tutorialPad!=null;
            sprite(c,newPad?art.tutorialPad:art.pad,x-18,y-18,x+18,y+18);
            if(sim.towers[i]!=LevelOne.EMPTY) {
                sprite(c,art.towers[sim.towers[i]][sim.tiers[i]],x-22,y-27,x+22,y+17);
                if(sim.disabled[i]>0) {
                    paint.setColor(0x99BC4939);c.drawCircle(x,y,19,paint);
                    CrayonArt.line(c,x-10,y-10,x+10,y+10,0xFF8C2828,3);
                    CrayonArt.line(c,x+10,y-10,x-10,y+10,0xFF8C2828,3);
                }
                paint.setColor(CrayonArt.INK); paint.setTextSize(12);
                c.drawText(LevelOne.MARKS[sim.towers[i]]+sim.tiers[i],x-6,y+14,paint);
            } else if(!newPad) {
                int col=sim.canBuild(i)?CrayonArt.INK:0xFF9A8875;
                CrayonArt.line(c,x-9,y,x+9,y,col,4);
                CrayonArt.line(c,x,y-9,x,y+9,col,4);
            }
        }
        for(LevelOne.Alien a:sim.aliens) if(a.active || a.revivalLeft>0) drawAlien(c,a);
        for(LevelOne.Bullet b:sim.bullets) {
            if(b.type==LevelOne.ROCKET || b.type==LevelOne.POISON) {
                paint.setColor(b.type==LevelOne.ROCKET?0xFFC64F38:0xFF70A438);
                c.drawCircle(b.x,b.y,b.type==LevelOne.ROCKET?6:4,paint);
            } else sprite(c,b.slow?art.slowShot:art.gunShot,b.x-5,b.y-5,b.x+5,b.y+5);
        }
        paint.setColor(0xFF9A50C8); paint.setStrokeWidth(2.5f);
        for(LevelOne.Arc arc:sim.arcs) {
            float mx=(arc.x1+arc.x2)/2, my=(arc.y1+arc.y2)/2;
            c.drawLine(arc.x1,arc.y1,mx+4,my-4,paint);
            c.drawLine(mx+4,my-4,arc.x2,arc.y2,paint);
        }
        drawHud(c);
        if(!sim.started() && !sim.finished() && !sim.tutorial) {
            String hint=sim.waveHint();
            if(hint!=null) {
                CrayonArt.hudPanel(c,5,338,635,359);
                paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setColor(Color.WHITE);paint.setTextSize(12);
                if(paint.measureText(hint)>610) paint.setTextSize(12*610/paint.measureText(hint));
                c.drawText(hint,Math.max(12,(640-paint.measureText(hint))/2),352,paint);
                paint.setTypeface(Typeface.create("casual",Typeface.BOLD));
            }
        }
        if(sim.finished()) {
            CrayonArt.hudPanel(c,224,42,416,71);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setColor(sim.won()?0xFF8CFFA2:0xFFFF9384);paint.setTextSize(19);
            String label=sim.won()?"GESCHAFFT":"GAME OVER";
            c.drawText(label,320-paint.measureText(label)/2,63,paint);
            paint.setTypeface(Typeface.create("casual",Typeface.BOLD));
        }
        c.restore();
        if(sim.finished() && !reported) { reported=true; running=false; post(ended); }
        else if(running) postInvalidateOnAnimation();
    }
}
