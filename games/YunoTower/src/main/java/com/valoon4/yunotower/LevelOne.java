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
    final int clearedThrough;
    final boolean testAllTowers;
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
    static final int STANDARD=0, SPEED=1, BOSS=2, TANK=3, MINI=4, SPLITTER=5, TITAN=6, FLYER=7, DIGGER=8, MOTHERSHIP=9, SABOTEUR=10, ZOMBIE=11, CLONER=12;
    static final int ARMOR=1, HEAT=2, COLD=4, INSULATED=8, TOXIN=16, TIME_RESIST=32,
        REGEN=64, SHIELD=128, PHANTOM=256, BERSERK=512, HEALER=1024, GOLDEN=2048;
    static final int[] ALIEN_HP={3,2,30,10,1,6,60,4,6,45,8,5,6};
    static final float[] ALIEN_SPEED={1,1.5f,1,.5f,2,.8f,.4f,.9f,.9f,.55f,.8f,.8f,.85f};
    static final String[] ALIEN_NAMES={"Standard","Speed","Boss","Krieger","Mini","Splitter","Titan","Flieger","Buddler","Mutterschiff","Saboteur","Zombie","Kloner"};
    static final String[] TRAIT_MARKS={"P","H","K","E","G","Z","+","S","Ph","B","He","$"};
    final int level, world, layout, contentWorld, contentLevel;
    final boolean tutorial;
    final int tutorialHp, killReward;
    final float gunDamageScale, campaignHpScale;
    final CampaignDesign.Stage stage;
    private final java.util.Random random;
    final float[][] route, pads;
    final float[][][] routes;
    final float[] pathLengths;
    final float routeLength;
    final int waveCount;
    private int wave = 1;
    static final class Alien {
        float distance, x, y;
        final boolean fast, boss;
        final int maxHp, kind;
        int traits, path;
        float hp, shield, supportClock, age, revivalLeft, abilityClock;
        int children;
        boolean revived, cloned;
        boolean underground() { return kind==DIGGER && age%5f>=3f; }
        boolean targetable() { return active && !underground(); }
        Alien(int kind,int traits) { this(kind,traits,ALIEN_HP[kind]); }
        Alien(int kind,int traits,int health) {
            this.kind=kind; this.traits=traits;
            fast=kind==SPEED || kind==MINI; boss=kind==BOSS || kind==TITAN || kind==MOTHERSHIP;
            maxHp=health; hp=maxHp; shield=has(SHIELD)?3:0;
        }
        boolean has(int trait) { return (traits&trait)!=0; }
        float speed() { return ALIEN_SPEED[kind]*(has(BERSERK)&&hp<=maxHp*.5f?1.5f:1f); }
        float slowResistance(float factor) { return has(TIME_RESIST)?1-(1-factor)*.5f:factor; }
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
    final float[] cooldown, disabled;
    final List<Bullet> bullets = new ArrayList<>();
    private float elapsed;
    private int spawned, nextSpawn, scheduled, lost, resolved, money;
    private boolean started;
    LevelOne(int level,boolean slowUnlocked,boolean electricUnlocked) {
        this(1,level,slowUnlocked,electricUnlocked);
    }
    LevelOne(int world,int level,boolean slowUnlocked,boolean electricUnlocked) {
        this(world,level,slowUnlocked?2:0,electricUnlocked);
    }
    // Optional isolated experiment: never used by the Android UI or persisted to saves.
    static final class TutorialParameters {
        final int budget,hp,count,reward;
        final float travel,spawn,gunDamageScale;
        TutorialParameters(int budget,int hp,int count,int reward,float travel,float spawn) {
            this(budget,hp,count,reward,travel,spawn,1f);
        }
        TutorialParameters(int budget,int hp,int count,int reward,float travel,float spawn,float gunDamageScale) {
            if(!Float.isFinite(gunDamageScale) || gunDamageScale<=0)throw new IllegalArgumentException("Invalid gun damage");
            this.gunDamageScale=gunDamageScale;
            if(budget<0 || hp<1 || count<1 || reward<0 || !Float.isFinite(travel) || !Float.isFinite(spawn) || travel<=0 || spawn<=0)
                throw new IllegalArgumentException("Invalid balance parameters");
            this.budget=budget;this.hp=hp;this.count=count;this.reward=reward;this.travel=travel;this.spawn=spawn;
        }
    }
    LevelOne(int world,int level,int clearedThrough,boolean testAllTowers) {
        this(world,level,clearedThrough,testAllTowers,null);
    }
    LevelOne(int world,int level,int clearedThrough,boolean testAllTowers,TutorialParameters experiment) {
        this(world,level,clearedThrough,testAllTowers,experiment,CampaignDesign.tuning(CampaignDesign.id(world,level)));
    }
    LevelOne(int world,int level,int clearedThrough,boolean testAllTowers,TutorialParameters experiment,CampaignDesign.Tuning tuning) {
        this.world=world; this.level=level;
        int oldId=CampaignDesign.id(world,level)-1;
        tutorial=oldId==0;
        contentWorld=tutorial?1:(oldId-1)/10+1;
        contentLevel=tutorial?0:(oldId-1)%10+1;
        random=new java.util.Random(contentWorld*100L+contentLevel);
        this.clearedThrough=clearedThrough; this.testAllTowers=testAllTowers;
        CampaignDesign.Stage original=CampaignDesign.get(world,level);
        if(experiment!=null && !tutorial) throw new IllegalArgumentException("Tutorial experiments only");
        if(tutorial && tuning!=null)throw new IllegalArgumentException("Campaign tuning excludes tutorial");
        campaignHpScale=tuning==null?1f:tuning.hpScale;
        stage=experiment==null?(tuning==null?original:new CampaignDesign.Stage(original,tuning)):new CampaignDesign.Stage(original.name,original.lesson,experiment.budget,false,
            experiment.spawn,experiment.travel,original.customRoutes,original.customPads,experiment.count);
        tutorialHp=experiment==null?(tutorial?CampaignDesign.TUTORIAL_HP:ALIEN_HP[STANDARD]):experiment.hp;
        killReward=experiment==null?(tutorial?CampaignDesign.TUTORIAL_REWARD:tuning==null?KILL_REWARD:tuning.reward):experiment.reward;
        gunDamageScale=experiment==null?1f:experiment.gunDamageScale;
        layout=stage.layout;
        routes=stage.customRoutes!=null?stage.customRoutes:new float[][][]{layout==0?ROUTE:layout==1?SPIRAL_ROUTE:layout==2?DOUBLE_ROUTE:CampaignDesign.SWITCHBACK};
        route=routes[0];
        pathLengths=new float[routes.length];
        for(int p=0;p<routes.length;p++) for(int j=0;j<routes[p].length-1;j++)
            pathLengths[p]+=segmentLength(routes[p],j);
        pads=CampaignDesign.pads(stage);
        waveCount=stage.waves.length; money=stage.budget;
        towers = new int[pads.length];
        tiers = new int[pads.length];
        invested = new int[pads.length];
        cooldown = new float[pads.length]; disabled=new float[pads.length];
        routeLength = pathLengths[0];
        resetWave();
    }
    private void resetWave() {
        scheduled=stage.waves[wave-1];
        aliens=new Alien[scheduled];
        for(int i=0;i<scheduled;i++) {
            Alien original=makeAlien(i);
            aliens[i]=campaignHpScale==1f?original:new Alien(original.kind,original.traits,
                Math.max(1,Math.round(original.maxHp*campaignHpScale)));
            aliens[i].path=(i+wave-1)%routes.length;
        }
        elapsed=0; spawned=0; nextSpawn=0; resolved=0;
        bullets.clear(); arcs.clear();
        java.util.Arrays.fill(cooldown,0); java.util.Arrays.fill(disabled,0);
    }
    private Alien makeAlien(int i) {
        if(tutorial) return new Alien(STANDARD,0,tutorialHp);
        int world=contentWorld, level=contentLevel;
        if(world==1 && level<=7)
            return new Alien(bossWave()?BOSS:level>=5 && (i+wave)%2==0?SPEED:STANDARD,0);
        if(world==1) {
            if(bossWave()) return new Alien(i==0?TITAN:BOSS,i==0?ARMOR:0);
            if(level==8) return new Alien(i%3==0?TANK:i%3==1?SPEED:STANDARD,i%3==0?ARMOR:0);
            if(level==9) return new Alien(i%4==0?SPLITTER:i%4==1?MINI:STANDARD,i%4==2?HEAT:0);
            return new Alien(i%4==0?TANK:i%4==1?SPLITTER:i%4==2?SPEED:STANDARD,i%4==0?SHIELD:i%4==3?COLD:0);
        }
        if(world==3) {
            int[] primary={TIME_RESIST,ARMOR,SHIELD,PHANTOM,INSULATED,HEAT,COLD,REGEN,BERSERK,ARMOR};
            int[] secondary={BERSERK,REGEN,HEALER,TOXIN,SHIELD,INSULATED,TIME_RESIST,HEALER,PHANTOM,SHIELD};
            if(bossWave()) return new Alien(i==0 && level==10?MOTHERSHIP:i==0 && level==5?MOTHERSHIP:BOSS, i==0?primary[level-1]|secondary[level-1]:primary[level-1]);
            int[] kinds=level==2?new int[]{STANDARD,TANK,STANDARD,SPEED}:level==7?new int[]{SPEED,MINI,SPLITTER,STANDARD}:new int[]{STANDARD,SPEED,TANK,MINI,SPLITTER};
            int kind=kinds[(i+wave)%kinds.length];
            int mask=i%4==0?primary[level-1]:i%4==1?secondary[level-1]:0;
            if(level>=8 && wave>=3 && i%5==0) mask=primary[level-1]|secondary[level-1];
            if(level==10 && i%7==0) mask|=GOLDEN;
            int special=level==1?FLYER:level==3?DIGGER:level==4?ZOMBIE:level==6?SABOTEUR:level==7?CLONER:
                level==8?DIGGER:level==9?SABOTEUR:level==10?CLONER:-1;
            if(special>=0 && i%5==0) { kind=special; mask=0; }
            if(level>=8 && i%7==3) { kind=level==8?ZOMBIE:level==9?FLYER:DIGGER; mask=0; }
            return new Alien(kind,mask);
        }
        int[] traits={ARMOR,HEAT,COLD,INSULATED,TOXIN,TIME_RESIST,REGEN,SHIELD,PHANTOM,BERSERK,HEALER,GOLDEN};
        int primary=traits[level-1];
        int secondary=level==9?HEALER:level==10?GOLDEN:traits[(level+wave+4)%traits.length];
        if(bossWave()) return new Alien(i==0?TITAN:BOSS,i==0?primary|secondary:primary);
        int[] kinds={STANDARD,SPEED,TANK,MINI,SPLITTER};
        int kind=kinds[(i+level+wave)%kinds.length];
        int mask=i%3==0?primary:i%3==1?secondary:0;
        if(level>=6 && i%5==0) mask=primary|secondary;
        // Level 10 deliberately samples the final traits as well as combinations.
        if(level==10 && i%3==0) mask=HEALER|GOLDEN;
        return new Alien(kind,mask);
    }
    int wave() { return wave; }
    boolean bossWave() { return stage.boss && wave==waveCount; }
    String waveHint() {
        if(wave==1) return stage.name+": "+stage.lesson;
        if(contentWorld==1 && contentLevel<=7) return bossWave()?"Bosswelle: "+stage.waves[wave-1]+" Zyklopen mit "+Math.round(ALIEN_HP[BOSS]*campaignHpScale)+" HP!":"Welle "+wave+": "+stage.waves[wave-1]+" Aliens – verteidige die Kapseln.";
        java.util.LinkedHashSet<String> names=new java.util.LinkedHashSet<>();
        int mask=0;
        for(Alien a:aliens) { names.add(ALIEN_NAMES[a.kind]); mask|=a.traits; }
        String[] labels={"Panzer","Hitze","Kälte","Elektro","Gift","Zeit","Regen","Schild","Phantom","Berserker","Heiler","Gold"};
        StringBuilder b=new StringBuilder("W"+world+" L"+level+": ");
        b.append(String.join("/",names));
        if(mask!=0) { b.append(" | "); for(int i=0;i<labels.length;i++) if((mask&(1<<i))!=0) b.append(labels[i]).append(" "); }
        return b.toString().trim();
    }
    int enemyCount() { return aliens.length; }
    int money() { return money; }
    int capsules() { return COUNT-lost; }
    static boolean podVisible(int remaining,int slot) {
        return slot>=0 && slot<COUNT && (slot==COUNT-1?remaining>0:slot<remaining-1);
    }
    int spawned() { return spawned; }
    boolean started() { return started; }
    boolean gameOver() { return lost==COUNT; }
    boolean won() { return wave==waveCount && resolved==aliens.length && lost<COUNT; }
    boolean finished() { return gameOver() || won(); }
    static int buildCost(int type) {
        return type>=GUN && type<=TOWER_COUNT?PRICES[type]:0;
    }
    boolean available(int type) {
        return type>=GUN && type<=TOWER_COUNT && (testAllTowers || clearedThrough>=CampaignDesign.unlockedAfter(type));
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
        towers[i]=type; tiers[i]=1; invested[i]=cost; cooldown[i]=0; disabled[i]=0; money-=cost;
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
        money+=sellValue(i); towers[i]=EMPTY; tiers[i]=0; invested[i]=0; cooldown[i]=0; disabled[i]=0;
        return true;
    }
    void start() { if (!finished() && !started) started=true; }
    float segmentLength(int i) { return segmentLength(route,i); }
    private static float segmentLength(float[][] path,int i) {
        return (float)Math.hypot(path[i+1][0]-path[i][0],path[i+1][1]-path[i][1]);
    }
    float lengthFor(Alien a) {
        if(a.kind!=FLYER) return pathLengths[a.path];
        float[][] p=routes[a.path]; return (float)Math.hypot(p[p.length-1][0]-p[0][0],p[p.length-1][1]-p[0][1]);
    }
    private float remaining(Alien a) { return lengthFor(a)-a.distance; }
    private void locate(Alien a) {
        float[][] path=routes[a.path];
        float d=a.distance;
        if(a.kind==FLYER) {
            float f=Math.min(1,d/Math.max(1,lengthFor(a)));
            a.x=path[0][0]+f*(path[path.length-1][0]-path[0][0]);
            a.y=path[0][1]+f*(path[path.length-1][1]-path[0][1]); return;
        }
        int i=0;
        while(i<path.length-2 && d>segmentLength(path,i)) d-=segmentLength(path,i++);
        float t=Math.min(1f,d/segmentLength(path,i));
        a.x=path[i][0]+t*(path[i+1][0]-path[i][0]);
        a.y=path[i][1]+t*(path[i+1][1]-path[i][1]);
    }
    private void resolve(Alien a, boolean escaped) {
        if(a.resolved) return;
        if(!escaped && a.kind==ZOMBIE && !a.revived) {
            a.revived=true; a.active=false; a.hp=0; a.revivalLeft=5f;
            return;
        }
        a.active=false; a.resolved=true; resolved++;
        if(escaped) lost++;
        else {
            money+=a.has(GOLDEN)?3*killReward:killReward;
            if(a.kind==SPLITTER) {
                spawnChild(a,MINI,0,0);
                spawnChild(a,MINI,0,8);
            }
        }
    }
    Alien spawnChild(Alien parent,int kind,int traits,float offset) {
        Alien child=new Alien(kind,traits,Math.max(1,Math.round(ALIEN_HP[kind]*campaignHpScale)));
        child.path=parent.path; child.distance=Math.max(0,parent.distance-offset);
        child.active=true; locate(child);
        int n=aliens.length; aliens=java.util.Arrays.copyOf(aliens,n+1);
        aliens[n]=child; spawned++; return child;
    }
    void tickSpecial(Alien a,float dt) {
        a.age+=dt;
        if(a.kind==MOTHERSHIP && a.children<3) {
            a.abilityClock+=dt;
            if(a.abilityClock>=4f) {
                a.abilityClock-=4f; a.children++; spawnChild(a,MINI,0,8);
            }
        }
        if(a.kind==CLONER && !a.cloned && a.age>=5f) {
            a.cloned=true;
            Alien child=spawnChild(a,CLONER,a.traits,8);
            child.cloned=true; child.hp=a.hp; child.shield=a.shield;
        }
        if(a.kind==SABOTEUR) {
            a.abilityClock+=dt;
            if(a.abilityClock>=3f) {
                int best=-1; float nearest=72.0001f;
                for(int i=0;i<towers.length;i++) if(towers[i]!=EMPTY) {
                    float d=(float)Math.hypot(a.x-pads[i][0],a.y-pads[i][1]);
                    if(d<nearest) {nearest=d;best=i;}
                }
                if(best>=0) { disabled[best]=Math.max(disabled[best],2f); a.abilityClock=0; }
            }
        }
    }
    boolean damage(Alien a,float amount,int type,boolean direct) {
        if(!a.active || (direct && !a.targetable())) return false;
        if(direct && a.has(PHANTOM) && random.nextFloat()<.2f) return false;
        if(direct && a.has(ARMOR) && (type==GUN || type==ROCKET || type==POISON)) amount*=.5f;
        if(type==FIRE && a.has(HEAT) || type==ICE && a.has(COLD)
                || type==ELECTRIC && a.has(INSULATED) || type==POISON && a.has(TOXIN)) amount*=.5f;
        float absorbed=Math.min(a.shield,amount); a.shield-=absorbed; a.hp-=amount-absorbed;
        if(a.hp<=0) resolve(a,false);
        return true;
    }
    private void support(Alien a,float dt) {
        if(!a.has(REGEN) && !a.has(HEALER)) return;
        a.supportClock+=dt;
        if(a.supportClock<2f) return;
        a.supportClock-=2f;
        if(a.has(REGEN)) a.hp=Math.min(a.maxHp,a.hp+1);
        if(a.has(HEALER)) for(Alien other:aliens)
            if(other!=a && other.active && Math.hypot(a.x-other.x,a.y-other.y)<=54)
                other.hp=Math.min(other.maxHp,other.hp+1);
    }
    void applyElement(Alien a,int type,int tier) {
        if(!a.targetable()) return;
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
            while(a.fireTick>=.99999f && a.active) { a.fireTick-=1; damage(a,1,FIRE,false); }
        }
        if(a.iceLeft>0 && a.active) {
            a.iceTick+=Math.min(dt,a.iceLeft);
            while(a.iceTick>=.99999f && a.active) { a.iceTick-=1; damage(a,.5f,ICE,false); }
        }
        if(a.poisonDamage>0 && a.active) {
            a.poisonTick+=dt;
            while(a.poisonTick>=1.99999f && a.active) { a.poisonTick-=2; damage(a,a.poisonDamage,POISON,false); }
        }
    }
    float auraAt(float x,float y) {
        float factor=1;
        for(int i=0;i<towers.length;i++)
            if(towers[i]==TIME && disabled[i]<=0 && inRange(TIME,tiers[i],(float)Math.hypot(x-pads[i][0],y-pads[i][1])))
                factor=Math.min(factor,TIME_FACTOR[tiers[i]]);
        return factor;
    }
    int ampNeighbors(int pad,int tier,boolean builtOnly) {
        int count=0;
        for(int i=0;i<pads.length;i++) if(i!=pad &&
                (!builtOnly || (towers[i]!=EMPTY && towers[i]!=TIME && towers[i]!=AMP)) &&
                inRange(AMP,tier,(float)Math.hypot(pads[pad][0]-pads[i][0],pads[pad][1]-pads[i][1]))) count++;
        return count;
    }
    float attackRate(int pad) {
        float rate=1;
        if(towers[pad]==TIME || towers[pad]==AMP) return rate;
        for(int i=0;i<towers.length;i++)
            if(i!=pad && towers[i]==AMP && disabled[i]<=0 && inRange(AMP,tiers[i],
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
            damage(target,1,ELECTRIC,true);
            target=null;
            float nearest=Float.POSITIVE_INFINITY;
            for(Alien a:aliens) {
                if(!a.targetable() || hit.contains(a)) continue;
                float d=(float)Math.hypot(a.x-x,a.y-y);
                if(d<nearest) { nearest=d; target=a; }
            }
        }
    }
    void advance(float dt) {
        if(!started || finished() || dt<=0) return;
        elapsed+=dt;
        for(int i=0;i<disabled.length;i++) disabled[i]=Math.max(0,disabled[i]-dt);
        for(Iterator<Arc> it=arcs.iterator();it.hasNext();) {
            Arc arc=it.next(); arc.remaining-=dt;
            if(arc.remaining<=0) it.remove();
        }
        for(Alien a:aliens) {
            if(!a.active && a.revivalLeft>0) {
                a.revivalLeft=Math.max(0,a.revivalLeft-dt);
                if(a.revivalLeft<=.00001f) {
                    a.revivalLeft=0; a.active=true; a.hp=a.maxHp*.5f;
                    a.fireLeft=a.fireTick=a.iceLeft=a.iceTick=a.slowRemaining=0;
                    a.slowFactor=a.iceFactor=1;
                }
                continue;
            }
            if(!a.active) continue;
            tickSpecial(a,dt);
            tickEffects(a,dt);
            if(!a.active) continue;
            support(a,dt);
            a.auraFactor=a.underground()?1:a.slowResistance(auraAt(a.x,a.y));
            float slow=a.slowResistance(a.slowFactor), ice=a.slowResistance(a.iceFactor);
            float slowTime=Math.min(dt,a.slowRemaining), iceTime=Math.min(dt,a.iceLeft);
            float both=Math.min(slowTime,iceTime);
            float movement=both*Math.min(a.auraFactor,Math.min(slow,ice))
                +(slowTime-both)*Math.min(a.auraFactor,slow)
                +(iceTime-both)*Math.min(a.auraFactor,ice)
                +(dt-Math.max(slowTime,iceTime))*a.auraFactor;
            a.distance+=movement*routeLength/stage.travelTime*a.speed();
            a.slowRemaining=Math.max(0,a.slowRemaining-dt);
            a.iceLeft=Math.max(0,a.iceLeft-dt);
            if(a.slowRemaining==0) a.slowFactor=1f;
            if(a.iceLeft==0) a.iceFactor=1f;
            if(a.distance>=lengthFor(a)) { resolve(a,true); if(gameOver()) break; }
            else locate(a);
        }
        if(gameOver()) { bullets.clear(); return; }
        while(nextSpawn<scheduled && elapsed>=nextSpawn*stage.spawnInterval) {
            Alien a=aliens[nextSpawn++]; spawned++;
            a.active=true; locate(a);
        }
        Iterator<Bullet> it=bullets.iterator();
        while(it.hasNext()) {
            Bullet b=it.next();
            if(!b.target.targetable()) { it.remove(); continue; }
            float dx=b.target.x-b.x,dy=b.target.y-b.y;
            float d=(float)Math.hypot(dx,dy), step=BULLET_SPEED*dt;
            if(d<=step) {
                if(b.slow) {
                    if(b.target.has(PHANTOM) && random.nextFloat()<.2f) { it.remove(); continue; }
                    float factor=SLOW_FACTORS[b.tier];
                    if(factor<=b.target.slowFactor) {
                        b.target.slowFactor=factor;
                        b.target.slowRemaining=Math.max(b.target.slowRemaining,SLOW_DURATIONS[b.tier]);
                    }
                } else {
                    boolean hit=damage(b.target,b.damage,b.type,true);
                    if(hit && b.type==POISON && b.target.active) applyElement(b.target,POISON,b.tier);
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
            if(type==EMPTY || type==TIME || type==AMP || disabled[i]>0) continue;
            boolean slow=type==SLOW, electric=type==ELECTRIC;
            int tier=tiers[i];
            cooldown[i]=Math.max(0,cooldown[i]-dt*attackRate(i));
            if(cooldown[i]>0) continue;
            Alien target=null;
            float x=pads[i][0],y=pads[i][1];
            for(Alien a:aliens) {
                if(a.targetable() && inRange(type,tier,(float)Math.hypot(a.x-x,a.y-y))
                        && (target==null || (slow && a.slowRemaining<target.slowRemaining-.01f)
                            || ((!slow || Math.abs(a.slowRemaining-target.slowRemaining)<.01f)
                                && remaining(a)<remaining(target)))) target=a;
            }
            if(target!=null) {
                if(electric) {
                    chain(x,y,target,tier);
                    cooldown[i]=ELECTRIC_INTERVALS[tier];
                } else if(type==FIRE || type==ICE) {
                    for(Alien a:aliens) if(a.targetable() && inRange(type,tier,(float)Math.hypot(a.x-x,a.y-y)))
                        applyElement(a,type,tier);
                    cooldown[i]=1f;
                } else {
                    float hit=slow?0:type==POISON?POISON_DAMAGE[tier]:type==ROCKET?2*tier:tier;
                    if(type==GUN)hit*=gunDamageScale;
                    bullets.add(new Bullet(x,y,target,hit,type,tier));
                    cooldown[i]=slow?SLOW_INTERVAL:type==ROCKET?1.5f:type==POISON?.65f:GUN_INTERVAL[tier];
                }
                if(finished()) { bullets.clear(); break; }
            }
        }
    }
}
