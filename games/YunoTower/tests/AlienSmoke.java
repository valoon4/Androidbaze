package com.valoon4.yunotower;
public class AlienSmoke {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args) {
        for(int l=1;l<=7;l++){
            LevelOne s=new LevelOne(1,l,true,true);
            for(LevelOne.Alien a:s.aliens) check(a.traits==0,"legacy traits");
        }
        LevelOne s=new LevelOne(1,9,true,true);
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
        for(int world=1;world<=3;world++)for(int l=1;l<=10;l++){
            LevelOne sim=new LevelOne(world,l,(world-1)*10+l-1,false);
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
            check(hubs>=sim.stage.groups.length,"support hubs");
            if(world==3){
                for(float[][] route:sim.routes) {
                    check(route[route.length-1][0]==550 && route[route.length-1][1]==200,"station");
                }
                check(l!=2 || sim.pads.length==6,"micro six pads");
                check(l!=3 || sim.routes.length==3,"fork three routes");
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
        LevelOne support=new LevelOne(1,10,9,false);
        check(support.build(1,LevelOne.AMP) && support.build(0,LevelOne.GUN) && support.build(2,LevelOne.GUN),"support build");
        check(support.ampNeighbors(1,1,true)==2 && support.attackRate(0)>1 && support.attackRate(2)>1,"amp boosts both neighbors");
        LevelOne test=new LevelOne(1,1,0,true);
        check(test.available(LevelOne.AMP) && !new LevelOne(1,1,0,false).available(LevelOne.AMP),"test mode");
        LevelOne multi=new LevelOne(3,3,20,false);
        LevelOne.Alien childParent=multi.aliens[1]; 
        for(LevelOne.Alien alien:multi.aliens) if(alien.kind==LevelOne.SPLITTER){childParent=alien;break;}
        check(childParent.kind==LevelOne.SPLITTER,"splitter in fork");
        childParent.active=true;int old=multi.aliens.length;
        multi.damage(childParent,99,LevelOne.GUN,true);
        check(multi.aliens[old].path==childParent.path && multi.aliens[old+1].path==childParent.path,"splitters inherit route");
        check(LevelOne.ALIEN_NAMES[LevelOne.TANK].equals("Krieger"),"rename");
        LevelOne special=new LevelOne(3,3,20,true);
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
        LevelOne zsim=new LevelOne(3,4,20,true);
        LevelOne.Alien zombie=zsim.aliens[0];
        check(zombie.kind==LevelOne.ZOMBIE,"zombie introduced");
        zsim.start();zsim.advance(.01f);
        int cash=zsim.money(); zsim.damage(zombie,99,LevelOne.GUN,true);
        check(!zombie.active && !zombie.resolved && zombie.revivalLeft==5 && zsim.money()==cash,"pending revival");
        for(int i=0;i<101;i++)zsim.advance(.05f);
        check(zombie.active && zombie.revived && zombie.hp==2.5f,"revive after 5s");
        zsim.damage(zombie,99,LevelOne.GUN,true);
        check(zombie.resolved && zsim.money()==cash+10,"reward once");
        System.out.println("Alien and campaign geometry smoke tests passed");
    }
}
