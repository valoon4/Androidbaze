package com.valoon4.yunotower;

/** Original fixed-path layouts inspired by classic tower-defense map challenges. */
final class WorldThree {
    private static final CampaignDesign.Stage[] STAGES={
        new CampaignDesign.Stage("Runway","Eine gerade Strecke: Raketen und Zeitfelder kombinieren.",550,false,0.8f,13f,
            new float[][][]{{{0,200},{550,200}}},new float[][]{{356,238},{404,238},{452,238},{92,238},{140,238},{188,238},{220,158},{268,158},{316,158},{428,158},{476,158},{524,158}},16,19,22,25),
        new CampaignDesign.Stage("Micro","Nur sechs Bauplätze; konzentriere Feuer und Verstärker.",450,true,0.85f,11f,
            new float[][][]{{{190,110},{340,110},{340,200},{550,200}}},new float[][]{{380,158},{428,158},{476,158},{220,70},{268,70},{316,70}},12,15,3),
        new CampaignDesign.Stage("Gabelung","Drei Eingänge, ein gemeinsamer Engpass.",650,false,0.75f,16f,
            new float[][][]{{{0,76},{250,76},{350,200},{550,200}},{{0,200},{550,200}},{{0,310},{250,310},{350,200},{550,200}}},new float[][]{{372,238},{420,238},{468,238},{164,238},{212,238},{260,238},{372,158},{420,158},{468,158},{132,118},{180,118},{228,118}},18,21,24,27),
        new CampaignDesign.Stage("Diagonal","Schräge Wege: kurze Radien direkt am Weg platzieren.",600,false,0.75f,15f,
            new float[][][]{{{0,310},{235,76},{440,76},{510,200},{550,200}}},new float[][]{{324,118},{372,118},{420,118},{186,184},{220,150},{254,116},{66,304},{100,270},{134,236}},16,20,24,28),
        new CampaignDesign.Stage("Pinball","Zwei Richtungen um die zentralen Feuerstellungen.",650,true,0.72f,20f,
            new float[][][]{{{0,78},{460,78},{460,280},{160,280},{160,200},{550,200}},{{0,315},{80,315},{80,126},{340,126},{340,200},{550,200}}},new float[][]{{324,238},{372,238},{420,238},{500,62},{500,110},{500,158},{36,174},{36,222},{36,270},{500,278},{548,278},{596,278}},18,22,26,3),
        new CampaignDesign.Stage("Wellenbrecher","Mehrfach an denselben Türmen vorbei: Flächenangriffe nutzen.",650,false,0.7f,18f,
            new float[][][]{{{0,200},{100,80},{200,310},{300,80},{400,310},{500,200},{550,200}}},new float[][]{{410,232},{444,198},{478,164},{204,102},{204,150},{204,198},{26,240},{60,206},{94,172},{300,182},{300,230},{300,278}},18,22,26,30),
        new CampaignDesign.Stage("Zange","Zwei getrennte Fronten treffen erst vor den Kapseln zusammen.",650,false,0.7f,15f,
            new float[][][]{{{0,76},{370,76},{510,200},{550,200}},{{0,310},{370,310},{510,200},{550,200}}},new float[][]{{370,256},{404,222},{438,188},{260,118},{308,118},{356,118},{92,270},{140,270},{188,270},{68,118},{116,118},{164,118}},20,24,28,32),
        new CampaignDesign.Stage("Inseln","Getrennte Feuerinseln: baue nicht alles am Eingang.",650,false,0.7f,18f,
            new float[][][]{{{0,110},{110,110},{110,270},{285,270},{285,85},{465,85},{465,200},{550,200}}},new float[][]{{148,230},{196,230},{244,230},{324,126},{372,126},{420,126},{68,150},{68,198},{68,246}},20,24,28,32),
        new CampaignDesign.Stage("Kreuzfeuer","Kreuzende Routen: Zeit und Flächenschaden am Schnittpunkt.",700,false,0.65f,16f,
            new float[][][]{{{0,80},{260,200},{400,310},{510,200},{550,200}},{{0,310},{260,200},{400,76},{510,200},{550,200}}},new float[][]{{330,200},{364,166},{398,132},{68,198},{116,198},{164,198},{450,68},{484,102},{518,136},{250,152},{284,118},{318,84}},20,24,28,32),
        new CampaignDesign.Stage("Endpunkt","Drei Fronten, Elite-Eigenschaften und ein Titanenfinale.",750,true,0.65f,16f,
            new float[][][]{{{0,76},{160,76},{160,150},{400,150},{510,200},{550,200}},{{0,200},{550,200}},{{0,310},{160,310},{160,250},{400,250},{510,200},{550,200}}},new float[][]{{450,92},{484,126},{518,160},{204,110},{252,110},{300,110},{204,294},{252,294},{300,294},{442,312},{476,278},{510,244}},22,26,30,4)
    };
    static CampaignDesign.Stage get(int level){return STAGES[level-1];}
}
