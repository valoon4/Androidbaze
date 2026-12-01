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
        for(int world=1;world<=2;world++)for(int l=1;l<=10;l++){
            LevelOne sim=new LevelOne(world,l,(world-1)*10+l-1,false);
            int hubs=0;
            for(int i=0;i<sim.pads.length;i++){
                check(sim.ampNeighbors(i,1,false)>=1,"isolated pad");
                if(sim.ampNeighbors(i,1,false)>=2)hubs++;
                float x=sim.pads[i][0],y=sim.pads[i][1];
                check(x>=22 && x<=618 && y>=56 && y<=316,"pad board bounds");
                for(int j=i+1;j<sim.pads.length;j++)
                    check(Math.hypot(x-sim.pads[j][0],y-sim.pads[j][1])>=44,"overlapping pads");
                for(int j=0;j<sim.route.length-1;j++){
                    float ax=sim.route[j][0],ay=sim.route[j][1],dx=sim.route[j+1][0]-ax,dy=sim.route[j+1][1]-ay;
                    float f=Math.max(0,Math.min(1,((x-ax)*dx+(y-ay)*dy)/(dx*dx+dy*dy)));
                    check(Math.hypot(x-ax-f*dx,y-ay-f*dy)>=34,"pad on path");
                }
            }
            check(hubs>=sim.stage.groups.length,"support hubs");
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
        System.out.println("Alien and campaign geometry smoke tests passed");
    }
}
