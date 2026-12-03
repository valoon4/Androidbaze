package com.valoon4.yunotower;
public class AlienSmoke {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args) {
        for(int l=1;l<=8;l++){
            LevelOne s=new LevelOne(1,l,true,true);
            for(LevelOne.Alien a:s.aliens) check(a.traits==0,"legacy traits");
        }
        LevelOne s=new LevelOne(1,10,true,true);
        LevelOne.Alien split=s.aliens[0];split.active=true;
        int n=s.aliens.length;
        s.damage(split,99,LevelOne.GUN,true);
        check(s.aliens.length==n+2 && s.aliens[n].active && s.aliens[n].kind==LevelOne.MINI,"split");
        LevelOne.Alien armored=new LevelOne.Alien(LevelOne.TANK,LevelOne.ARMOR|LevelOne.SHIELD);
        armored.active=true;s.damage(armored,8,LevelOne.GUN,true);
        check(armored.shield==0 && armored.hp==9,"armor shield");
        LevelOne.Alien heat=new LevelOne.Alien(LevelOne.TANK,LevelOne.HEAT);
        heat.active=true;s.damage(heat,2,LevelOne.FIRE,false);check(heat.hp==9,"heat");
        LevelOne.Alien cold=new LevelOne.Alien(LevelOne.TANK,LevelOne.COLD|LevelOne.TIME_RESIST);
        cold.active=true;s.damage(cold,2,LevelOne.ICE,false);check(cold.hp==9 && cold.slowResistance(.5f)==.75f,"cold time");
        for(int id=1;id<=CampaignDesign.PLAYABLE_COUNT;id++){
            int world=(id-1)/10+1,l=(id-1)%10+1;
            LevelOne sim=new LevelOne(world,l,id-1,false);
            int hubs=0;
            for(int i=0;i<sim.pads.length;i++){
                check(sim.ampNeighbors(i,1,false)>=1,"isolated pad");
                if(sim.ampNeighbors(i,1,false)>=2)hubs++;
                float x=sim.pads[i][0],y=sim.pads[i][1];
                check(x>=22 && x<=618 && y>=56 && y<=316,"pad board bounds");
                for(int j=i+1;j<sim.pads.length;j++)
                    check(Math.hypot(x-sim.pads[j][0],y-sim.pads[j][1])>=44,"overlapping pads");
                for(float[][] route:sim.routes) for(int j=0;j<route.length-1;j++){
                    float ax=route[j][0],ay=route[j][1],dx=route[j+1][0]-ax,dy=route[j+1][1]-ay;
                    float f=Math.max(0,Math.min(1,((x-ax)*dx+(y-ay)*dy)/(dx*dx+dy*dy)));
                    check(Math.hypot(x-ax-f*dx,y-ay-f*dy)>=34,"pad on path");
                }
            }
            check(sim.tutorial || hubs>=sim.stage.groups.length,"support hubs");
            if(sim.contentWorld==3){
                for(float[][] route:sim.routes) {
                    check(route[route.length-1][0]==550 && route[route.length-1][1]==200,"station");
                }
                check(sim.contentLevel!=2 || sim.pads.length==6,"micro six pads");
                check(sim.contentLevel!=3 || sim.routes.length==3,"fork three routes");
                boolean[] seen=new boolean[sim.routes.length];
                for(LevelOne.Alien alien:sim.aliens)seen[alien.path]=true;
                for(boolean used:seen)check(used,"all routes scheduled");
            }
            for(int type=1;type<=LevelOne.TOWER_COUNT;type++)
                check(sim.available(type)==(CampaignDesign.unlockedAfter(type)<=(world-1)*10+l-1),"unlock gate");
            for(int i=0;i<Math.min(10,sim.pads.length);i++)sim.build(i,LevelOne.GUN);
            int steps=0;
            while(!sim.finished() && steps++<20000){if(!sim.started())sim.start();sim.advance(.05f);}
            check(sim.finished(),"finite campaign W"+world+" L"+l);
            check(sim.capsules()>=0 && sim.capsules()<=10,"capsules");
        }
        LevelOne support=new LevelOne(2,1,10,false);
        check(support.build(1,LevelOne.AMP) && support.build(0,LevelOne.GUN) && support.build(2,LevelOne.GUN),"support build");
        check(support.ampNeighbors(1,1,true)==2 && support.attackRate(0)>1 && support.attackRate(2)>1,"amp boosts both neighbors");
        LevelOne test=new LevelOne(1,1,0,true);
        check(test.available(LevelOne.AMP) && !new LevelOne(1,1,0,false).available(LevelOne.AMP),"test mode");
        LevelOne multi=new LevelOne(3,4,21,false);
        LevelOne.Alien childParent=multi.aliens[1]; 
        for(LevelOne.Alien alien:multi.aliens) if(alien.kind==LevelOne.SPLITTER){childParent=alien;break;}
        check(childParent.kind==LevelOne.SPLITTER,"splitter in fork");
        childParent.active=true;int old=multi.aliens.length;
        multi.damage(childParent,99,LevelOne.GUN,true);
        check(multi.aliens[old].path==childParent.path && multi.aliens[old+1].path==childParent.path,"splitters inherit route");
        check(LevelOne.ALIEN_NAMES[LevelOne.TANK].equals("Krieger"),"rename");
        LevelOne special=new LevelOne(3,4,21,true,null,null);
        LevelOne.Alien flyer=new LevelOne.Alien(LevelOne.FLYER,0);
        flyer.path=0;
        check(special.lengthFor(flyer)<special.pathLengths[0],"flying shortcut");
        LevelOne.Alien digger=new LevelOne.Alien(LevelOne.DIGGER,0);
        digger.active=true; digger.age=3.1f;
        check(!special.damage(digger,3,LevelOne.GUN,true) && digger.hp==6,"burrow immune");
        special.damage(digger,1,LevelOne.FIRE,false); check(digger.hp==5,"existing burn");
        LevelOne.Alien clone=new LevelOne.Alien(LevelOne.CLONER,0);
        clone.active=true; clone.hp=4; int count=special.aliens.length;
        special.tickSpecial(clone,5);
        LevelOne.Alien copy=special.aliens[count];
        check(copy.cloned && clone.cloned && copy.hp==4,"clone once");
        special.tickSpecial(copy,10);special.tickSpecial(clone,10);
        check(special.aliens.length==count+1,"no recursive clone");
        LevelOne.Alien mother=new LevelOne.Alien(LevelOne.MOTHERSHIP,0);
        mother.active=true; count=special.aliens.length;
        for(int i=0;i<5;i++) special.tickSpecial(mother,4);
        check(special.aliens.length==count+3,"bounded mothership");
        check(special.build(0,LevelOne.GUN),"sabotage tower");
        LevelOne.Alien sab=new LevelOne.Alien(LevelOne.SABOTEUR,0);
        sab.active=true;sab.x=special.pads[0][0];sab.y=special.pads[0][1];
        special.tickSpecial(sab,3);check(special.disabled[0]==2,"sabotage duration");
        LevelOne zsim=new LevelOne(3,5,21,true,null,null);
        LevelOne.Alien zombie=zsim.aliens[0];
        check(zombie.kind==LevelOne.ZOMBIE,"zombie introduced");
        zsim.start();zsim.advance(.01f);
        int cash=zsim.money(); zsim.damage(zombie,99,LevelOne.GUN,true);
        check(!zombie.active && !zombie.resolved && zombie.revivalLeft==5 && zsim.money()==cash,"pending revival");
        for(int i=0;i<101;i++)zsim.advance(.05f);
        check(zombie.active && zombie.revived && zombie.hp==2.5f,"revive after 5s");
        zsim.damage(zombie,99,LevelOne.GUN,true);
        check(zombie.resolved && zsim.money()==cash+10,"reward once");
        LevelOne intro=new LevelOne(1,1,0,false);
        check(intro.tutorial && intro.routes.length==1 && intro.route.length==2 && intro.route[0][1]==intro.route[1][1],"straight tutorial");
        check(intro.pads.length==8 && intro.money()==300 && intro.enemyCount()==24 && intro.waveCount==1 && intro.aliens[0].maxHp==6 && intro.killReward==6,"tutorial layout/budget");
        for(float[] p:intro.pads)check(Math.abs(p[1]-intro.route[0][1])>=52,"tutorial pads beside road");
        LevelOne.TutorialParameters live=new LevelOne.TutorialParameters(intro.money(),intro.tutorialHp,intro.enemyCount(),intro.killReward,intro.stage.travelTime,intro.stage.spawnInterval);
        TutorialBalance.Search reference=TutorialBalance.search(live);
        for(int pad=0;pad<reference.plan().opening().length;pad++)
            for(int tier=0;tier<reference.plan().opening()[pad];tier++)
                TutorialBalance.act(intro,pad+1);
        intro.start();
        for(int i=0;i<2000 && !intro.finished();i++){
            if(i>0 && i%10==0)TutorialBalance.act(intro,TutorialBalance.choose(intro,reference.plan().policy()));
            intro.advance(.05f);
        }
        check(intro.won() && intro.capsules()==10,"tutorial full rescue with good play");
        LevelOne rewardTest=new LevelOne(1,1,0,false);
        rewardTest.start();rewardTest.advance(.05f);
        int beforeReward=rewardTest.money();
        rewardTest.damage(rewardTest.aliens[0],99,LevelOne.GUN,true);
        check(rewardTest.money()==beforeReward+6,"tutorial kill reward");
        LevelOne legacy=new LevelOne(1,2,1,false);
        check(legacy.killReward==CampaignDesign.tuning(2).reward && legacy.aliens[0].maxHp==Math.round(3*CampaignDesign.tuning(2).hpScale),"campaign tuning active");
        LevelOne empty=new LevelOne(1,1,0,false);
        empty.start();for(int i=0;i<2000 && !empty.finished();i++)empty.advance(.05f);
        check(empty.gameOver(),"tutorial punishes no defense");
        for(int remaining=0;remaining<=10;remaining++){
            int visible=0;for(int slot=0;slot<10;slot++)if(LevelOne.podVisible(remaining,slot))visible++;
            check(visible==remaining && LevelOne.podVisible(remaining,9)==(remaining>0),"special last pod");
        }
        check(CampaignDesign.get(1,2).name.equals("Randloop") && CampaignDesign.get(2,1).name.equals("Titanenprüfung"),"old levels shift");
        check(CampaignDesign.get(4,1).name.equals("Endpunkt") && !CampaignDesign.playable(4,2),"old finale preserved");
        check(CampaignDesign.shiftProgress(0)==0 && CampaignDesign.shiftProgress(1)==2 && CampaignDesign.shiftProgress(30)==31,"save migration");
        System.out.println("Alien, campaign geometry and straight tutorial smoke tests passed");
    }
}
