package vn.isekai;

import java.util.*;
import static java.lang.Math.*;
import vn.isekai.PactGearFxPlan.*;
import vn.isekai.PactCinematicGearFx.*;

/** Immutable metadata follows the existing ribbon lifetime. No world, hit or entity state. */
final class StaffArt extends AbstractList<Part> implements RandomAccess {
    final List<Part> original;
    final int family, ink, light;
    final double x,y,z,r,ex,ez,scale;
    StaffArt(Cast cast, Scene base){
        original=base.parts();
        family=cast.family();
        var profile=PactStaffSpell.profile(family);
        ink=profile.color(); light=profile.core();
        r=PactStaffSpell.ultimate(family).radius();
        x=cast.dx(); y=cast.dy()+.08; z=cast.dz();
        double len=hypot(x,z);
        ex=len>.01?x/len:cos(cast.yaw());
        ez=len>.01?z/len:sin(cast.yaw());
        scale=min(1.16,r/2.6);
    }
    public Part get(int i){return original.get(i);}
    public int size(){return original.size();}
    static final double TAU=2*PI;
    static double ease(double t){t=min(1,max(0,t));return t*t*(3-2*t);}
    record P(double x,double y,double z){}
    static P p(double x,double y,double z){return new P(x,y,z);}
    static P polar(double a,double d,double h){return p(d*cos(a),h,d*sin(a));}
    static P offset(P a,double x,double y,double z){return p(a.x+x,a.y+y,a.z+z);}
    static P between(P a,P b,double u){return p(a.x+(b.x-a.x)*u,a.y+(b.y-a.y)*u,a.z+(b.z-a.z)*u);}
    static final int WHITE=0xfff8da;
    List<Quad> frame(double age,int mode,int motion,int limit){
        if(limit<1||mode<0||mode>=2||!Double.isFinite(age)||age<0||age>=28)return List.of();
        return new Draw(age,motion,min(limit,mode==0?288:104)).render();
    }

