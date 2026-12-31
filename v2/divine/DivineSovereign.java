package vn.isekai;

import static java.lang.Math.*;

/** Independent silhouettes, in local model pixels. Never changes entity state. */
final class DivineSovereign {
    final DivineBody b;
    final DivinePlan p;
    final int q,f;
    final double t,a;
    static final int[] BOTH={-1,1};
    static final int GOLD=0xffc668,IVORY=0xfff0cf,INK=0x191831,ICE=0x74efff,
        RED=0xff364d,JADE=0x37fcca,VIOLET=0xbc82ff,STEEL=0x536989;
    DivineSovereign(DivineBody body){
        b=body;p=b.art;q=p.q;f=p.stage;t=p.time;a=b.swing;
    }
    void draw(){
        p.out.joint(DivinePlan.Bone.ROOT);
        switch(b.style){
            case 0->stag();
            case 1->oracle();
            case 2->wyrm();
            case 3->clock();
            case 4->seraph();
        }
    }
    void box(double x,double y,double z,double w,double h,double d,int c){
        p.plate(x,y,z,w/2,w/2,h,d,0,0,c,2);
    }
    void link(double x,double y,double u,double v,double z,double w,double end,int c){
        double l=hypot(u-x,v-y);
        if(l<.001)return;
        p.plate((x+u)/2,(y+v)/2,z,w,end,l,max(.22,1.25*w),
            atan2(u-x,y-v),0,c,c==ICE||c==RED||c==JADE||c==VIOLET?3:1);
    }
    void tip(double x,double y,double u,double v,double z,double w,int c){link(x,y,u,v,z,w,.04,c);}
    void gem(double x,double y,double z,double w,double h,int c){
        tip(x,y,x,y-h,z,w,c);tip(x,y,x,y+h,z,w,c);
    }
    void arc(double x,double y,double z,double radius,double start,double span,double w,int c,boolean taper){
        int n=max(5,(int)((2+q*1.45)*abs(span)));
        for(int i=0;i<n;i++){
            double r=start+span*i/n,s=start+span*(i+1)/n;
            link(x+radius*cos(r),y+radius*sin(r),x+radius*cos(s),y+radius*sin(s),z,
                w*(taper?.045+sin(PI*i/n):1),w*(taper?.045+sin(PI*(i+1)/n):1),c);
        }
    }
    void stag(){
        // Lunar kirin. Four planted hooves, forked antlers and a drawn crescent bow.
        int blue=0x295495,fur=0xb1dafa;
        double y=-4-a*2;
        box(0,7,1,10,9,17,blue);
        for(int s:BOTH){
            for(int h:BOTH){
                double x=s*(h==1?6:3.6),z=h*6,step=b.step*s*h;
                link(x,8,x+s*1.3,15+step,z,1.95,1.1,fur);
                link(x+s*1.3,14+step,x,22,z,1.12,.78,blue);
                box(x,22.7,z,2.6,2.5,3.2,GOLD);
                if(q>0)box(x,18,z,2.3,1,2.3,ICE);
            }
            for(int i=0;i<3+q;i++)
                tip(s*3,1+i*1.2,s*(11-i*.76),4+i*1.6,-4,1.41,i%2==0?IVORY:blue);
            double x=s*(11+f*2);
            link(s*2,y,x,y-6,-8,.99,.7,GOLD);
            link(x,y-6,x+s*4,y-14,-8,.76,.12,IVORY);
            for(int j=0;j<2+q;j++){
                double u=(j+1.)/(3+q);
                tip(x*u,y-6*u,x*u+s*(1+j*.72),y-8-8*u,-8,.75,j%2==1?ICE:GOLD);
            }
            tip(s*3,y,s*9,y-3,-9,1.7,fur);
            gem(x,y-6,-9,1.12,2,ICE);
        }
        link(0,8,0,y,-6,4.3,3.4,IVORY);
        box(0,y,-9,7,6,6,fur);box(0,y+2.5,-13,4,3,4,blue);
        for(int s:BOTH)tip(s*3,y-.7,s*.5,y+.5,-12.4,.65,INK);
        for(int s:BOTH){
            tip(s*.32,7,s*4,2,-10,1.2,blue);
            tip(s*.3,9,s*4,5,-10,.68,GOLD);
            tip(s*1.5,y+1.9,s*.55,y+2.55,-15.2,.29,INK);
            if(q>0)gem(s*4.5,y+2,-11,.51,1.85,GOLD);
        }
        gem(0,4,-11,1.2,2.4,ICE);
        gem(0,y-2,-13,1,2.8,ICE);
        if(f>0)arc(0,y-5,4,9,-.32,3.82,1.36,IVORY,true);
        double bx=14+1.6*sin(t);
        arc(bx,6,-3,10,-1.41,2.82,1.25,GOLD,true);
        for(int s:BOTH)link(bx+1.6,6+s*9.8,bx-3-a*3,6,-3,.15,.15,ICE);
        link(bx-3-a*3,6,bx+10,6,-4,.26,.26,IVORY);
        tip(bx+9,6,bx+15,6,-4,1.46,ICE);
    }
    void oracle(){
        // Floating flower oracle, layered bell skirt and living scepter.
        int rose=0xe671ab,hair=0x91ffdd,velvet=0x135467;
        double y=-5+b.breath*.4;
        for(int s:BOTH){
            for(int j=0;j<2+q;j++){
                double x=s*(5+j*1.07);
                link(s*3,y,x,6,3+j,2,1.7,hair);
                tip(x,6,x+3*sin(t+j)+s*4,16+j,3+j,1.8,j%2==0?hair:velvet);
            }
            for(int i=0;i<=q+1;i++){
                double x=s*(9+i*3),v=6-i*3-a*3;
                link(0,14,x,v,6+i,1.5,3.3,rose);
                tip(x,v,x+s*2,v-6-f,6+i,3.3,i%2==0?0xffb4c1:IVORY);
            }
            double hand=6+s*3-4*a;
            link(s*3,1,s*7,6,0,1.4,1.27,IVORY);
            link(s*7,6,s*12,hand,0,2,3.12,velvet);
            gem(s*12,hand,-1,1,1.5,GOLD);
        }
        p.plate(0,5,0,2.15,3.82,10,5,0,0,velvet,2);
        p.plate(0,14,0,8.5,2.22,13,7,0,0,IVORY,2);
        for(int j=-2;j<=2;j++){
            link(j*.85,8,j*3.6,17,-4,1,1.94,j%2==0?rose:velvet);
            tip(j*3.6,17,j*4.4,22-abs(j),-4,1.94,j%2==0?rose:velvet);
        }
        box(0,y,0,7,8,6,0xffccb4);box(0,y-4,0,8,2,7,hair);
        for(int s:BOTH){
            tip(s*2,y-4,s*3.5,y+.7,-3.5,1.75,hair);
            link(s*.62,y+.23,s*2.32,y,-3.42,.34,.42,velvet);
            tip(s*2,y-3,s*7,y-8,-1,1.5,GOLD);
            gem(s*4,y+2,-1, .52,1.85,JADE);
        }
        for(int s:BOTH){
            tip(s*2.1,y+.18,s*1.7,y+.67,-3.8,.27,JADE);
            tip(s*2,8,s*3,2,-3,.42,GOLD);
            tip(s*1.2,8,s*4,9,-4.2,.48,GOLD);
            if(q>0)for(int i=1;i<=3;i++)gem(s*(5+i*2.18),17-i*2,0,.44,1.2,JADE);
        }
        box(0,y+2.25,-3.25,1.1,.22,.22,rose);
        gem(0,y-3,-4,.86,1.44,rose);gem(0,3,-3,1.32,2.64,JADE);
        double x=12,top=-8-2*a;
        link(x,21,x,top,-2,.44,.52,GOLD);
        for(int i=0;i<5+f;i++){
            double r=t*.3+i*2*PI/(5+f);
            tip(x,top,x+5*cos(r),top+5*sin(r),-3,1.65,rose);
        }
        gem(x,top,-4,1.5,2,JADE);
        if(q>0)arc(0,-5,8,10,-PI,PI,.29,GOLD,false);
    }
    void wyrm(){
        // Coiled abyss serpent with armored throat and paired hooked chain blades.
        int hide=0x452452,scale=0x932e49;
        double y=-5-a*3;
        int n=11+q*4;
        double prevX=0,prevY=0;
        for(int i=n;i>=0;i--){
            double u=(double)i/n,x=(10+6*u)*sin(7.6*u+.22*sin(t)),v=3+19*u;
            double r=4.5*(1-.83*u);
            if(i<n)link(x,v,prevX,prevY,5+u*7,r*.89,r*.79,hide);
            else tip(x,v,x+6,v-3,12,1.4,RED);
            prevX=x;prevY=v;
            box(x,v,5+u*7,r*2,r*1.72,r*2,hide);
            if(i%2==0)tip(x,v,x+2.4,v-r-3,6+u*7,r*.5,RED);
            box(x,v,4+u*7-r,r*1.45,.99,r*.48,scale);
        }
        for(int s:BOTH){
            double x=s*(13+f),v=y-8+2*sin(t);
            link(s*2,5,x,v,7,2.4,1.32,scale);
            for(int i=0;i<4+q;i++){
                double u=i/(3.+q);
                tip(x,v,s*(27-16*u),3+10*u,8+i,2.55,i%2==0?scale:hide);
            }
            tip(x,v,s*25,v+3,6,1.56,RED);
            link(s*3,y-1,s*9,y-5,-3,2.1,1.2,scale);
            tip(s*9,y-5,s*12,y-12,-3,1.32,IVORY);
            for(int j=0;j<5;j++)gem(s*(5+3*j),7+sin(j*.8)*4,-4,1.82,1.25,j%2==0?GOLD:STEEL);
            arc(s*19,9-a*3,-6,6,s>0?-2.1:.03,2.1,2.1,IVORY,true);
            tip(s*16,8,s*24,16,-6,2,RED);
        }
        box(0,y+4,-3,10,11,8,hide);
        box(0,y,-6,11,6,8,scale);
        box(0,y+2,-11,7,3.6,6,hide);
        box(0,y+6,-10,7,1.54,6,scale);
        for(int s:BOTH){
            tip(s*5,y-1,s*1,y+.6,-10.5,.93,RED);
            for(int j=0;j<3;j++)tip(s*(3-j*.92),y+3,s*(3-j*.92),y+6-j*.62,-14,.54,IVORY);
            for(int j=0;j<=q;j++)tip(s*4,y+j,s*(9+j),y+j*2,-6,1.03,scale);
        }
        for(int s:BOTH){
            link(s*3.51,y-.62,s*2.36,y+.17,-11,.36,.31,GOLD);
            tip(s*4,y-1.3,s*.95,y-.23,-10.7,.46,INK);
            tip(s*2.4,y+1,s*1.15,y+2,-14.2,.35,INK);
        }
        gem(0,y-2,-10,1,2.5,RED);
    }
    void clock(){
        int bronze=0xb86736;
        // Asymmetric clockwork executioner, dial face, pendulum torso, pole scythe.
        for(int s:BOTH){
            double x=s*4;
            link(x,10,x+s*2,16+b.step*s,0,2.65,1.54,STEEL);
            link(x+s*2,16+b.step*s,x+s*2,22,0,1.6,2.38,bronze);
            box(x+s*2,22,-1,5,3,6,INK);
            box(s*4,6,0,1.34,10,4,GOLD);
            link(0,6,s*3,6+s*4,-1,.13,2.56,ICE);
        }
        box(0,11,0,11,2.3,6,bronze);box(0,1,0,17,5,7,STEEL);
        box(-9,1,0,8,9,8,bronze);
        arc(-9,1,-5,3,0,2*PI,.48,GOLD,false);
        gem(-9,1,-5.6,1.3,2,ICE);
        for(int i=0;i<=q;i++)box(-12,5+i*1.3,-2,5,.51,2,bronze);
        for(int s:BOTH)box(s*4,1,-4,2,.44,1,GOLD);
        link(-9,3,-12,10,0,3,4.25,INK);
        for(int i=0;i<4;i++)box(-15+i*2,12,-2,1.71,4,4,GOLD);
        link(7,1,10,6,0,2.4,1.52,bronze);
        link(10,6,16,4-a*3,0,1.65,1.8,STEEL);
        for(int ring=0;ring<=1;ring++){
            double x=ring==0?0:-11,y=ring==0?-6:-5,z=ring==0?-5:6,r=ring==0?5:9;
            if(ring==0)box(x,y,-1,8,8,6,INK);
            arc(x,y,z,r,0,2*PI,1,GOLD,false);
            for(int j=0;j<12;j++){
                double u=j*PI/6+(ring==0?0:t*.19);
                double d=ring==0?r-1:r+1.3;
                p.plate(x+d*cos(u),y+d*sin(u),z,ring==0?.22:1.21,ring==0?.22:1.21,ring==0?1:3,1,u+PI/2,0,ring==0?IVORY:bronze,1);
            }
        }
        for(int j=0;j<2;j++){
            double u=t*(j==0?.18:1)+j*1.38+f*.23;
            tip(0,-6,4*cos(u),-6+4*sin(u),-6,.56,ICE);
        }
        gem(0,-6,-7,.73,1,GOLD);
        double x=18-a*3;
        link(14,23,x,-16,-2,.67,.67,bronze);
        arc(x-9,-6,-3,12,-2.89,2.16,1.87,IVORY,true);
        arc(x-9,-6,-4,10.5,-2.89,2.16,.61,ICE,true);
        gem(x,-15,-5,1.45,2.33,GOLD);
    }
    void seraph(){
        // Six-armed cosmic swordsman with a void mask and orbiting constellation.
        int violet=0x6732be;
        double y=-5;
        for(int i=0;i<2;i++){
            double r=12+6*i+f*.32;
            arc(0,1,9+i,r,t*.2+i*PI,PI*1.59,.32,i==0?GOLD:VIOLET,false);
            for(int j=0;j<4+q;j++){
                double u=t*(i==0?.22:-.22)+j*PI*2/(4+q);
                gem(r*cos(u),1+r*sin(u),8,.95,1.7,IVORY);
            }
        }
        for(int s:BOTH){
            for(int j=-1;j<=1;j++){
                double x=s*(14-abs(j)*3),v=3+j*9-a*2;
                link(s*3,2+j*2,s*8,3+j*5,2,1.59,1.15,IVORY);
                link(s*8,3+j*5,x,v,1,1.43,.94,violet);
                gem(x,v,-1,1.41,1.68,GOLD);
                double u=s*(j<0?.31:j==0?1.04:2.22)+s*a*.2;
                double dx=sin(u),dy=-cos(u),len=10+f*.58;
                link(x-2*dx,v-2*dy,x+2*dx,v+2*dy,-2,.44,.45,GOLD);
                link(x+2*dx-2*dy,v+2*dy+2*dx,x+2*dx+2*dy,v+2*dy-2*dx,-2,.31,.31,GOLD);
                tip(x+2*dx,v+2*dy,x+len*dx,v+len*dy,-2,1.22,IVORY);
                tip(x+2*dx,v+2*dy,x+len*dx,v+len*dy,-3,.56,j==0?ICE:VIOLET);
            }
            link(s*2,10,s*4,15,0,1.68,1.24,INK);
            tip(s*4,15,s*2,23,0,1.45,IVORY);
            for(int j=0;j<=q;j++)
                tip(s*3,9,s*(9+j*2),22-j*.56+sin(t+j),4+j,2.74,j%2==0?violet:INK);
            tip(s*2,y,s*6,y-8,-2,1.43,IVORY);
        }
        p.plate(0,5,0,2.52,5.06,11,6,0,0,INK,2);
        for(int s:BOTH)tip(s*5,0,0,6,-4,1.24,IVORY);
        gem(0,5,-5,1.81,3.24,VIOLET);
        p.plate(0,y,-1,2.42,3.58,7.6,5,0,0,INK,0);
        for(int s:BOTH)tip(s*3,y-2,0,y+4,-4,1.11,GOLD);
        for(int s:BOTH){
            for(int j=0;j<2+q;j++)tip(s*3,7+j*.9,s*(8+j),4+j,1,.62,j%2==0?GOLD:violet);
            tip(s*2.45,y-1,s*.4,y+.31,-4.4,.34,IVORY);
            gem(s*3.5,y+2,-4,.45,1.66,VIOLET);
        }
        gem(0,y-1,-5,1.12,2.7,ICE);
        gem(0,y-7,-2,1.73,3.22,IVORY);
    }
}
