package com.valoon4.yunotower;

/** Curated prototype campaign: geometry, budgets, introductions and wave sizes. */
final class CampaignDesign {
    static final int[] UNLOCK_AFTER={0,0,3,7,4,5,6,8,9,10};
    static final int PLAYABLE_COUNT=31, REVISION=2;
    static final int TOTAL_LEVELS=40;
    static int id(int world,int level) { return (world-1)*10+level; }
    static boolean playable(int world,int level) {
        return world>=1 && world<=4 && level>=1 && level<=10 && id(world,level)<=PLAYABLE_COUNT;
    }
    static int shiftProgress(int old) {
        return old<=0?0:Math.min(TOTAL_LEVELS,old+1);
    }
    static final int TUTORIAL_HP=6, TUTORIAL_REWARD=6;
    private static final Stage TUTORIAL=new Stage("Erstkontakt","Baue Türme neben die Straße.",300,false,.75f,9f,
        new float[][][]{{{38,180},{386,180}}},
        new float[][]{{103,128},{151,128},{257,128},{305,128},{103,232},{151,232},{257,232},{305,232}},24);
    // Independent per-stage calibration. Level 1 remains the approved tutorial.
    static final class Tuning {
        final int budget,reward;
        final float hpScale,travelScale,waveScale;
        Tuning(int budget,float hpScale,int reward,float travelScale,float waveScale){
            if(budget<0 || reward<0 || hpScale<=0 || travelScale<=0 || waveScale<=0)
                throw new IllegalArgumentException("Invalid campaign tuning");
            this.budget=budget;this.hpScale=hpScale;this.reward=reward;
            this.travelScale=travelScale;this.waveScale=waveScale;
        }
    }
    static Tuning tuning(int id) {
        return switch(id) {
            case 2 -> new Tuning(350,2.50f,4,1.00f,3.20f);
            case 3 -> new Tuning(275,2.50f,4,0.80f,1.00f);
            case 4 -> new Tuning(550,1.00f,6,0.60f,1.50f);
            case 5 -> new Tuning(550,2.50f,6,0.60f,1.50f);
            case 6 -> new Tuning(550,2.50f,4,0.60f,1.50f);
            case 7 -> new Tuning(275,1.00f,6,1.00f,1.50f);
            case 8 -> new Tuning(450,2.00f,4,0.60f,1.50f);
            case 9 -> new Tuning(550,2.00f,6,1.00f,1.00f);
            case 10 -> new Tuning(450,1.00f,4,0.60f,1.50f);
            case 11 -> new Tuning(700,1.50f,6,1.00f,1.00f);
            case 12 -> new Tuning(650,1.50f,4,1.00f,1.00f);
            case 13 -> new Tuning(650,2.00f,6,1.00f,1.00f);
            case 14 -> new Tuning(550,1.50f,4,1.00f,1.00f);
            case 15 -> new Tuning(550,1.50f,6,1.00f,1.00f);
            case 16 -> new Tuning(325,1.00f,6,1.00f,1.00f);
            case 17 -> new Tuning(650,2.00f,4,1.00f,1.00f);
            case 18 -> new Tuning(600,1.50f,6,1.00f,1.00f);
            case 19 -> new Tuning(700,1.50f,6,1.00f,1.00f);
            case 20 -> new Tuning(600,1.50f,6,1.00f,1.00f);
            case 21 -> new Tuning(475,1.50f,6,1.00f,1.00f);
            case 22 -> new Tuning(350,1.00f,4,1.00f,1.00f);
            case 23 -> new Tuning(550,1.00f,6,2.10f,1.00f);
            case 24 -> new Tuning(650,1.50f,6,1.00f,1.00f);
            case 25 -> new Tuning(500,1.50f,6,1.00f,1.00f);
            case 26 -> new Tuning(650,1.00f,6,1.00f,1.00f);
            case 27 -> new Tuning(650,1.50f,6,1.00f,1.00f);
            case 28 -> new Tuning(550,1.00f,4,1.00f,1.00f);
            case 29 -> new Tuning(425,1.00f,4,1.00f,1.00f);
            case 30 -> new Tuning(600,1.00f,4,1.00f,1.00f);
            case 31 -> new Tuning(750,1.00f,6,1.00f,1.00f);
            default -> null;
        };
    }
    static final class Stage {
        final String name, lesson;
        final int layout,budget;
        final int[] groups,waves;
        final boolean boss;
        final float spawnInterval, travelTime;
        final float[][][] customRoutes;
        final float[][] customPads;
        Stage(Stage original,Tuning t) {
            name=original.name;lesson=original.lesson;layout=original.layout;boss=original.boss;
            budget=t.budget;spawnInterval=original.spawnInterval;travelTime=original.travelTime*t.travelScale;
            groups=original.groups;customRoutes=original.customRoutes;customPads=original.customPads;
            waves=original.waves.clone();
            for(int i=0;i<waves.length;i++) if(!boss || i!=waves.length-1)
                waves[i]=Math.max(1,Math.round(waves[i]*t.waveScale));
        }
        Stage(String name,String lesson,int layout,int budget,boolean boss,float spawnInterval,int[] groups,int... waves) {
            this.name=name;this.lesson=lesson;this.layout=layout;this.budget=budget;
            this.boss=boss;this.spawnInterval=spawnInterval;this.groups=groups;this.waves=waves;
            travelTime=16;customRoutes=null;customPads=null;
        }
        Stage(String name,String lesson,int budget,boolean boss,float interval,float travelTime,float[][][] routes,float[][] pads,int... waves) {
            this.name=name;this.lesson=lesson;layout=4;this.budget=budget;this.boss=boss;
            spawnInterval=interval;this.travelTime=travelTime;customRoutes=routes;customPads=pads;this.waves=waves;
            groups=new int[pads.length/3];
        }
    }
    private static Stage st(String n,String h,int map,int cash,boolean boss,float interval,int[] groups,int... waves) {
        return new Stage(n,h,map,cash,boss,interval,groups,waves);
    }
    private static int[] gr(int... g) { return g; }
    private static final Stage[] STAGES={
        st("Randloop","Bau einen Kugelturm und starte die Welle.",0,1000,false,1f,gr(0,1,2,3),10),
        st("Spiralfalle","Nutze Stellen, an denen Aliens zweimal vorbeilaufen.",1,600,false,1f,gr(0,2,4,5),10,12,14),
        st("Der Zyklopenboss","Slow-Türme halten den Boss länger in Reichweite.",1,600,true,.95f,gr(0,1,3,4),10,12,14,3),
        st("Feuerkorridor","Feuer wirkt am besten direkt am Weg.",2,600,false,.95f,gr(0,1,2),12,14,16),
        st("Fernkampf","Raketen brauchen Abstand; schnelle Aliens entkommen kurzen Radien.",2,600,false,.9f,gr(0,1,2,3),12,14,16),
        st("Kälteschock","Eis und Kugeln kombinieren, dann den Boss stoppen.",2,650,true,.9f,gr(0,1,2,3),12,14,16,3),
        st("Kettenreaktion","Elektro trifft mehrere Aliens; freie Plätze dürfen weit weg sein.",3,600,false,.8f,gr(0,1,2),14,16,18),
        st("Panzerkolonne","Gift und Elemente umgehen physische Panzerung.",2,650,false,.9f,gr(0,1,2,3),12,15,18),
        st("Zeitfalle","Zeitbubble an einer Kurve hält Splitter und Minis auf.",3,650,false,.85f,gr(0,2,3),12,15,18),
        st("Titanenprüfung","Verstärker in die Mitte einer Dreiergruppe bauen.",1,700,true,.85f,gr(0,2,4,5),14,16,18,3),
        st("Panzerfront","Gepanzerte Tanks: physische Angriffe allein sind schwächer.",0,650,false,.85f,gr(0,1,2,3),14,16,18),
        st("Hitzeschild","Hitzefeste Gegner mit anderen Elementen bekämpfen.",3,650,false,.8f,gr(0,1,2,3),14,17,20),
        st("Frostbruch","Kälteresistenz und schnelle Gegner verlangen eine Mischung.",2,650,false,.85f,gr(0,1,2,3),14,16,19),
        st("Isolation","Elektroresistenz macht alternative Schadensquellen wichtig.",1,650,false,.8f,gr(0,1,3,4),15,17,20),
        st("Giftlabor","Giftresistente Bosse mit direktem Schaden stoppen.",2,700,true,.85f,gr(0,1,2,3),14,17,20,3),
        st("Zeitbruch","Zeitresistente Aliens: baue nicht nur Verlangsamung.",3,650,false,.8f,gr(0,1,2,3),15,18,20),
        st("Regeneration","Regenerierende Gegner mit konzentriertem Schaden besiegen.",1,700,false,.8f,gr(0,2,4,5),15,18,21),
        st("Schildwall","Schilde und Phantom-Gegner: mehrere Schadensquellen einsetzen.",0,700,false,.8f,gr(0,1,2,3),16,18,21),
        st("Berserkerjagd","Heiler und Berserker brauchen frühzeitigen Schaden.",3,700,false,.75f,gr(0,1,2,3),16,19,22),
        st("Goldener Titan","Kombinierte Eigenschaften und eine letzte Bosswelle.",1,750,true,.75f,gr(0,1,4,5),16,19,22,3)
    };
    static Stage get(int world,int level) {
        if(!playable(world,level)) throw new IllegalArgumentException("Unimplemented level");
        int current=id(world,level);
        if(current==1) return TUTORIAL;
        int original=current-1;
        return original>20?WorldThree.get(original-20):STAGES[original-1];
    }
    static int unlockedAfter(int type) { return UNLOCK_AFTER[type]; }
    // A fourth route, with two broad parallel corridors and the same right-hand station.
    static final float[][] SWITCHBACK={{0,76},{510,76},{510,170},{95,170},{95,280},{480,280},{480,200},{550,200}};
    // Each group contains three non-overlapping pads, 48 units apart on neighboring links.
    // Amp tier 1 has radius 54; a middle support pad can therefore reach both neighbors.
    private static final float[][][][] GROUPS={
        {{{110,122},{158,122},{206,122}},{{430,122},{478,122},{526,122}},
         {{110,252},{158,252},{206,252}},{{532,166},{532,214},{532,262}}},
        {{{110,111},{158,111},{206,111}},{{360,111},{408,111},{456,111}},
         {{200,289},{248,289},{296,289}},{{390,289},{438,289},{486,289}},
         {{545,158},{545,206},{545,254}},{{98,185},{98,233},{98,281}}},
        {{{60,122},{108,122},{108,170}},{{230,155},{278,155},{326,155}},
         {{230,229},{278,229},{326,229}},{{430,155},{430,203},{430,251}}},
        {{{140,123},{188,123},{236,123}},{{330,123},{378,123},{426,123}},
         {{170,224},{218,224},{266,224}},{{330,224},{378,224},{426,224}}}
    };
    static float[][] pads(Stage stage) {
        if(stage.customPads!=null) return stage.customPads;
        float[][] result=new float[stage.groups.length*3][2];
        int i=0;
        for(int group:stage.groups) for(float[] pad:GROUPS[stage.layout][group]) result[i++]=pad.clone();
        return result;
    }
}