    final class Draw {
        final int cap;
        final ArrayList<Quad> out;
        final double t,move,alpha,open,turn;
        final boolean rich;
        Draw(double age,int motion,int budget){
            cap=budget;rich=cap>=248;
            out=new ArrayList<>(cap);
            move=motion==0?0:motion==1?.44:1;
            t=motion==0?.46:age/28;
            alpha=(.18+.82*ease(age/3))*(1-ease((age-19)/9));
            open=motion==0?1:ease((t-.045)/.35);
            turn=move*t*TAU;
        }
        int left(){return cap-out.size();}
        Vertex vertex(P a,int color,double opacity){
            return new Vertex(x-ez*a.x-ex*a.z,y+a.y,z+ex*a.x-ez*a.z,color,(float)max(0,min(1,alpha*opacity)));
        }
        void face(Vertex a,Vertex b,Vertex c,Vertex d){
            if(left()>0)out.add(new Quad(a,b,c,d));
        }
        // One luminous edge with a transparent skirt.
        void band(P a,P b,P c,P d,int core,int edge,double opacity){
            face(vertex(a,core,opacity),vertex(b,core,opacity),vertex(c,edge,.12*opacity),vertex(d,edge,.12*opacity));
        }
        void line(P a,P b,double w,int color,int edge,double opacity){
            double u=b.x-a.x,v=b.y-a.y,l=hypot(u,v);
            double wx=l>.0001?-w*v/l:w,wy=l>.0001?w*u/l:0;
            band(a,b,offset(b,wx,wy,w*.18),offset(a,wx,wy,w*.18),color,edge,opacity);
        }
        void ring(int n,double radius,double h,double width,double spin,int core,int edge,double opacity){
            if(n<3||left()<n)return;
            Vertex a=null,b=null;
            for(int i=0;i<=n;i++){
                double angle=spin+TAU*i/n;
                Vertex c=vertex(polar(angle,radius,h),core,opacity);
                Vertex d=vertex(polar(angle,radius-width,h),edge,.13*opacity);
                if(i>0)face(a,c,d,b);
                a=c;b=d;
            }
        }
        // A faceted petal with a shared ridge and two contrasting halves.
        void leaf(P a,P b,double wx,double wy,double wz,int color,int tip,double opacity){
            if(left()<2)return;
            P mid=between(a,b,.47);
            Vertex root=vertex(a,color,opacity*.46),end=vertex(b,tip,opacity);
            Vertex spine=vertex(offset(mid,0,.045,.05),tip,opacity);
            face(root,vertex(offset(mid,wx,wy,wz),color,opacity*.68),end,spine);
            face(root,spine,end,vertex(offset(mid,-wx,-wy,-wz),color,opacity*.24));
        }
        void star(P a,double w,int color){
            if(left()<2)return;
            for(int i=0;i<2;i++){
                double u=w*(i==0?.18:1),v=w*(i==1?.14:1.42);
                face(vertex(offset(a,-u,0,0),color,.56),vertex(offset(a,0,v,0),WHITE,1),
                     vertex(offset(a,u,0,0),color,.56),vertex(offset(a,0,-v,0),WHITE,.98));
            }
        }
        void phoenix(){
            double h=scale*(.36+1.6*open+.38*t+.12*sin(turn));
            double spread=r*(.18+.72*open),flap=move*.45*sin(turn*1.45);
            P breast=p(0,h,.05),neck=p(.04,h+.74,.19);
            leaf(offset(breast,0,-.62,-.08),neck,.27,0,0,0xff4b11,WHITE,1);
            leaf(offset(breast,0,.22,0),offset(neck,.20,.22,.04),.14,-.03,0,0xff9514,WHITE,1);
            leaf(neck,offset(neck,.52,.055,.06),0,.085,0,0xff5c0a,0xffdf69,1);
            for(int k=0;k<3;k++)leaf(neck,offset(neck,-.28-.18*k,.63-.16*k,0),.045,.045,0,ink,0xffcc38,1);
            for(int sign:new int[]{-1,1}){
                P shoulder=offset(breast,sign*.19,.23,0);
                P elbow=p(sign*spread*.47,h+.69+flap,-.28);
                leaf(shoulder,elbow,0,.42,.16,0xe53312,0xffda52,.98);
                int n=rich?13:7;
                for(int i=0;i<n;i++){
                    double u=i/(n-1.);
                    P root=between(elbow,shoulder,u);
                    double reach=1-.54*pow(u,1.6);
                    P tip=p(sign*spread*reach,h+(1.62-2.87*u+.19*cos(PI*2*u)+flap)*open,-.6+.71*u);
                    leaf(root,tip,.075*sign,.26,.06,i%2==0?0xff4514:0xff9006,0xffdf68,.97);
                    if(rich)leaf(root,between(root,tip,.64),0,.185,.06,0xff7205,WHITE,.83);
                }
            }
            for(int j=-2;j<=2;j++){
                P a=breast;
                for(int i=1;i<=(rich?6:3);i++){
                    double u=i/(rich?6.:3.);
                    P b=p(j*.70*u+.24*sin(5*u+turn)*u,h-2*u+.29*abs(j)*u,.09+.95*u);
                    line(a,b,.19*(1.08-u),0xffe183,0xff390c,.94);a=b;
                }
            }
            if(rich)for(int i=0;i<12;i++){
                double a=TAU*i/12+turn*.12;
                leaf(polar(a,1.8,.03),polar(a,3.63,.05),-.2*sin(a),0,.2*cos(a),ink,0xffcb42,.8);
            }
        }
        void moon(){
            double h=1.48+.46*open+.1*sin(turn),R=.72+.35*open;
            int n=rich?42:20;
            Vertex center=vertex(p(0,h,-.12),0x520822,.72);
            for(int i=0;i<n;i++){
                double a=TAU*i/n,b=TAU*(i+1)/n;
                P u=p(R*cos(a),h+R*sin(a),0),v=p(R*cos(b),h+R*sin(b),0);
                face(center,vertex(u,0xb90034,.84),vertex(v,0xde1337,.89),center);
                double shift=.30+.12*sin(turn);
                band(u,v,p(shift+R*.83*cos(b),h+.14+R*.83*sin(b),.06),
                    p(shift+R*.83*cos(a),h+.14+R*.83*sin(a),.06),0xffb6af,0xff0029,1);
                if(rich)band(u,v,p(R*1.23*cos(b),h+R*1.23*sin(b),0),p(R*1.23*cos(a),h+R*1.23*sin(a),0),0xff193d,0x8c0031,.68);
            }
            int streams=rich?5:3,steps=rich?14:7;
            for(int j=0;j<streams;j++){
                P a=polar(turn+j*TAU/streams,1.91,.04);
                for(int i=1;i<=steps;i++){
                    double u=i/(double)steps;
                    P b=polar(turn+j*TAU/streams+3*u,1.88*(1-u)+.09,.05+h*u*u);
                    line(a,b,.055+.12*sin(PI*u),0xff7283,0xc40046,.91);a=b;
                }
            }
            star(p(-.78,h+.55,.16),.18,light);
        }
        void lotus(){
            for(int row=0;row<3;row++){
                int n=rich?12:7;
                double bloom=ease((t-row*.045)/.35);
                for(int i=0;i<n;i++){
                    double a=TAU*(i+row*.5)/n+turn*.055;
                    double radius=(3.76-row*1.15)*(.14+.86*bloom);
                    P base=polar(a,.09,.03),tip=polar(a,radius,(.91+.82*row)*bloom+.16);
                    double w=radius*.28;
                    leaf(base,tip,-w*sin(a),-.27,w*cos(a),row==0?0x2057cd:0x15bffb,0xeaffff,.94);
                    if(rich){
                        P m=polar(a,radius*.55,.22+row*.23);
                        line(base,m,.07,0x65e7ff,ink,.76);
                        line(m,tip,.068,0xf6ffff,0x38bcfe,.96);
                    }
                }
            }
            for(int i=0;i<(rich?12:6);i++){
                double a=i*PI*.87;
                P base=polar(a,2.88,.01);
                leaf(base,offset(base,.23*cos(a),(.6+.72*pow(sin(a),2))*open,.23*sin(a)),.16,.06,.17,0x0076dc,light,.96);
            }
        }
        void storm(){
            int n=rich?14:9;
            for(int j=0;j<(rich?5:3);j++){
                double a=j*2.4;
                P start=p(0,5.4,.01);
                for(int i=1;i<=n;i++){
                    double u=i/(double)n;
                    double fork=j==0?0:pow(u,1.8)*r*.84;
                    double jig=sin(u*PI)*(.32+.15*sin(turn*3));
                    P end=p(fork*cos(a)+jig*sin(i*9.3+turn*2+j),5.4*(1-u)+.08,fork*sin(a)+jig*cos(i*7.4+j));
                    line(start,end,j==0?.22:.077,0xf0ffff,0x4d3dff,.98);
                    if(rich)line(start,end,j==0?-.37:-.14,0x8dcdff,0x4424ff,.74);
                    start=end;
                }
                star(start,.24,light);
            }
            for(int i=0;i<6;i++){
                double a=TAU*i/6+turn*.08;
                line(polar(a,2.95,.04),polar(a+TAU/3,2.95,.04),.055,light,ink,.8);
            }
        }
        void portal(){
            double h=1.56,rad=.18+1.26*open;
            int n=rich?36:18;
            for(int j=0;j<3;j++){
                double spin=turn*(j%2==0?1:-1),a0=j*2.1;
                P prev=null;
                for(int i=0;i<=n;i++){
                    double a=spin+a0+TAU*i/n;
                    double d=rad*(j==2?.09+.63*i/n:1-j*.17);
                    P u=p(d*cos(a),h+d*sin(a),j==1?.47*cos(a+turn):.05);
                    if(i>0){
                        line(prev,u,j==2?.22:.13,j==0?0xf1dbff:0x80caff,ink,.98);
                        if(rich&&j==0)band(prev,u,p(0,h,-.2),p(0,h,-.2),0x371481,0x030021,.7);
                    }
                    prev=u;
                }
            }
            for(int j=0;j<(rich?12:5);j++){
                double a=TAU*j/(rich?12:5)+turn*.4;
                P q=p(rad*1.15*cos(a),h+rad*sin(a),.45*sin(3*a));
                leaf(offset(q,-.1,-.14,0),offset(q,.11,.18,.1),.09,-.09,0,0x5133db,light,.95);
            }
            star(p(0,h,.27),.27,light);
        }
        List<Quad> render(){
            if(cap<12){
                if(cap>=3)ring(cap,r,.02,.10,0,light,ink,.96);
                else if(cap==2)star(p(0,.22,0),.15,light);
                else line(p(-.13,.1,0),p(.13,.1,0),.22,light,ink,1);
                return out;
            }
            int n=rich?48:cap>=96?28:cap>=36?20:12;
            ring(n,r,.02,.09,0,light,ink,.92);
            if(cap<96){
                int count=min(16,left());
                if(count<4)return out;
                if(family==9||family==19){
                    P prev=p(1,1.35,0);
                    for(int i=1;i<=count;i++){
                        double a=TAU*i/count, d=family==9?1:1-.86*i/count;
                        P next=p(d*cos(a),1.35+d*sin(a),0);
                        line(prev,next,.25,light,ink,.98);
                        prev=next;
                    }
                }else if(family==41){
                    P prev=p(0,4,0);
                    for(int i=1;i<=count;i++){
                        P next=p(.25*sin(i*2.4+turn),4.-4.*i/count,0);
                        line(prev,next,.18,light,ink,1);
                        prev=next;
                    }
                }else if(family==40){
                    int pairs=count/4;
                    for(int i=0;i<pairs;i++)for(int sign:new int[]{-1,1})
                        leaf(p(0,1.2,0),p(sign*(3.8-.45*i),3-i*.76,0),0,.44,.1,ink,light,1);
                }else for(int i=0;i<count/2;i++){
                    double a=TAU*i/(count/2);
                    leaf(polar(a,.1,.04),polar(a,r*.84,.26+open*1.3),-.52*sin(a),0,.52*cos(a),ink,light,.95);
                }
                return out;
            }
            switch(family){
              case 8 -> lotus();
              case 9 -> moon();
              case 19 -> portal();
              case 40 -> phoenix();
              case 41 -> storm();
            }
            if(left()>=24)ring(24,r*.78,.035,.042,-turn*.1,light,ink,.72);
            int marks=min(16,left()/2);
            for(int i=0;i<marks;i++){
                double a=TAU*i/marks+.07*turn;
                leaf(polar(a,.81*r,.035),polar(a,.98*r,.037),-.096*sin(a),0,.096*cos(a),ink,light,.91);
            }
            int sparks=min(12,left()/2);
            for(int i=0;i<sparks;i++){
                double a=i*2.4+turn*.22;
                double u=(t*move+i*.618)%1;
                star(polar(a,r*.83,u*2.26+.09),.107*sin(PI*u),light);
            }
            return out;
        }
    }
}
