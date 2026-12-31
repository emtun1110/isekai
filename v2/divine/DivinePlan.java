package vn.isekai;

import static java.lang.Math.*;

/** Pure client art. Distances squared in blocks, lengths in model pixels. */
final class DivinePlan {
    enum Bone { ROOT, HEAD, CHEST, LEFT, RIGHT, LEFT_LEG, RIGHT_LEG }
    interface Sink {
        void joint(Bone bone);
        // Tapered prism along local Y. a and b are the bottom and top half-width.
        void piece(double x,double y,double z,double a,double b,double height,
                   double depth,double roll,double pitch,int rgb,int tile,boolean lit);
    }
    static final int[] FORMS={1,2,4,5,6,8};
    static int rank(int f){return f%500==0?4:f%100==0?3:f%50==0?2:f%10==0?1:0;}
    static int form(int f,int phase){
        if(f<=2500&&f%500==0)return min(FORMS[f/500]-1,(phase-1)/5);
        return ((phase-1)/3)%6;
    }
    static int detail(double d,int density,boolean lite){
        if(!Double.isFinite(d)||d<0||d>96*96||density>=2)return -1;
        int q=d<=256?3:d<=1024?2:d<=2304?1:0;
        return min(q,lite||density==1?1:3);
    }
    static final int[] JEWEL={0x81faff,0xff8b43,0xcda3ff,0xff487c,0x98ffaa,
        0xffdf76,0x80acff,0xf29aff,0x45ffd5,0xe8f2ff};
    static final int[] METAL={0x314265,0x612333,0x392455,0x481932,0x143d38,
        0x523826,0x172a59,0x461b56,0x153651,0x333957};
    static final int[] TRIM={0xd3eaff,0xffb455,0xd4aaff,0xe79469,0xb2ec84,
        0xffdc8c,0x99defa,0xffbeee,0x94faef,0xffde9e};
    // Lunar, genesis, abyss, time, eternity chapters.
    static final int[][] ASCENT={{},{0,5},{8,5,3,9},{2,7,3,1,6},{5,8,6,2,0,9},{9,0,8,2,5,6,3,9}};
    static final int[] SIDES={-1,1};
    final Sink out;
    final int tier,q,stage,kind,gem,metal,gold,code;
    final double time,beat,cast,wind,reach;
    final boolean humanoid;
    DivinePlan(Sink out,int floor,int phase,int move,int event,double age,double span,
               double tick,int motion,int q,boolean humanoid,double width){
        this.out=out;this.q=q;this.humanoid=humanoid;
        tier=rank(floor);stage=form(floor,phase);
        code=floor/5;
        int chapter=tier==4&&floor<=2500?floor/500:0;
        kind=chapter==0?(code%7+code/10+stage)%10:ASCENT[chapter][stage];
        gem=JEWEL[kind];metal=METAL[kind];gold=TRIM[kind];
        time=motion==0?0:tick*(motion==1?.023:.055);
        beat=sin(time+kind);
        cast=motion==0||event==6?0:sin(PI*min(1,max(0,age/max(1,span))))*(motion==1?.35:1);
        wind=.11*beat+cast*(.23+.035*(move%6));
        reach=max(1,min(1.8,width));
    }
    void plate(double x,double y,double z,double a,double b,double h,double d,
               double roll,double pitch,int color,int tile){
        out.piece(x,y,z,a,b,h,d,roll,pitch,color,tile,tile==3);
    }
    void blade(double x,double y,double z,double w,double h,double angle,int c){
        plate(x,y,z,w,.035,h,w*.62,angle,0,c,c==gem?3:1);
    }
    void crystal(double x,double y,double z,double w,double h,double angle){
        plate(x,y,z,w,.055,h,w,angle,0,gem,3);
        plate(x-sin(angle)*h*.73,y+cos(angle)*h*.73,z,.055,w,h*.46,w,angle,0,gold,1);
    }
    void draw(){
        if(q<0)return;
        out.joint(Bone.ROOT);
        if(tier>=2||q>=2)halo();
        if(q>0)wings();
        if(tier>=2&&q>=2)regalia();
        if(!humanoid){
            // Floating regalia above non-biped models. No guessed humanoid joints.
            crown(-10,0);
            if(q>0)for(int s:SIDES)crystal(s*9*reach,-3+beat,0,1,4+s*.2,s*.25);
            return;
        }
        out.joint(Bone.HEAD);
        crown(-8,-.5);
        if(q==0)return;
        for(int s:SIDES){
            if(tier>=2){
                // Open visor leaves the original eye line visible.
                blade(s*2.3,-6.32,-5.04,.64,4.35,s*1.18,gold);
                blade(s*2.8,-1.18,-4.83,.55,3.22,s*.89,metal);
                if(q>=2)crystal(s*4.23,-3.76,-4.7,.41,1.56,s*.18);
            }
            plate(s*4.34,-2,-2,.64,.85,5,4,s*.11,0,metal,0);
            blade(s*3.72,-2,-4.64,.66,4,s*.19,gold);
        }
        out.joint(Bone.CHEST);
        plate(0,4,-2.76,3.1,4.6,7,1.25,0,0,metal,2);
        for(int s:SIDES){
            blade(s*2.35,3.3,-3.62,.68,5.6,-s*.98,gold);
            plate(s*3.25,11,0,1.9,1.23,5,5.3,-s*.22,0,metal,1);
            if(q>=2)for(int i=0;i<3;i++)
                plate(s*1.6,6.4+i*1.5,-3.55+i*.085,1.38,1.66,1.1,.46,-s*.24,0,i==1?gold:metal,1);
        }
        crystal(0,4.4,-4.08,1.08,3.3+cast,0);
        if(q>=2)mantle();
        for(int s:SIDES){
            out.joint(s<0?Bone.RIGHT:Bone.LEFT);
            plate(s,0,0,2.5,3.45,4.8,6.3,s*.13,0,metal,2);
            plate(s,-2,0,3.5,3.12,.76,6.54,s*.13,0,gold,1);
            for(int i=0;i<min(1+tier,q+1);i++)
                blade(s*(3+i*.46),-1-i*.72,1.45-i,1,3+tier*.68-i*.24,s*(.46+i*.17),i%2==0?gold:gem);
            plate(s,6.9,0,2.37,2.2,4.7,4.85,0,0,metal,2);
            blade(s,6.9,-2.55,.8,4.3,0,gem);
            if(q>=2&&tier>=2)blade(s*3.4,6,.4,.86,6+stage*.35,s*.3,gold);
            out.joint(s<0?Bone.RIGHT_LEG:Bone.LEFT_LEG);
            plate(0,7,0,2.24,2.36,7.6,4.8,0,0,metal,0);
            plate(0,4,-2.6,1.2,2,3.6,1,0,0,gold,1);
            if(q>=2)blade(0,6,-3.23,.62,4.8,PI,gem);
        }
    }
    void crown(double y,double z){
        plate(0,y,z,4.66,4.88,1.4,9.3,0,0,metal,2);
        plate(0,y-.72,z,4.86,4.65,.42,9.36,0,0,gold,1);
        crystal(0,y-.52,z-4.95,.92,2.72+stage*.32,0);
        for(int s:SIDES){
            double bend=.24+.12*(kind%4);
            for(int i=0;i<=min(q,tier+1);i++){
                double a=s*(bend-i*.12);
                double h=2.8+tier*.82+stage*.24+((code>>i)&1)*1.35-i*.63;
                blade(s*(3.7-i*1.08),y-h*.36,z-1-i,1.02-i*.13,h,a,i%2==0?gold:gem);
                if(q>=2&&tier>=2)blade(s*(3.7-i*1.08+sin(s*a)*h*.23),y-h*.51,z-1.75-i,.23,h*.52,a,gem);
            }
        }
    }
    void mantle(){
        for(int i=-2;i<=2;i++){
            double swing=.16+abs(i)*.085+wind*.32;
            double length=13+tier-abs(i)*1.45;
            plate(i*2.22,2+length*.5,3.6+sin(swing)*length*.5,1.48,1.03,length,.58,
                  -i*.045,swing,metal,2);
            blade(i*2.26,2+length,3.6+sin(swing)*length,1.14,2.3,PI,gold);
        }
    }
    void halo(){
        double radius=(8+tier*1.55+stage*.44+cast*1.6)*reach;
        double spin=time*.19+code%21;
        int n=q==0?8:q==1?12:q==2?20:32;
        for(int i=0;i<n;i++){
            double a=spin+i*PI*2/n,dx=cos(a),dy=sin(a);
            double x=radius*dx,y=radius*dy-3;
            boolean cardinal=i%(n/4)==0;
            plate(x,y,7,.38,.38,2*radius*tan(PI/n)*.99,.6,a,0,cardinal?gem:gold,cardinal?3:1);
            if(q>0&&cardinal)crystal(x,y,6,1.25,4.5,a+PI/2);
            if(tier>=2&&q>=2){
                double k=cardinal?3.52:((code>>(i%9))&1)==0?1.52:.79;
                plate((radius-1.4)*dx,(radius-1.4)*dy-3,7,.21,.16,k,.44,a+PI/2,0,gem,3);
            }
        }
        if(q<2||tier<2)return;
        // Counter-rotating chapter seal. Satellite blades and clock hands stay behind the body.
        int sigil=tier==4?kind:(code/10)%10;
        int count=3+sigil%5;
        if(tier==4&&stage>=4)count=2;
        for(int j=0;j<count;j++){
            double a=j*2*PI/count-spin,dx=cos(a),dy=sin(a),r=radius+2;
            double x=r*dx,y=r*dy-3;
            switch(sigil){
                case 0,2 -> {
                    for(int i=-3;i<=3;i++){
                        double b=a+i*.41;
                        plate(x+cos(b)*2.1,y+sin(b)*2.1,6,.61-abs(i)*.17,.61-abs(i)*.17,
                            .98,.64,b,0,i==0?gem:gold,i==0?3:1);
                    }
                }
                case 1,3 -> {
                    blade(x,y,7,1.65,7,a+PI/2,gold);
                    blade(x,y,6,.82,5.7,a+PI/2,gem);
                    plate(x,y,6,.32,.32,5,.74,a,0,metal,1);
                }
                case 5,8 -> {
                    plate(x,y,6,.81,.19,6,1,a+PI/2,0,gold,2);
                    crystal(x,y,5,1.3,3.3,a);
                }
                default -> {
                    for(int s:SIDES)blade(x-s*dy,y+s*dx,6,.86,5,a+PI/2+s*.38,gold);
                    crystal(x,y,5,.77,3.4,a+PI/2);
                }
            }
        }
        if(tier==4&&code==400){
            for(int i=0;i<2;i++){
                double a=time*(i==0?.26:1.13),l=radius*(i==0?.65:.9);
                blade(cos(a)*l*.5,-3+sin(a)*l*.5,6,.69,l,a+PI/2,i==0?gold:gem);
            }
        }
    }
    // Keep the silhouette of each landmark even as its element changes.
    void regalia(){
        int emblem=switch(code){
            case 100 -> 0; // Tinh De
            case 200 -> 1; // Origin
            case 300 -> 2; // Abyssion
            case 400 -> 3; // Chronos
            case 500 -> 4; // Eternity
            default -> 5+((code/10-1)%10);
        };
        double r=(12+.4*tier)*reach;
        for(int s:SIDES){
            double x=s*r,y=-4+.86*beat+s*.5;
            switch(emblem){
                case 0 -> { // Twin slender crescents change to a solar disk
                    for(int i=-5;i<=5;i++){
                        double a=i*(stage==0?.36:.57);
                        double w=.82-.12*abs(i);
                        plate(x+s*4*cos(a),y+4*sin(a),1,w,w,stage==0?1.62:2.4,1,s*a,0,
                              i%2==0?gem:gold,i%2==0?3:1);
                    }
                    crystal(x,y,1,1.17,3.35,0);
                }
                case 1 -> { // Seed and unfolding petals
                    int petals=3+stage*2;
                    for(int j=0;j<petals;j++){
                        double a=s*time*.32+2*PI*j/petals;
                        blade(x+cos(a)*2.42,y+sin(a)*2.42,1,1.06,4.7,a+PI/2,gold);
                    }
                    crystal(x,y,0,1.31,3.8,time*.26);
                }
                case 2 -> { // Articulated vertebrae and tusks
                    for(int j=0;j<6+stage;j++){
                        double a=wind+j*.32;
                        double u=x+s*2.5*sin(a),v=y+j*1.82;
                        plate(u,v,2,1.18,.85,2,1.5,-s*.39*cos(a),0,metal,2);
                        blade(u+s,v,1,.6,3,s*1.13,j%3==0?gem:gold);
                    }
                }
                case 3 -> { // Split hourglass
                    for(int a:SIDES){
                        plate(x,y+a*2,1,2.2,.23,4,1,a<0?PI:0,0,gem,3);
                        plate(x,y+a*4,1,2.84,2.84,.56,1.55,0,0,gold,1);
                        plate(x+a*2.58,y,1,.25,.25,8,.96,0,0,gold,1);
                    }
                    crystal(x,y,0,.6,1.36,time);
                }
                case 4 -> { // Crown of twelve rays
                    for(int j=0;j<6;j++){
                        double a=(j-2.5)*.4;
                        blade(x+s*3*sin(a),y-3*cos(a),1,.79,4+stage*.42,s*a,j%2==0?gold:gem);
                    }
                    crystal(x,y,0,1.7,4.6,time*.23);
                }
                default -> {
                    // Ten relic outlines, each bearing the five-bit chapter engraving.
                    int relic=emblem-5;
                    double angle=s*(.08+.06*relic+wind*.36);
                    double length=7+relic*.47;
                    blade(x,y,1,1+relic*.12,length,angle,metal);
                    blade(x,y,.2,.42,length*.94,angle,gem);
                    double bx=x-sin(angle)*length*.46,by=y+cos(angle)*length*.46;
                    plate(bx,by,1,.52,.52,4+relic*.35,1,angle+PI/2,0,gold,1);
                    crystal(bx,by,.2,.86,2.1,angle);
                    for(int j=0;j<5;j++){
                        double d=(j-2)*1.4;
                        blade(bx+d*cos(angle),by+d*sin(angle),.49,.38,
                            ((code/10>>j)&1)==1?2.4:1,angle+(relic%2)*PI,gold);
                    }
                    if(relic%3==1)for(int k:SIDES)
                        blade(x+k*1.7,y,1,.6,length*.8,angle+k*.23,gem);
                    if(relic%3==2)for(int j=-3;j<=3;j++){
                        double a=angle+j*.4;
                        blade(bx+3*cos(a),by+3*sin(a),1,.48,2.8,a+PI/2,gold);
                    }
                }
            }
        }
    }
    double sweep(int j,int pairs){
        double u=j/(pairs-1.);
        return switch(code){
            case 100 -> .44-.82*u; // wide moon wings
            case 200 -> .88-1.05*u; // ascending plumage
            case 300 -> .29-1.24*u; // downturned dragon mantle
            case 400 -> .58-1.1*u;
            case 500 -> .96-1.82*u;
            default -> .52+.062*(code%6)-1.27*u;
        };
    }
    void wings(){
        int pairs=tier<2?1:tier==2?2:tier==3?3:2+min(4,(stage+1)/2);
        if(q==1)pairs=min(2,pairs);
        if(q==2)pairs=min(3,pairs);
        int count=q==1?3:q==2?5:7+tier;
        double span=(7+tier*3+(code%5)*.74+cast*2)*reach;
        for(int side:SIDES)for(int j=0;j<pairs;j++){
            double sweep=pairs==1?.34:sweep(j,pairs);
            double flap=wind*.32+.05*sin(time*1.45+j);
            double arm=sweep+flap,baseX=side*3.2*reach,baseY=3+j;
            double length=span*.68;
            double elbow=baseX+side*length*cos(arm),ey=baseY-length*sin(arm);
            double z=5+j*1.68+beat*.45;
            plate((baseX+elbow)/2,(baseY+ey)/2,z,1.18,.81,length,1.34,
                  side*(PI/2-arm),0,metal,2);
            if(q>=2)crystal(elbow,ey,z-.72,1.1,2.9,side*(PI/2-arm));
            for(int i=0;i<count;i++){
                double u=i/(count-1.);
                double a=arm+.29-.91*u;
                if(code==400)a=arm+.17-.44*u;
                if(code==300)a+=.24*cos(u*2*PI);
                double l=span*(.68-.35*u)*(kind%3==1&&i%2==1?.68:1);
                double x=elbow-side*length*.88*u*cos(arm);
                double y=ey+length*.88*u*sin(arm);
                double rot=side*(PI/2-a);
                double tipX=x+side*l*cos(a),tipY=y-l*sin(a);
                double w=span/count*(code==300?1.26:code==400?.56:.86);
                blade((x+tipX)/2,(y+tipY)/2,z+.12*i,w,l,rot,i==0?gold:metal);
                if(q>=2)blade(x+(tipX-x)*.56,y+(tipY-y)*.56,z+.12*i-w*.36,
                         w*.34,l*.83,rot,(i+stage)%3==0?gem:gold);
                if(q==3&&tier>=2)blade(x+(tipX-x)*.23,y+(tipY-y)*.23,z+.12*i-w*.55,
                         w*.48,l*.48,rot,metal);
            }
        }
    }
}
