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
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        LevelOne actual=new LevelOne(1,1,0,false);
        LevelOne.TutorialParameters base=new LevelOne.TutorialParameters(actual.stage.budget,LevelOne.ALIEN_HP[LevelOne.STANDARD],
            actual.stage.waves[0],LevelOne.KILL_REWARD,actual.stage.travelTime,actual.stage.spawnInterval);
        if(args.length==6){
            report("custom",new LevelOne.TutorialParameters(Integer.parseInt(args[0]),Integer.parseInt(args[1]),
                Integer.parseInt(args[2]),Integer.parseInt(args[3]),Float.parseFloat(args[4]),Float.parseFloat(args[5])));return;
        }
        if(args.length!=0)throw new IllegalArgumentException("budget hp count reward travel spawn");
        report("baseline",base);
        report("budget200",new LevelOne.TutorialParameters(200,base.hp,base.count,base.reward,base.travel,base.spawn));
        report("hp5",new LevelOne.TutorialParameters(base.budget,5,base.count,base.reward,base.travel,base.spawn));
        report("hp5_fast",new LevelOne.TutorialParameters(base.budget,5,base.count,base.reward,9,.75f));
        report("hp6_fast",new LevelOne.TutorialParameters(base.budget,6,base.count,base.reward,9,.75f));
        report("crowd",new LevelOne.TutorialParameters(base.budget,5,18,base.reward,9,.75f));
        // Re-run the best baseline opening in the ordinary runtime constructor.
        Search best=search(base);LevelOne normal=new LevelOne(1,1,0,false);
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
