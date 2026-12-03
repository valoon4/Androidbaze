package com.valoon4.yunotower;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Reproducible reference-player benchmark of the actual game engine, not a second simulator. */
public final class TutorialBalance {
    static final float DT=.05f;
    static final int[] SKILLS={100,90,80,70,60,50,25};
    static final int TRIALS=80;
    static final int NONE=0, FRONT_BUILD=1, UPGRADE_FIRST=2, REAR_BUILD=3;
    record Plan(int[] opening,int policy) {}
    record Result(boolean won,int pods,int cash,float deepest,float meanProgress,float seconds) {}
    record Search(Plan plan,Result result,int examined) {}
    static LevelOne game(LevelOne.TutorialParameters p) { return new LevelOne(1,1,0,false,p); }

    static void enumerate(LevelOne sim,int pad,int money,int[] tiers,List<int[]> out) {
        if(pad==tiers.length) { out.add(tiers.clone());return; }
        int cost=0;
        for(int tier=0;tier<=3;tier++){
            if(tier==1)cost+=LevelOne.buildCost(LevelOne.GUN);
            else if(tier>1)cost+=LevelOne.UPGRADE_COST[tier-1];
            if(cost>money)break;
            tiers[pad]=tier;enumerate(sim,pad+1,money-cost,tiers,out);
        }
        tiers[pad]=0;
    }
    // A positive action builds/upgrades the given pad; zero means no action.
    static List<Integer> legal(LevelOne sim) {
        List<Integer> actions=new ArrayList<>();
        for(int i=0;i<sim.pads.length;i++){
            int cost=sim.upgradeCost(i);
            if(sim.canBuild(i,LevelOne.GUN) || (cost>0 && sim.money()>=cost))actions.add(i+1);
        }
        return actions;
    }
    static void act(LevelOne sim,int action) {
        if(action==0)return;
        int pad=action-1;
        if(sim.towers[pad]==LevelOne.EMPTY)sim.build(pad,LevelOne.GUN);else sim.upgrade(pad);
    }
    static int choose(LevelOne sim,int policy) {
        if(policy==NONE)return 0;
        int best=0;double score=-Double.MAX_VALUE;
        for(int action:legal(sim)){
            int pad=action-1;
            boolean upgrading=sim.towers[pad]!=LevelOne.EMPTY;
            float x=sim.pads[pad][0];
            double preference=(policy==UPGRADE_FIRST?upgrading:!upgrading)?10000:0;
            // Keep the policies distinct, transparent and deterministic.
            preference+=policy==REAR_BUILD?x:-x;
            if(preference>score){best=action;score=preference;}
        }
        return best;
    }
    static int withError(LevelOne sim,int action,int skill,Random rng) {
        if(action==0 || skill==100 || rng.nextInt(100)<skill)return action;
        List<Integer> alternatives=legal(sim);alternatives.remove(Integer.valueOf(action));
        // Failed decision: either skip it or spend the money on a different legal pad.
        if(alternatives.isEmpty() || rng.nextBoolean())return 0;
        return alternatives.get(rng.nextInt(alternatives.size()));
    }
    static Result play(LevelOne.TutorialParameters params,Plan plan,int skill,long seed) {
        LevelOne sim=game(params);Random rng=new Random(seed);
        for(int pad=0;pad<plan.opening.length;pad++)
            for(int tier=0;tier<plan.opening[pad];tier++)
                act(sim,withError(sim,pad+1,skill,rng));
        sim.start();
        int tick=0;float deepest=0;
        while(!sim.finished() && tick<12000){
            if(tick>0 && tick%10==0)act(sim,withError(sim,choose(sim,plan.policy),skill,rng));
            sim.advance(DT);tick++;
            for(LevelOne.Alien alien:sim.aliens)
                deepest=Math.max(deepest,Math.min(1,alien.distance/sim.lengthFor(alien)));
        }
        if(!sim.finished())throw new AssertionError("simulation timeout");
        float sum=0;
        for(LevelOne.Alien alien:sim.aliens)sum+=Math.min(1,alien.distance/sim.lengthFor(alien));
        return new Result(sim.won(),sim.capsules(),sim.money(),deepest,sum/sim.aliens.length,tick*DT);
    }
    // Blind player: spends available funds on uniformly random legal actions,
    // with no reference plan, knowledge of enemy positions, or deliberate sabotage.
    // Same .5s decision cadence as the reference player; no selling or wasted taps.
    static Result blind(LevelOne.TutorialParameters params,long seed) {
        LevelOne sim=game(params);Random rng=new Random(seed);
        while(true){
            List<Integer> actions=legal(sim);if(actions.isEmpty())break;
            act(sim,actions.get(rng.nextInt(actions.size())));
        }
        sim.start();int tick=0;float deepest=0;
        while(!sim.finished() && tick<12000){
            if(tick>0 && tick%10==0){
                List<Integer> actions=legal(sim);
                if(!actions.isEmpty())act(sim,actions.get(rng.nextInt(actions.size())));
            }
            sim.advance(DT);tick++;
            for(LevelOne.Alien alien:sim.aliens)
                deepest=Math.max(deepest,Math.min(1,alien.distance/sim.lengthFor(alien)));
        }
        if(!sim.finished())throw new AssertionError("blind simulation timeout");
        float sum=0;
        for(LevelOne.Alien alien:sim.aliens)sum+=Math.min(1,alien.distance/sim.lengthFor(alien));
        return new Result(sim.won(),sim.capsules(),sim.money(),deepest,sum/sim.aliens.length,tick*DT);
    }
    record BlindStats(double mean,int atMostOne,int wins,int full,int max,int samples) {}
    static BlindStats blindStats(LevelOne.TutorialParameters p,int samples,long seed){
        int sum=0,low=0,wins=0,full=0,max=0;
        for(int i=0;i<samples;i++){
            Result x=blind(p,seed+i*7919L);
            sum+=x.pods; if(x.pods<=1)low++;if(x.won)wins++;if(x.pods==10)full++;
            max=Math.max(max,x.pods);
        }
        return new BlindStats((double)sum/samples,low,wins,full,max,samples);
    }
    static void printBlind(String name,BlindStats b){
        System.out.printf(Locale.ROOT,"BLIND %s avgPods=%.3f atMostOne=%d/%d wins=%d/%d full=%d/%d max=%d%n",
            name,b.mean,b.atMostOne,b.samples,b.wins,b.samples,b.full,b.samples,b.max);
    }
    record Candidate(LevelOne.TutorialParameters p,Search search,BlindStats blind,double win90,double mean90,double score) {}
    static void sweep(){
        List<Candidate> candidates=new ArrayList<>();
        int examined=0;
        // Exact-engine screening; cap budgets to keep exhaustive opening search cheap.
        for(int budget:new int[]{200,250,300})
          for(int hp:new int[]{4,5,6,7,8})
            for(int count:new int[]{24,36})
              for(float spawn:new float[]{.5f,.75f})
                for(int reward:new int[]{5,10}){
                    LevelOne.TutorialParameters p=new LevelOne.TutorialParameters(budget,hp,count,reward,9,spawn);
                    examined++;
                    Search s=search(p);
                    if(!s.result.won || s.result.pods!=10 || s.result.deepest>.7f)continue;
                    BlindStats b=blindStats(p,128,91643L);
                    int wins=0,pods=0;
                    for(int i=0;i<80;i++){
                        Result x=play(p,s.plan,90,20261203L+i);
                        if(x.won)wins++;pods+=x.pods;
                    }
                    double win90=wins/80.0,mean90=pods/80.0;
                    // Soft objective; no candidate is declared a success without meeting the explicit gates.
                    double score=b.mean+5*Math.max(0,.95-win90)+2*Math.max(0,9-mean90)
                        +2*Math.max(0,.9-(double)b.atMostOne/b.samples)+Math.max(0,s.result.deepest-.55);
                    candidates.add(new Candidate(p,s,b,win90,mean90,score));
                }
        candidates.sort(java.util.Comparator.comparingDouble(Candidate::score));
        System.out.printf("SWEEP tested=%d eligible=%d%n",examined,candidates.size());
        for(int i=0;i<Math.min(8,candidates.size());i++){
            Candidate c=candidates.get(i);
            // Independent larger blind sample for the finalists to avoid reporting the screened estimate as validation.
            BlindStats validation=blindStats(c.p,512,730201L);
            boolean goal=validation.mean<=1 && validation.atMostOne>=461 && c.win90>=.95 && c.mean90>=9;
            System.out.printf(Locale.ROOT,"FINALIST %d budget=%d hp=%d count=%d reward=%d travel=%.2f spawn=%.2f deepest=%.3f win90=%.3f mean90=%.2f goal=%b opening=%s policy=%d%n",
                i+1,c.p.budget,c.p.hp,c.p.count,c.p.reward,c.p.travel,c.p.spawn,c.search.result.deepest,c.win90,c.mean90,goal,Arrays.toString(c.search.plan.opening),c.search.plan.policy);
            printBlind("finalist"+(i+1),validation);
        }
    }
    static boolean better(Result a,Result b) {
        if(b==null)return true;
        if(a.won!=b.won)return a.won;
        if(a.pods!=b.pods)return a.pods>b.pods;
        int c=Float.compare(a.deepest,b.deepest);if(c!=0)return c<0;
        c=Float.compare(a.meanProgress,b.meanProgress);if(c!=0)return c<0;
        return a.cash>b.cash;
    }
    static Search search(LevelOne.TutorialParameters params) {
        LevelOne sim=game(params);List<int[]> openings=new ArrayList<>();
        enumerate(sim,0,sim.money(),new int[sim.pads.length],openings);
        Plan best=null;Result bestResult=null;int examined=0;
        for(int[] opening:openings)for(int policy=0;policy<=3;policy++){
            Plan p=new Plan(opening,policy);Result result=play(params,p,100,0);examined++;
            if(better(result,bestResult)){best=p;bestResult=result;}
        }
        return new Search(best,bestResult,examined);
    }
    static void report(String name,LevelOne.TutorialParameters params) {
        Search s=search(params);
        System.out.printf(Locale.ROOT,"BALANCE %s budget=%d hp=%d count=%d reward=%d travel=%.2f spawn=%.2f plans=%d opening=%s policy=%d bestPods=%d deepest=%.3f mean=%.3f cash=%d seconds=%.2f%n",
            name,params.budget,params.hp,params.count,params.reward,params.travel,params.spawn,s.examined,
            Arrays.toString(s.plan.opening),s.plan.policy,s.result.pods,s.result.deepest,s.result.meanProgress,s.result.cash,s.result.seconds);
        printBlind(name,blindStats(params,512,730201L));
        for(int skill:SKILLS){
            int wins=0,perfect=0,pods=0;float deepest=0;
            int samples=skill==100?1:TRIALS;
            for(int i=0;i<samples;i++){
                Result x=play(params,s.plan,skill,20261203L+i);
                if(x.won)wins++;if(x.pods==10)perfect++;
                pods+=x.pods;deepest+=x.deepest;
            }
            System.out.printf(Locale.ROOT,"SKILL %s %d win=%d/%d all=%d/%d avgPods=%.2f avgDeepest=%.3f%n",name,skill,wins,samples,perfect,samples,(double)pods/samples,deepest/samples);
        }
    }
    // Large-budget stress tests sample openings to avoid 4^8 full enumeration.
    static Search extremeSearch(LevelOne.TutorialParameters p){
        if(p.budget<=500)return search(p);
        Random rng=new Random(82731L);
        List<int[]> openings=new ArrayList<>();
        openings.add(new int[8]);
        for(int k=0;k<256;k++){
            LevelOne sim=game(p);
            while(true){
                List<Integer> a=legal(sim);if(a.isEmpty())break;
                act(sim,a.get(rng.nextInt(a.size())));
            }
            openings.add(sim.tiers.clone());
        }
        Plan best=null;Result bestResult=null;int examined=0;
        for(int[] opening:openings)for(int policy=0;policy<=3;policy++){
            Plan plan=new Plan(opening,policy);Result x=play(p,plan,100,0);examined++;
            if(better(x,bestResult)){best=plan;bestResult=x;}
        }
        return new Search(best,bestResult,examined);
    }
    static void extremeRow(String name,LevelOne.TutorialParameters p){
        Search s=extremeSearch(p);BlindStats blind=blindStats(p,512,730201L);
        StringBuilder stats=new StringBuilder();
        for(int skill:new int[]{90,80,70,50}){
            int pods=0;for(int i=0;i<80;i++)pods+=play(p,s.plan,skill,20261203L+i).pods;
            stats.append(String.format(Locale.ROOT," p%d=%.2f",skill,pods/80.0));
        }
        System.out.printf(Locale.ROOT,"EXTREME %s best=%d%s blind=%.3f blindLow=%d/512 deepest=%.3f plans=%d%n",
            name,s.result.pods,stats,blind.mean,blind.atMostOne,s.result.deepest,s.examined);
    }
    static void extremes(){
        extremeRow("baseline",new LevelOne.TutorialParameters(250,5,24,10,9,.75f));
        extremeRow("hp_x10",new LevelOne.TutorialParameters(250,50,24,10,9,.75f));
        extremeRow("hp_div10_min1",new LevelOne.TutorialParameters(250,1,24,10,9,.75f));
        extremeRow("damage_div10",new LevelOne.TutorialParameters(250,5,24,10,9,.75f,.1f));
        extremeRow("damage_x10",new LevelOne.TutorialParameters(250,5,24,10,9,.75f,10f));
        extremeRow("cash_div10",new LevelOne.TutorialParameters(25,5,24,10,9,.75f));
        extremeRow("cash_x10",new LevelOne.TutorialParameters(2500,5,24,10,9,.75f));
        extremeRow("reward_div10",new LevelOne.TutorialParameters(250,5,24,1,9,.75f));
        extremeRow("reward_x10",new LevelOne.TutorialParameters(250,5,24,100,9,.75f));
        extremeRow("count_div10_round2",new LevelOne.TutorialParameters(250,5,2,10,9,.75f));
        extremeRow("count_x10",new LevelOne.TutorialParameters(250,5,240,10,9,.75f));
        extremeRow("speed_x10",new LevelOne.TutorialParameters(250,5,24,10,.9f,.75f));
        extremeRow("speed_div10",new LevelOne.TutorialParameters(250,5,24,10,90,.75f));
        extremeRow("spawnrate_x10",new LevelOne.TutorialParameters(250,5,24,10,9,.075f));
        extremeRow("spawnrate_div10",new LevelOne.TutorialParameters(250,5,24,10,9,7.5f));
    }
    static void economics(){
        // All trials use the actual engine; keep map, guns, wave size and travel time fixed.
        List<Candidate> candidates=new ArrayList<>();
        int tested=0,full=0;
        for(int budget:new int[]{200,225,250,275,300})
          for(int hp:new int[]{5,6,7})
            for(int reward:new int[]{2,4,6,8})
              for(float spawn:new float[]{.65f,.75f,.85f}){
                LevelOne.TutorialParameters p=new LevelOne.TutorialParameters(budget,hp,24,reward,9,spawn);
                tested++;
                Search s=search(p);
                if(s.result.pods!=10 || !s.result.won)continue;
                full++;
                if(s.result.deepest>.85f)continue;
                BlindStats b=blindStats(p,128,91643L);
                int wins=0,pods=0;
                for(int i=0;i<80;i++){
                    Result x=play(p,s.plan,90,20261203L+i);
                    if(x.won)wins++;pods+=x.pods;
                }
                double win90=wins/80.0,mean90=pods/80.0;
                double score=Math.max(0,b.mean-1)+5*Math.max(0,.95-win90)+2*Math.max(0,9-mean90)
                        +2*Math.max(0,.9-(double)b.atMostOne/b.samples)+2*Math.max(0,s.result.deepest-.55);
                candidates.add(new Candidate(p,s,b,win90,mean90,score));
              }
        candidates.sort(java.util.Comparator.comparingDouble(Candidate::score));
        System.out.printf("ECONOMY tested=%d fullRescue=%d eligible=%d%n",tested,full,candidates.size());
        for(int i=0;i<Math.min(10,candidates.size());i++){
            Candidate c=candidates.get(i);
            BlindStats b=blindStats(c.p,512,730201L);
            int wins90=0;
            StringBuilder stats=new StringBuilder();
            double avg90=0;
            // Independent error-profile seed set, in addition to independent blind validation.
            for(int skill:new int[]{90,80,70,50}){
                int pods=0,wins=0;
                for(int j=0;j<160;j++){
                    Result x=play(c.p,c.search.plan,skill,3108291L+j*997L);
                    pods+=x.pods;if(x.won)wins++;
                }
                if(skill==90){wins90=wins;avg90=pods/160.0;}
                stats.append(String.format(Locale.ROOT," p%d=%.2f",skill,pods/160.0));
            }
            boolean goal=b.mean<=1 && b.atMostOne>=461 && wins90>=152 && avg90>=9 && c.search.result.deepest<=.55f;
            System.out.printf(Locale.ROOT,"ECONROW %d budget=%d hp=%d reward=%d spawn=%.2f best=%d%s blind=%.3f blindLow=%d/512 win90=%d/160 deepest=%.3f goal=%b%n",
                i+1,c.p.budget,c.p.hp,c.p.reward,c.p.spawn,c.search.result.pods,stats,b.mean,b.atMostOne,wins90,c.search.result.deepest,goal);
        }
        // Direct comparison against current version, and rewards reduced in isolation.
        extremeRow("econ_baseline",new LevelOne.TutorialParameters(250,5,24,10,9,.75f));
        extremeRow("econ_reward8",new LevelOne.TutorialParameters(250,5,24,8,9,.75f));
        extremeRow("econ_reward6",new LevelOne.TutorialParameters(250,5,24,6,9,.75f));
        extremeRow("econ_reward4",new LevelOne.TutorialParameters(250,5,24,4,9,.75f));
        extremeRow("econ_reward2",new LevelOne.TutorialParameters(250,5,24,2,9,.75f));
    }
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        if(args.length==1 && args[0].equals("extremes")){extremes();return;}
        if(args.length==1 && args[0].equals("economics")){economics();return;}
        LevelOne actual=new LevelOne(1,1,0,false);
        LevelOne.TutorialParameters base=new LevelOne.TutorialParameters(actual.stage.budget,actual.tutorialHp,
            actual.stage.waves[0],LevelOne.KILL_REWARD,actual.stage.travelTime,actual.stage.spawnInterval);
        if(args.length==6){
            report("custom",new LevelOne.TutorialParameters(Integer.parseInt(args[0]),Integer.parseInt(args[1]),
                Integer.parseInt(args[2]),Integer.parseInt(args[3]),Float.parseFloat(args[4]),Float.parseFloat(args[5])));return;
        }
        if(args.length!=0)throw new IllegalArgumentException("budget hp count reward travel spawn");
        report("previous_022",new LevelOne.TutorialParameters(300,3,10,10,12,1));
        report("baseline",base);
        report("harder_hp6",new LevelOne.TutorialParameters(250,6,24,10,9,.75f));
        report("more_money",new LevelOne.TutorialParameters(300,5,24,10,9,.75f));
        report("less_money",new LevelOne.TutorialParameters(200,5,24,10,9,.75f));
        report("slower_wave",new LevelOne.TutorialParameters(250,5,24,10,9,1));
        sweep();
        // Re-run the best baseline opening in the ordinary runtime constructor.
        Search best=search(base);LevelOne normal=new LevelOne(1,1,0,false);
        if(!best.result.won || best.result.pods!=10)throw new AssertionError("reference must rescue every pod");
        for(int pad=0;pad<best.plan.opening.length;pad++)
            for(int tier=0;tier<best.plan.opening[pad];tier++)act(normal,pad+1);
        normal.start();int tick=0;
        while(!normal.finished() && tick<12000){
            if(tick>0 && tick%10==0)act(normal,choose(normal,best.plan.policy));
            normal.advance(DT);tick++;
        }
        if(!normal.finished() || normal.capsules()!=best.result.pods || normal.money()!=best.result.cash)
            throw new AssertionError("benchmark/runtime mismatch");
    }
}
