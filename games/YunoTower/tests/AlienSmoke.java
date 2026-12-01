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
            LevelOne sim=new LevelOne(world,l,true,true);
            for(int i=0;i<10;i++)sim.build(i,LevelOne.GUN);
            int steps=0;
            while(!sim.finished() && steps++<20000){if(!sim.started())sim.start();sim.advance(.05f);}
            check(sim.finished(),"finite campaign W"+world+" L"+l);
            check(sim.capsules()>=0 && sim.capsules()<=10,"capsules");
        }
        System.out.println("Alien smoke tests passed");
    }
}
