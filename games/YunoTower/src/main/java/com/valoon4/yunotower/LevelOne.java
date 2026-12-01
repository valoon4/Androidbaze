package com.valoon4.yunotower;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Pure simulation; coordinates and combat are independent of Android rendering. */
final class LevelOne {
    static final int COUNT = 10, START_MONEY = 1000, COST = 100, HP = 3, KILL_REWARD = 10;
    static final float SPAWN_INTERVAL = 1f, TRAVEL_TIME = 16f;
    static final float RANGE = 95f, FIRE_INTERVAL = .45f, BULLET_SPEED = 340f;
    static final int EMPTY=0, GUN=1, SLOW=2, ELECTRIC=3, SLOW_COST=100, ELECTRIC_COST=150;
    static final int FIRE=4, ROCKET=5, ICE=6, POISON=7, TIME=8, AMP=9, TOWER_COUNT=9;
    static final String[] NAMES={"","Kugelturm","Slow-Turm","Elektroturm","Flammenwerfer","Raketenwerfer","Eisturm","Giftturm","Zeitturm","Verstärker"};
    static final String[] MARKS={"","","S","E","F","R","I","G","Z","V"};
    static final int[] PRICES={0,100,100,150,150,200,175,125,175,150};
    static final float MAX_RADIUS=180f, ROCKET_MIN=45f;
    static final float[] FIRE_RANGE={0,54,72,90}, ROCKET_RANGE={0,135,162,180},
        ICE_RANGE={0,54,72,90}, POISON_RANGE={0,90,108,126},
        TIME_RANGE={0,54,72,90}, AMP_RANGE={0,54,72,90};
    static final float[] DOT_DURATION={0,3,4,5}, ICE_FACTOR={1,.7f,.6f,.5f},
        TIME_FACTOR={1,.75f,.6f,.45f}, AMP_RATE={1,1.2f,1.3f,1.4f},
        POISON_DAMAGE={0,.5f,.75f,1f};
    static float range(int type,int tier) {
        switch(type) {
            case GUN:return GUN_RANGE[tier]; case SLOW:return SLOW_RANGES[tier];
            case ELECTRIC:return Float.POSITIVE_INFINITY; case FIRE:return FIRE_RANGE[tier];
            case ROCKET:return ROCKET_RANGE[tier]; case ICE:return ICE_RANGE[tier];
            case POISON:return POISON_RANGE[tier]; case TIME:return TIME_RANGE[tier];
            case AMP:return AMP_RANGE[tier]; default:return 0;
        }
    }
    static int percent(float units) { return Math.round(100*units/MAX_RADIUS); }
    static boolean inRange(int type,int tier,float distance) {
        return distance<=range(type,tier) && (type!=ROCKET || distance>=ROCKET_MIN);
    }
    static final float SLOW_FACTOR=.5f, SLOW_DURATION=2f, SLOW_INTERVAL=.8f;
    static final int[] UPGRADE_COST={0,150,250};
    static final float[] GUN_RANGE={0,95,110,125};
    static final float[] GUN_INTERVAL={0,.45f,.40f,.35f};
    static final float[] SLOW_RANGES={0,95,110,125};
    static final float[] SLOW_FACTORS={0,.5f,.35f,.2f};
    static final float[] SLOW_DURATIONS={0,2f,2.5f,3f};
    static final float[] ELECTRIC_INTERVALS={0,1.8f,1.5f,1.2f};
    static final int[] ELECTRIC_TARGETS={0,3,4,5};
    final boolean slowUnlocked, electricUnlocked;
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
        float hp;
        Alien(boolean fast, boolean boss) {
            this.fast=fast; this.boss=boss; maxHp=boss?BOSS_HP:fast?FAST_HP:HP; hp=maxHp;
        }
        float slowRemaining, slowFactor=1f;
        float fireLeft, fireTick, iceLeft, iceTick, iceFactor=1f, poisonDamage, poisonTick, auraFactor=1f;
        boolean active, resolved;
    }
    static final class Bullet {
        float x, y;
        final Alien target;
        final float damage;
        final int type, tier;
        final boolean slow;
        Bullet(float x,float y,Alien target,float damage,int type,int tier) {
            this.x=x; this.y=y; this.target=target; this.damage=damage; this.type=type;
            this.slow=type==SLOW; this.tier=tier;
        }
    }
    static final class Arc {
        final float x1,y1,x2,y2;
        float remaining=.3f;
        Arc(float x1,float y1,float x2,float y2) {
            this.x1=x1; this.y1=y1; this.x2=x2; this.y2=y2;
        }
    }
    final List<Arc> arcs=new ArrayList<>();
    Alien[] aliens;
    final int[] towers, tiers, invested;
    final float[] cooldown;
    final List<Bullet> bullets = new ArrayList<>();
    private float elapsed;
    private int spawned, lost, resolved, money = START_MONEY;
    private boolean started;
    LevelOne(int level, boolean slowUnlocked, boolean electricUnlocked) {
        this.level=level;
        this.slowUnlocked=slowUnlocked;
        this.electricUnlocked=electricUnlocked;
        route = level >= 4 ? DOUBLE_ROUTE : level >= 2 ? SPIRAL_ROUTE : ROUTE;
        pads = level >= 4 ? DOUBLE_PADS : level >= 2 ? SPIRAL_PADS : PADS;
        waveCount = level == 1 ? 1 : (level == 3 || level == 6) ? 4 : 3;
        towers = new int[pads.length];
        tiers = new int[pads.length];
        invested = new int[pads.length];
        cooldown = new float[pads.length];
        routeLength = routeLength();
        resetWave();
    }
    private void resetWave() {
        aliens=new Alien[bossWave()?BOSS_COUNT:COUNT];
        for(int i=0;i<aliens.length;i++) aliens[i]=new Alien(level>=5 && !bossWave() && i%2==1,bossWave());
        elapsed=0; spawned=0; resolved=0;
        bullets.clear(); arcs.clear();
        java.util.Arrays.fill(cooldown,0);
    }
    int wave() { return wave; }
    boolean bossWave() { return (level==3 || level==6) && wave==4; }
    int enemyCount() { return aliens.length; }
    int money() { return money; }
    int capsules() { return COUNT-lost; }
    int spawned() { return spawned; }
    boolean started() { return started; }
    boolean gameOver() { return lost==COUNT; }
    boolean won() { return wave==waveCount && resolved==aliens.length && lost<COUNT; }
    boolean finished() { return gameOver() || won(); }
    static int buildCost(int type) {
        return type>=GUN && type<=TOWER_COUNT?PRICES[type]:0;
    }
    boolean available(int type) {
        return type==GUN || (type==SLOW && slowUnlocked)
            || (type>=ELECTRIC && type<=TOWER_COUNT && electricUnlocked);
    }
    boolean canBuild(int i) { return canBuild(i,GUN); }
    boolean canBuild(int i,int type) {
        return i>=0 && i<pads.length && towers[i]==EMPTY && !finished()
            && available(type)
            && money>=buildCost(type);
    }
    boolean build(int i,int type) {
        if(!canBuild(i,type)) return false;
        int cost=buildCost(type);
        towers[i]=type; tiers[i]=1; invested[i]=cost; cooldown[i]=0; money-=cost;
        return true;
    }
    int upgradeCost(int i) {
        return towers[i]!=EMPTY && tiers[i]<3 ? UPGRADE_COST[tiers[i]] : 0;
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
    void damage(Alien a,float amount) {
        if(!a.active) return;
        a.hp-=amount;
        if(a.hp<=0) resolve(a,false);
    }
    void applyElement(Alien a,int type,int tier) {
        if(type==FIRE) {
            if(a.fireLeft<=0) a.fireTick=0;
            a.fireLeft=Math.max(a.fireLeft,DOT_DURATION[tier]);
        } else if(type==ICE) {
            if(a.iceLeft<=0) a.iceTick=0;
            if(ICE_FACTOR[tier]<=a.iceFactor || a.iceLeft<=0) {
                a.iceFactor=ICE_FACTOR[tier]; a.iceLeft=Math.max(a.iceLeft,DOT_DURATION[tier]);
            }
        } else if(type==POISON) {
            if(a.poisonDamage==0) a.poisonTick=0;
            a.poisonDamage=Math.max(a.poisonDamage,POISON_DAMAGE[tier]);
        }
    }
    private void tickEffects(Alien a,float dt) {
        if(a.fireLeft>0) {
            a.fireTick+=Math.min(dt,a.fireLeft); a.fireLeft=Math.max(0,a.fireLeft-dt);
            while(a.fireTick>=.99999f && a.active) { a.fireTick-=1; damage(a,1); }
        }
        if(a.iceLeft>0 && a.active) {
            a.iceTick+=Math.min(dt,a.iceLeft);
            while(a.iceTick>=.99999f && a.active) { a.iceTick-=1; damage(a,.5f); }
        }
        if(a.poisonDamage>0 && a.active) {
            a.poisonTick+=dt;
            while(a.poisonTick>=1.99999f && a.active) { a.poisonTick-=2; damage(a,a.poisonDamage); }
        }
    }
    float auraAt(float x,float y) {
        float factor=1;
        for(int i=0;i<towers.length;i++)
            if(towers[i]==TIME && inRange(TIME,tiers[i],(float)Math.hypot(x-pads[i][0],y-pads[i][1])))
                factor=Math.min(factor,TIME_FACTOR[tiers[i]]);
        return factor;
    }
    float attackRate(int pad) {
        float rate=1;
        if(towers[pad]==TIME || towers[pad]==AMP) return rate;
        for(int i=0;i<towers.length;i++)
            if(i!=pad && towers[i]==AMP && inRange(AMP,tiers[i],
                    (float)Math.hypot(pads[pad][0]-pads[i][0],pads[pad][1]-pads[i][1])))
                rate=Math.max(rate,AMP_RATE[tiers[i]]);
        return rate;
    }
    // Global first strike, then nearest living alien not already hit in this chain.
    private void chain(float x,float y,Alien target,int tier) {
        List<Alien> hit=new ArrayList<>();
        for(int n=0;n<ELECTRIC_TARGETS[tier] && target!=null;n++) {
            arcs.add(new Arc(x,y,target.x,target.y));
            x=target.x; y=target.y;
            hit.add(target);
            damage(target,1);
            target=null;
            float nearest=Float.POSITIVE_INFINITY;
            for(Alien a:aliens) {
                if(!a.active || hit.contains(a)) continue;
                float d=(float)Math.hypot(a.x-x,a.y-y);
                if(d<nearest) { nearest=d; target=a; }
            }
        }
    }
    void advance(float dt) {
        if(!started || finished() || dt<=0) return;
        elapsed+=dt;
        for(Iterator<Arc> it=arcs.iterator();it.hasNext();) {
            Arc arc=it.next(); arc.remaining-=dt;
            if(arc.remaining<=0) it.remove();
        }
        for(Alien a:aliens) {
            if(!a.active) continue;
            tickEffects(a,dt);
            if(!a.active) continue;
            a.auraFactor=auraAt(a.x,a.y);
            float slowTime=Math.min(dt,a.slowRemaining), iceTime=Math.min(dt,a.iceLeft);
            float both=Math.min(slowTime,iceTime);
            float movement=both*Math.min(a.auraFactor,Math.min(a.slowFactor,a.iceFactor))
                +(slowTime-both)*Math.min(a.auraFactor,a.slowFactor)
                +(iceTime-both)*Math.min(a.auraFactor,a.iceFactor)
                +(dt-Math.max(slowTime,iceTime))*a.auraFactor;
            a.distance+=movement*routeLength/TRAVEL_TIME*(a.fast?FAST_SPEED:1f);
            a.slowRemaining=Math.max(0,a.slowRemaining-dt);
            a.iceLeft=Math.max(0,a.iceLeft-dt);
            if(a.slowRemaining==0) a.slowFactor=1f;
            if(a.iceLeft==0) a.iceFactor=1f;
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
                    float factor=SLOW_FACTORS[b.tier];
                    if(factor<=b.target.slowFactor) {
                        b.target.slowFactor=factor;
                        b.target.slowRemaining=Math.max(b.target.slowRemaining,SLOW_DURATIONS[b.tier]);
                    }
                } else {
                    damage(b.target,b.damage);
                    if(b.type==POISON && b.target.active) applyElement(b.target,POISON,b.tier);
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
            int type=towers[i];
            if(type==EMPTY || type==TIME || type==AMP) continue;
            boolean slow=type==SLOW, electric=type==ELECTRIC;
            int tier=tiers[i];
            cooldown[i]=Math.max(0,cooldown[i]-dt*attackRate(i));
            if(cooldown[i]>0) continue;
            Alien target=null;
            float x=pads[i][0],y=pads[i][1];
            for(Alien a:aliens) {
                if(a.active && inRange(type,tier,(float)Math.hypot(a.x-x,a.y-y))
                        && (target==null || (slow && a.slowRemaining<target.slowRemaining-.01f)
                            || ((!slow || Math.abs(a.slowRemaining-target.slowRemaining)<.01f)
                                && a.distance>target.distance))) target=a;
            }
            if(target!=null) {
                if(electric) {
                    chain(x,y,target,tier);
                    cooldown[i]=ELECTRIC_INTERVALS[tier];
                } else if(type==FIRE || type==ICE) {
                    for(Alien a:aliens) if(a.active && inRange(type,tier,(float)Math.hypot(a.x-x,a.y-y)))
                        applyElement(a,type,tier);
                    cooldown[i]=1f;
                } else {
                    float hit=slow?0:type==POISON?POISON_DAMAGE[tier]:type==ROCKET?2*tier:tier;
                    bullets.add(new Bullet(x,y,target,hit,type,tier));
                    cooldown[i]=slow?SLOW_INTERVAL:type==ROCKET?1.5f:type==POISON?.65f:GUN_INTERVAL[tier];
                }
                if(finished()) { bullets.clear(); break; }
            }
        }
    }
}
