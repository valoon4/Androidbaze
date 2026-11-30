package com.valoon4.yunotower;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Pure simulation; coordinates and combat are independent of Android rendering. */
final class LevelOne {
    static final int COUNT = 10, START_MONEY = 1000, COST = 100, HP = 3;
    static final float SPAWN_INTERVAL = 1f, TRAVEL_TIME = 16f;
    static final float RANGE = 95f, FIRE_INTERVAL = .45f, BULLET_SPEED = 340f;
    static final float[][] ROUTE = {
            {0, 76}, {580, 76}, {580, 300}, {64, 300}, {64, 190}, {270, 190}
    };
    static final float[][] PADS = {
            {110, 125}, {210, 125}, {310, 120}, {430, 125}, {530, 130},
            {530, 220}, {475, 255}, {365, 270}, {240, 260}, {135, 250},
            {116, 160}, {220, 230}
    };
    static final float ROUTE_LENGTH = routeLength();
    static final class Alien {
        float distance, x, y;
        int hp = HP;
        boolean active, resolved;
    }
    static final class Bullet {
        float x, y;
        final Alien target;
        Bullet(float x, float y, Alien target) { this.x=x; this.y=y; this.target=target; }
    }
    final Alien[] aliens = new Alien[COUNT];
    final boolean[] towers = new boolean[PADS.length];
    final float[] cooldown = new float[PADS.length];
    final List<Bullet> bullets = new ArrayList<>();
    private float elapsed;
    private int spawned, lost, resolved, money = START_MONEY;
    private boolean started;
    LevelOne() { for (int i=0;i<COUNT;i++) aliens[i]=new Alien(); }
    int money() { return money; }
    int capsules() { return COUNT-lost; }
    int spawned() { return spawned; }
    boolean started() { return started; }
    boolean gameOver() { return lost==COUNT; }
    boolean won() { return resolved==COUNT && lost<COUNT; }
    boolean finished() { return gameOver() || won(); }
    boolean canBuild(int i) {
        return i>=0 && i<PADS.length && !towers[i] && money>=COST && !finished();
    }
    boolean build(int i) {
        if (!canBuild(i)) return false;
        towers[i]=true; money-=COST; return true;
    }
    void start() { if (!finished()) started=true; }
    static float segmentLength(int i) {
        return (float)Math.hypot(ROUTE[i+1][0]-ROUTE[i][0], ROUTE[i+1][1]-ROUTE[i][1]);
    }
    private static float routeLength() {
        float result=0;
        for(int i=0;i<ROUTE.length-1;i++) result+=segmentLength(i);
        return result;
    }
    private static void locate(Alien a) {
        float d=a.distance;
        int i=0;
        while(i<ROUTE.length-2 && d>segmentLength(i)) d-=segmentLength(i++);
        float t=Math.min(1f,d/segmentLength(i));
        a.x=ROUTE[i][0]+t*(ROUTE[i+1][0]-ROUTE[i][0]);
        a.y=ROUTE[i][1]+t*(ROUTE[i+1][1]-ROUTE[i][1]);
    }
    private void resolve(Alien a, boolean escaped) {
        if(a.resolved) return;
        a.active=false; a.resolved=true; resolved++;
        if(escaped) lost++;
    }
    void advance(float dt) {
        if(!started || finished() || dt<=0) return;
        elapsed+=dt;
        for(Alien a:aliens) {
            if(!a.active) continue;
            a.distance+=dt*ROUTE_LENGTH/TRAVEL_TIME;
            if(a.distance>=ROUTE_LENGTH) resolve(a,true);
            else locate(a);
        }
        while(spawned<COUNT && elapsed>=spawned*SPAWN_INTERVAL) {
            Alien a=aliens[spawned++];
            a.active=true; locate(a);
        }
        Iterator<Bullet> it=bullets.iterator();
        while(it.hasNext()) {
            Bullet b=it.next();
            if(!b.target.active) { it.remove(); continue; }
            float dx=b.target.x-b.x,dy=b.target.y-b.y;
            float d=(float)Math.hypot(dx,dy), step=BULLET_SPEED*dt;
            if(d<=step) {
                if(--b.target.hp<=0) resolve(b.target,false);
                it.remove();
            } else {
                b.x+=dx*step/d; b.y+=dy*step/d;
            }
        }
        if(finished()) { bullets.clear(); return; }
        for(int i=0;i<towers.length;i++) {
            if(!towers[i]) continue;
            cooldown[i]=Math.max(0,cooldown[i]-dt);
            if(cooldown[i]>0) continue;
            Alien target=null;
            float x=PADS[i][0],y=PADS[i][1];
            for(Alien a:aliens) {
                if(a.active && Math.hypot(a.x-x,a.y-y)<=RANGE
                        && (target==null || a.distance>target.distance)) target=a;
            }
            if(target!=null) {
                bullets.add(new Bullet(x,y,target));
                cooldown[i]=FIRE_INTERVAL;
            }
        }
    }
}
