package com.valoon4.yunotower;

import java.util.*;
import static com.valoon4.yunotower.LevelOne.*;

/** Campaign benchmark: real combat engine, normal unlocks, fixed maps and enemy types. */
public final class CampaignBalance {
    static final float DT=.05f;
    static final int[] TYPES={GUN,FIRE,ROCKET,ICE,POISON,ELECTRIC};
    record Action(int pad,int type) {} // type 0 = upgrade
    record Plan(int style,int openingSeed) {}
    record Result(int pods,boolean won,float deepest) {}
    record Best(Plan plan,Result result) {}
    record Stats(double mean,double wins,double low) {}
    record Candidate(CampaignDesign.Tuning t,Best best,Stats p90,Stats blind,double score) {}
    static LevelOne game(int id,CampaignDesign.Tuning t) {
        return new LevelOne((id-1)/10+1,(id-1)%10+1,id-1,false,null,t);
    }
    static final class Geometry {
        final float[][] coverage,first;
        Geometry(LevelOne sim){
            coverage=new float[TOWER_COUNT+1][sim.pads.length];first=new float[TOWER_COUNT+1][sim.pads.length];
            for(int type=1;type<=TOWER_COUNT;type++)for(int p=0;p<sim.pads.length;p++){
                float sum=0,start=0;
                for(float[][] path:sim.routes){
                    float hit=0,early=0,total=0;
                    for(int i=0;i<path.length-1;i++)total+=(float)Math.hypot(path[i+1][0]-path[i][0],path[i+1][1]-path[i][1]);
                    float walked=0;
                    for(int i=0;i<path.length-1;i++){
                        float dx=path[i+1][0]-path[i][0],dy=path[i+1][1]-path[i][1],len=(float)Math.hypot(dx,dy);
                        int n=Math.max(1,(int)Math.ceil(len/16));
                        for(int j=0;j<n;j++){
                            float u=(j+.5f)/n,x=path[i][0]+u*dx,y=path[i][1]+u*dy;
                            if(inRange(type,1,(float)Math.hypot(x-sim.pads[p][0],y-sim.pads[p][1]))){
                                hit+=len/n;early+=len/n*(1-(walked+u*len)/total);
                            }
                        }
                        walked+=len;
                    }
                    sum+=hit/total;start+=early/total;
                }
                coverage[type][p]=sum/sim.routes.length;first[type][p]=start/sim.routes.length;
            }
        }
    }
    static List<Action> legal(LevelOne sim){
        List<Action> a=new ArrayList<>();
        for(int p=0;p<sim.pads.length;p++){
            if(sim.towers[p]==EMPTY){
                for(int t=1;t<=TOWER_COUNT;t++)if(sim.canBuild(p,t))a.add(new Action(p,t));
            }else if(sim.upgradeCost(p)>0 && sim.money()>=sim.upgradeCost(p))a.add(new Action(p,0));
        }
        return a;
    }
    static boolean act(LevelOne sim,Action a){return a.type==0?sim.upgrade(a.pad):sim.build(a.pad,a.type);}
    static Action choose(LevelOne sim,Geometry g,List<Action> actions,Plan plan,Random rng,boolean opening){
        Action best=null;double high=-1e30;
        int preferred=TYPES[plan.style%TYPES.length];
        int damaging=0,slow=0;
        for(int t:sim.towers){if(t==SLOW||t==TIME)slow++;else if(t!=EMPTY&&t!=AMP)damaging++;}
        for(Action a:actions){
            int p=a.pad,t=a.type==0?sim.towers[p]:a.type;
            double cover=g.coverage[t][p],early=g.first[t][p];
            double dps=switch(t){case GUN->2.2;case FIRE->2.8;case ROCKET->1.5;case ICE->1.7;case POISON->2.2;case ELECTRIC->.8;default->.2;};
            double value=(cover+.08)*dps+early*.5;
            if(t==ELECTRIC)value=.65;
            if(t==preferred)value*=2.0;
            if(t==GUN && !sim.available(preferred))value*=1.6;
            if(t==SLOW||t==TIME)value=damaging>=2&&slow==0?(cover+.05)*1.8:.001;
            if(t==AMP)value=sim.ampNeighbors(p,1,true)>=2?.7:.001;
            if(a.type==0)value*=plan.style>=6?2.2:.95;
            int price=a.type==0?sim.upgradeCost(p):buildCost(t);
            value*=100.0/price;
            if(plan.openingSeed>0 && opening)value*=.5+rng.nextDouble()*1.5;
            if(value>high){high=value;best=a;}
        }
        return best;
    }
    static Result play(int id,CampaignDesign.Tuning tuning,Geometry g,Plan plan,int skill,long seed){
        LevelOne sim=game(id,tuning);
        Random errors=new Random(seed), strategy=new Random(plan.openingSeed);
        boolean blind=skill==0;
        int tick=0;float deepest=0;
        // Opening and every new wave: a player may spend or save; random spends available cash.
        while(!sim.finished() && tick<24000){
            boolean opening=!sim.started();
            if(opening || tick%10==0){
                int limit=opening?sim.pads.length*3:1;
                for(int k=0;k<limit;k++){
                    List<Action> actions=legal(sim);if(actions.isEmpty())break;
                    Action a=blind?actions.get(errors.nextInt(actions.size())):choose(sim,g,actions,plan,strategy,opening);
                    if(a==null)break;
                    if(!blind && skill<100 && errors.nextInt(100)>=skill){
                        // Substitute a legal action; or delay one decision, never fabricate funds.
                        if(errors.nextBoolean())break;
                        a=actions.get(errors.nextInt(actions.size()));
                    }
                    if(!act(sim,a))break;
                }
            }
            if(opening)sim.start();
            sim.advance(DT);tick++;
            for(Alien a:sim.aliens)deepest=Math.max(deepest,Math.min(1,a.distance/sim.lengthFor(a)));
        }
        if(!sim.finished())throw new AssertionError("timeout stage "+id);
        return new Result(sim.capsules(),sim.won(),deepest);
    }
    static Best search(int id,CampaignDesign.Tuning t,Geometry g,int variants){
        Best best=null;
        for(int style=0;style<12;style++)for(int seed=0;seed<variants;seed++){
            Plan p=new Plan(style,seed);Result r=play(id,t,g,p,100,0);
            if(best==null||r.pods>best.result.pods||(r.pods==best.result.pods && r.deepest<best.result.deepest))best=new Best(p,r);
        }
        return best;
    }
    static Stats stats(int id,CampaignDesign.Tuning t,Geometry g,Plan p,int skill,int n,long seed){
        int sum=0,win=0,low=0;
        for(int i=0;i<n;i++){Result r=play(id,t,g,p,skill,seed+7919L*i);sum+=r.pods;win+=r.won?1:0;low+=r.pods<=1?1:0;}
        return new Stats(sum/(double)n,win/(double)n,low/(double)n);
    }
    static Candidate evaluate(int id,CampaignDesign.Tuning t,Geometry g,Best best,int n,long seed){
        Stats b=stats(id,t,g,best.plan,0,n,seed);
        Stats good=stats(id,t,g,best.plan,90,n,seed+100000);
        double score=20*(10-best.result.pods)+4*Math.max(0,9-good.mean)+8*Math.max(0,.94-good.wins)
            +Math.max(0,b.mean-1.73)+2*Math.max(0,.70-b.low)+2*Math.max(0,best.result.deepest-.52);
        return new Candidate(t,best,good,b,score);
    }
    static void report(String label,int id,Geometry g,Candidate c){
        Stats a=stats(id,c.t,g,c.best.plan,80,40,481992),b=stats(id,c.t,g,c.best.plan,70,40,481992),
            d=stats(id,c.t,g,c.best.plan,50,40,481992);
        System.out.printf(Locale.ROOT,"%s id=%d budget=%d hp=%.2f reward=%d travel=%.2f waves=%.2f best=%d p90=%.2f win90=%.3f p80=%.2f p70=%.2f p50=%.2f blind=%.2f low=%.3f deepest=%.3f score=%.3f style=%d seed=%d%n",
            label,id,c.t.budget,c.t.hpScale,c.t.reward,c.t.travelScale,c.t.waveScale,c.best.result.pods,c.p90.mean,c.p90.wins,a.mean,b.mean,d.mean,c.blind.mean,c.blind.low,c.best.result.deepest,c.score,c.best.plan.style,c.best.plan.openingSeed);
    }
    static void stage(int id){
        CampaignDesign.Stage old=CampaignDesign.get((id-1)/10+1,(id-1)%10+1);
        CampaignDesign.Tuning original=new CampaignDesign.Tuning(old.budget,1,10,1,1);
        Geometry g=new Geometry(game(id,original));
        Candidate before=evaluate(id,original,g,search(id,original,g,1),24,87631);
        report("BEFORE",id,g,before);
        List<Candidate> list=new ArrayList<>();
        // Preserve wave count, boss count and types. Old ten-alien single-wave stage needs more enemies.
        float waves=id==2?2.4f:1f;
        for(float fraction:new float[]{.45f,.65f,.85f,1f})
          for(float hp:new float[]{1f,1.5f,2f})
            for(int reward:new int[]{4,6}){
                int budget=Math.max(200,Math.round(old.budget*fraction/25)*25);
                CampaignDesign.Tuning t=new CampaignDesign.Tuning(budget,hp,reward,1,waves);
                Best best=search(id,t,g,1);
                if(best.result.pods==10)list.add(evaluate(id,t,g,best,12,91741));
            }
        list.sort(Comparator.comparingDouble(Candidate::score));
        if(list.isEmpty()){
            // Rescue a stage for which reduced budgets cannot be solved by our limited bot.
            for(float travel:new float[]{1.15f,1.35f,1.6f}){
                CampaignDesign.Tuning t=new CampaignDesign.Tuning(old.budget,1,6,travel,waves);
                Best best=search(id,t,g,2);
                if(best.result.pods==10)list.add(evaluate(id,t,g,best,12,91741));
            }
        }
        if(list.isEmpty()){
            System.out.printf("NO_CANDIDATE id=%d%n",id);return;
        }
        list.sort(Comparator.comparingDouble(Candidate::score));
        List<Candidate> validated=new ArrayList<>();
        for(int i=0;i<Math.min(3,list.size());i++){
            Candidate c=list.get(i);Best best=search(id,c.t,g,2);
            // Independent, larger validation sample; all candidates must have a proven full-rescue reference.
            validated.add(evaluate(id,c.t,g,best,80,837091));
        }
        validated.sort(Comparator.comparingDouble(Candidate::score));
        report("SELECT",id,g,validated.get(0));
    }
    static void refine(int id){
        CampaignDesign.Stage old=CampaignDesign.get((id-1)/10+1,(id-1)%10+1);
        Geometry g=new Geometry(game(id,new CampaignDesign.Tuning(old.budget,1,10,1,1)));
        List<Candidate> list=new ArrayList<>();
        int count=0;
        int[] budgets=id==23?new int[]{450,550,650,750}:new int[]{200,275,350,450,550};
        float[] hps=id==23?new float[]{.65f,.8f,1f}:new float[]{1f,1.5f,2f,2.5f};
        float[] times=id==23?new float[]{1.2f,1.5f,1.8f,2.1f}:new float[]{.6f,.8f,1f};
        float[] waves=id==2?new float[]{2.4f,3.2f}:id==23?new float[]{1f}:new float[]{1f,1.5f};
        for(int budget:budgets)for(float hp:hps)for(int reward:new int[]{4,6})for(float travel:times)for(float wave:waves){
            count++;
            CampaignDesign.Tuning t=new CampaignDesign.Tuning(budget,hp,reward,travel,wave);
            Best best=search(id,t,g,1);
            if(best.result.pods==10)list.add(evaluate(id,t,g,best,12,91741));
        }
        list.sort(Comparator.comparingDouble(Candidate::score));
        List<Candidate> validated=new ArrayList<>();
        for(int i=0;i<Math.min(5,list.size());i++){
            Candidate c=list.get(i);Best best=search(id,c.t,g,2);
            validated.add(evaluate(id,c.t,g,best,128,837091));
        }
        validated.sort(Comparator.comparingDouble(Candidate::score));
        System.out.printf("REFINE id=%d tested=%d full=%d%n",id,count,list.size());
        for(int i=0;i<Math.min(3,validated.size());i++)report(i==0?"REFINED":"ALTERNATIVE",id,g,validated.get(i));
        if(validated.isEmpty())System.out.printf("NO_REFINED id=%d%n",id);
    }
    static Plan releasePlan(int id){
        return switch(id){
            case 2 -> new Plan(0,1);
            case 3 -> new Plan(6,0);
            case 4 -> new Plan(0,0);
            case 5 -> new Plan(6,0);
            case 6 -> new Plan(0,0);
            case 7 -> new Plan(6,0);
            case 8 -> new Plan(6,0);
            case 9 -> new Plan(5,0);
            case 10 -> new Plan(5,0);
            case 11 -> new Plan(5,0);
            case 12 -> new Plan(5,0);
            case 13 -> new Plan(5,0);
            case 14 -> new Plan(6,1);
            case 15 -> new Plan(5,0);
            case 16 -> new Plan(0,1);
            case 17 -> new Plan(5,0);
            case 18 -> new Plan(5,0);
            case 19 -> new Plan(5,1);
            case 20 -> new Plan(5,0);
            case 21 -> new Plan(11,0);
            case 22 -> new Plan(5,1);
            case 23 -> new Plan(6,0);
            case 24 -> new Plan(6,0);
            case 25 -> new Plan(6,1);
            case 26 -> new Plan(6,1);
            case 27 -> new Plan(11,1);
            case 28 -> new Plan(5,0);
            case 29 -> new Plan(7,0);
            case 30 -> new Plan(5,0);
            case 31 -> new Plan(5,0);
            default -> throw new IllegalArgumentException("Uncalibrated stage "+id);
        };
    }
    static void validateRelease(int start,int end){
        for(int id=start;id<=end;id++){
            CampaignDesign.Tuning t=CampaignDesign.tuning(id);
            if(t==null)throw new AssertionError("Missing tuning "+id);
            Geometry g=new Geometry(game(id,t));
            Plan plan=releasePlan(id);
            Result best=play(id,t,g,plan,100,0);
            if(!best.won || best.pods!=10)throw new AssertionError("Full rescue failed "+id);
            LevelOne live=new LevelOne((id-1)/10+1,(id-1)%10+1,id-1,false);
            if(live.money()!=t.budget || live.killReward!=t.reward || live.campaignHpScale!=t.hpScale)
                throw new AssertionError("Runtime config mismatch "+id);
            Stats good=stats(id,t,g,plan,90,128,9273511),blind=stats(id,t,g,plan,0,256,9273511);
            System.out.printf(Locale.ROOT,"RELEASE id=%d best=%d p90=%.2f win90=%.3f blind=%.2f low=%.3f deepest=%.3f%n",id,best.pods,good.mean,good.wins,blind.mean,blind.low,best.deepest);
        }
    }
    public static void main(String[] args){
        if(args[0].equals("validate")){validateRelease(Integer.parseInt(args[1]),Integer.parseInt(args[2]));return;}
        if(args[0].equals("refine")){for(int i=1;i<args.length;i++)refine(Integer.parseInt(args[i]));return;}
        int start=Integer.parseInt(args[0]),end=Integer.parseInt(args[1]);
        for(int id=start;id<=end;id++)stage(id);
    }
}
