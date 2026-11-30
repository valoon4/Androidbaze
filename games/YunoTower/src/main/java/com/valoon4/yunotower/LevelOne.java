package com.valoon4.yunotower;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Pure simulation; coordinates and combat are independent of Android rendering. */
final class LevelOne {
    static final int COUNT = 10, START_MONEY = 1000, COST = 100, HP = 3, KILL_REWARD = 10;
    static final float SPAWN_INTERVAL = 1f, TRAVEL_TIME = 16f;
    static final float RANGE = 95f, FIRE_INTERVAL = .45f, BULLET_SPEED = 340f;
    static final int EMPTY=0, GUN=1, SLOW=2, SLOW_COST=100;
    static final float SLOW_FACTOR=.5f, SLOW_DURATION=2f, SLOW_INTERVAL=.8f;
    static final int[] UPGRADE_COST={0,150,250};
    static final float[] GUN_RANGE={0,95,110,125};
    static final float[] GUN_INTERVAL={0,.45f,.40f,.35f};
    final boolean slowUnlocked;
    static final float[][] ROUTE = {
            {0, 76}, {580, 76}, {580, 300}, {64, 300}, {64, 190}, {270, 190}
    };
    static final float[][] PADS = {
            {110, 125}, {210, 125}, {310, 120}, {430, 125}, {530, 130},
            {530, 220}, {475, 255}, {365, 270}, {240, 260}, {135, 250},
            {116, 160}, {220, 230}
    };
    private static final float[][] SPIRAL_ROUTE = {
            {0,76},{590,76},{590,324},{50,324},{50,146},
            {500,146},{500,255},{145,255},{145,194},{270,194}
    };
    private static final float[][] SPIRAL_PADS = {
            {110,111},{210,111},{310,111},{430,111},{540,114},
            {545,200},{545,285},{430,289},{310,289},{220,289},{95,205},{95,282}
    };
    private static final float[][] DOUBLE_ROUTE = {
            {0,76},{180,76},{180,275},{380,275},
            {380,110},{500,110},{500,200},{550,200}
    };
    private static final float[][] DOUBLE_PADS = {
            {65,130},{130,130},{230,130},{300,100},{300,190},{230,220},
            {330,325},{430,325},{430,225},{450,160},{570,110},{570,285}
    };
    static final int FAST_HP=2, BOSS_HP=HP*10, BOSS_COUNT=3;
    static final float FAST_SPEED=1.5f;
    final int level;
    final float[][] route, pads;
    final float routeLength;
    final int waveCount;
    private int wave = 1;
    static final class Alien {
        float distance, x, y;
        final boolean fast, boss;
        final int maxHp;
        int hp;
        Alien(boolean fast, boolean boss) {
            this.fast=fast; this.boss=boss; maxHp=boss?BOSS_HP:fast?FAST_HP:HP; hp=maxHp;
        }
        float slowRemaining;
        boolean active, resolved;
    }
    static final class Bullet {
        float x, y;
        final Alien target;
        final int damage;
        final boolean slow;
        Bullet(float x, float y, Alien target, int damage, boolean slow) {
            this.x=x; this.y=y; this.target=target; this.damage=damage; this.slow=slow;
        }
    }
    Alien[] aliens;
    final int[] towers, tiers, invested;
    final float[] cooldown;
    final List<Bullet> bullets = new ArrayList<>();
    private float elapsed;
    private int spawned, lost, resolved, money = START_MONEY;
    private boolean started;
    LevelOne(int level, boolean slowUnlocked) {
        this.level=level;
        this.slowUnlocked=slowUnlocked;
        route = level >= 4 ? DOUBLE_ROUTE : level >= 2 ? SPIRAL_ROUTE : ROUTE;
        pads = level >= 4 ? DOUBLE_PADS : level >= 2 ? SPIRAL_PADS : PADS;
        waveCount = level == 1 ? 1 : level == 3 ? 4 : 3;
        towers = new int[pads.length];
        tiers = new int[pads.length];
        invested = new int[pads.length];
        cooldown = new float[pads.length];
        routeLength = routeLength();
        resetWave();
    }
    private void resetWave() {
        aliens=new Alien[bossWave()?BOSS_COUNT:COUNT];
        for(int i=0;i<aliens.length;i++) aliens[i]=new Alien(level==5 && i%2==1,bossWave());
        elapsed=0; spawned=0; resolved=0;
        bullets.clear();
        java.util.Arrays.fill(cooldown,0);
    }
    int wave() { return wave; }
    boolean bossWave() { return level==3 && wave==4; }
    int enemyCount() { return aliens.length; }
    int money() { return money; }
    int capsules() { return COUNT-lost; }
    int spawned() { return spawned; }
    boolean started() { return started; }
    boolean gameOver() { return lost==COUNT; }
    boolean won() { return wave==waveCount && resolved==aliens.length && lost<COUNT; }
    boolean finished() { return gameOver() || won(); }
    boolean canBuild(int i) { return canBuild(i,GUN); }
    boolean canBuild(int i,int type) {
        return i>=0 && i<pads.length && towers[i]==EMPTY && !finished()
            && (type==GUN || (type==SLOW && slowUnlocked))
            && money>=(type==SLOW?SLOW_COST:COST);
    }
    boolean build(int i,int type) {
        if(!canBuild(i,type)) return false;
        int cost=type==SLOW?SLOW_COST:COST;
        towers[i]=type; tiers[i]=1; invested[i]=cost; cooldown[i]=0; money-=cost;
        return true;
    }
    int upgradeCost(int i) {
        return towers[i]==GUN && tiers[i]<3 ? UPGRADE_COST[tiers[i]] : 0;
    }
    boolean upgrade(int i) {
        if(finished() || i<0 || i>=towers.length) return false;
        int cost=upgradeCost(i);
        if(cost==0 || money<cost) return false;
        money-=cost; invested[i]+=cost; tiers[i]++; return true;
    }
    int sellValue(int i) { return invested[i]/2; }
    boolean sell(int i) {
        if(finished() || i<0 || i>=towers.length || towers[i]==EMPTY) return false;
        money+=sellValue(i); towers[i]=EMPTY; tiers[i]=0; invested[i]=0; cooldown[i]=0;
        return true;
    }
    void start() { if (!finished() && !started) started=true; }
    float segmentLength(int i) {
        return (float)Math.hypot(route[i+1][0]-route[i][0], route[i+1][1]-route[i][1]);
    }
    private float routeLength() {
        float result=0;
        for(int i=0;i<route.length-1;i++) result+=segmentLength(i);
        return result;
    }
    private void locate(Alien a) {
        float d=a.distance;
        int i=0;
        while(i<route.length-2 && d>segmentLength(i)) d-=segmentLength(i++);
        float t=Math.min(1f,d/segmentLength(i));
        a.x=route[i][0]+t*(route[i+1][0]-route[i][0]);
        a.y=route[i][1]+t*(route[i+1][1]-route[i][1]);
    }
    private void resolve(Alien a, boolean escaped) {
        if(a.resolved) return;
        a.active=false; a.resolved=true; resolved++;
        if(escaped) lost++; else money+=KILL_REWARD;
    }
    void advance(float dt) {
        if(!started || finished() || dt<=0) return;
        elapsed+=dt;
        for(Alien a:aliens) {
            if(!a.active) continue;
            float slowTime=Math.min(dt,a.slowRemaining);
            a.distance+=(dt-slowTime*(1f-SLOW_FACTOR))*routeLength/TRAVEL_TIME*(a.fast?FAST_SPEED:1f);
            a.slowRemaining=Math.max(0,a.slowRemaining-dt);
            if(a.distance>=routeLength) { resolve(a,true); if(gameOver()) break; }
            else locate(a);
        }
        if(gameOver()) { bullets.clear(); return; }
        while(spawned<aliens.length && elapsed>=spawned*SPAWN_INTERVAL) {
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
                if(b.slow) {
                    b.target.slowRemaining=Math.max(b.target.slowRemaining,SLOW_DURATION);
                } else {
                    b.target.hp-=b.damage;
                    if(b.target.hp<=0) resolve(b.target,false);
                }
                it.remove();
            } else {
                b.x+=dx*step/d; b.y+=dy*step/d;
            }
        }
        if(finished()) { bullets.clear(); return; }
        if(resolved==aliens.length) {
            wave++; started=false; resetWave(); return;
        }
        for(int i=0;i<towers.length;i++) {
            if(towers[i]==EMPTY) continue;
            boolean slow=towers[i]==SLOW;
            float range=slow?RANGE:GUN_RANGE[tiers[i]];
            cooldown[i]=Math.max(0,cooldown[i]-dt);
            if(cooldown[i]>0) continue;
            Alien target=null;
            float x=pads[i][0],y=pads[i][1];
            for(Alien a:aliens) {
                if(a.active && Math.hypot(a.x-x,a.y-y)<=range
                        && (target==null || (slow && a.slowRemaining<target.slowRemaining-.01f)
                            || ((!slow || Math.abs(a.slowRemaining-target.slowRemaining)<.01f)
                                && a.distance>target.distance))) target=a;
            }
            if(target!=null) {
                bullets.add(new Bullet(x,y,target,slow?0:tiers[i],slow));
                cooldown[i]=slow?SLOW_INTERVAL:GUN_INTERVAL[tiers[i]];
            }
        }
    }
}
