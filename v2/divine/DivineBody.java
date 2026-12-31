package vn.isekai;

import static java.lang.Math.*;
import vn.isekai.DivinePlan.Bone;

/** Independent skeleton in 1/16 block units. The vanilla hitbox remains authoritative. */
final class DivineBody {
    final DivinePlan art;
    final int style;
    final double swing,step,breath,accent,clock,signature;
    DivineBody(DivinePlan art,int move,int event,double age,double span,double tick,int motion,double walk){
        this.art=art;
        style=switch(art.code){case 100->0;case 200->1;case 300->2;case 400->3;case 500->4;
            default->5+(art.code/10)%5;};
        double gain=motion==0?0:motion==1?.32:1;
        signature=(art.code/10%101)/101.;
        clock=tick*(.068+.042*signature);
        double u=min(1,max(0,age/max(1,span)));
        double peak=.32+.32*signature;
        double ease=u<peak?u/peak:(1-u)/(1-peak);
        double pulse=event==6?0:ease*ease*(3-2*ease)*gain;
        accent=pulse;
        swing=pulse*(.84+.12*(move%4))*(event==2?1.2:1);
        step=sin(tick*.51)*min(1,walk*5)*gain;
        breath=sin(clock+style)*gain;
    }
    record Pose(double x,double y,double z,double pitch,double yaw,double roll){}
    Pose pose(Bone bone){
        int s=bone==Bone.LEFT||bone==Bone.LEFT_LEG?1:-1;
        double lift=.17*breath;
        return switch(bone){
            case ROOT->new Pose(0,lift,0,0,0,0);
            case HEAD->new Pose(0,lift,0,.045*breath-.12*accent,.14*breath,0);
            case CHEST->new Pose(0,lift,0,.013*breath,0,0);
            case LEFT_LEG,RIGHT_LEG->new Pose(s*2,12,0,s*.51*step,0,0);
            case LEFT,RIGHT->{
                double p=-.13-s*.4*step,r=-s*(.13+.028*breath),yaw=0;
                switch(style){
                    case 0->{r-=s*swing*1.42;p-=.55*swing;} // lunar fan
                    case 1->{p-=2.34*swing;r-=s*.54*swing;} // creation
                    case 2->{p-=s<0?2.15*swing:.47*swing;yaw=s*.61*accent;} // claw
                    case 3->{r-=s*(s<0?1.8:.92)*swing;p-=.37*accent;} // clock hands
                    case 4->{p-=1.09*swing;r-=s*(.44+1.21*swing);yaw=s*.35*accent;}
                    case 5->{p-=1.86*swing;yaw=s*.73*accent;}
                    case 6->{p-=s<0?2.3*swing:.86*swing;r-=s*.46*swing;}
                    case 7->{r-=s*1.63*swing;yaw=-.47*accent;}
                    case 8->{p-=.87*swing;r-=s*1.97*swing;}
                    default->{p-=1.55*swing;r+=s*.26*swing;}
                }
                yaw+=s*(signature-.5)*accent*.44;
                yield new Pose(s*5,2+lift,0,p,yaw,r);
            }
        };
    }
    void draw(){
        if(style<5){new DivineSovereign(this).draw();return;}
        int dark=art.metal,gold=art.gold,core=art.gem;
        var out=art.out;
        out.joint(Bone.HEAD);
        art.plate(0,-4,0,3.56,4.04,7.94,7.65,0,0,dark,2);
        art.plate(0,-3,-3.88,2.8,3.4,4.2,.48,0,0,0x111128,0);
        art.blade(0,-2,-4.36,.86,3.43,PI,gold);
        for(int s:DivinePlan.SIDES){
            art.plate(s*1.63,-3.74,-4.24,.94,1.17,.59+.18*accent,.28,-s*(.11+.22*signature),0,core,3);
            art.blade(s*2.2,-2,-4.14,.71,3.6,PI+s*.28,dark);
            if(art.q>0){
                double a=.27+.14*(style%4);
                art.blade(s*3.6,-6,1,1.22,5+style%3,s*a,gold);
                if(style==2||style==7)art.blade(s*2.1,-1.36,-4.43,.49,2.7,PI+s*.21,core);
            }
        }
        out.joint(Bone.CHEST);
        art.plate(0,5.6,0,3.25,4.48,11.2,4.6,0,0,dark,2);
        art.plate(0,10.85,0,3.94,3.8,1.85,5,0,0,gold,1);
        art.crystal(0,10.91,-2.63,.8,1.52,0);
        for(int s:DivinePlan.SIDES){
            out.joint(s<0?Bone.RIGHT:Bone.LEFT);
            art.plate(s,3.16,0,1.64,1.94,10.28,3.65,0,0,dark,0);
            art.plate(s,9.07,0,1.66,1.72,2.48,3.56,0,0,gold,2);
            if(art.q>=2&&(s<0||style==2))weapon(s);
            out.joint(s<0?Bone.RIGHT_LEG:Bone.LEFT_LEG);
            art.plate(0,5.16,0,1.77,1.98,10.32,3.74,0,0,dark,0);
            art.plate(0,10.77,-.49,2.01,1.82,2.46,5,0,0,dark,1);
            art.plate(0,11.66,-.54,2.04,2.01,.53,5.1,0,0,gold,1);
        }
        art.draw();
    }
    void weapon(int s){
        double x=s*1.8;
        // Grip and energy lance project forward in local negative Z.
        art.plate(x,9,-1,.39,.39,6,.72,0,PI/2,art.gold,1);
        art.plate(x,9,-3,.52,.52,5,.91,0,0,art.gold,1);
        switch(style){
            case 0,3,5,8->{
                for(int j=-4;j<=4;j++){
                    double a=j*.52;
                    art.plate(x,9+2.9*sin(a),-5-2.9*cos(a),.6,.61,1.63,.64,0,a,art.gem,3);
                }
                art.crystal(x,9,-5,1,3,0);
            }
            case 2,7->{
                for(int i=-1;i<=1;i++)art.plate(x,9+i,-6,.53,.025,6,.61,0,PI/2+i*.14,art.gem,3);
            }
            default->{
                art.plate(x,9,-8,1.15,.04,10,1,0,PI/2,art.gold,1);
                art.plate(x,9,-8,.49,.04,10.5,1.15,0,PI/2,art.gem,3);
            }
        }
    }
}
