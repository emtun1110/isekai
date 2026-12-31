package vn.isekai;

import java.util.*;

public class PlanTest implements DivinePlan.Sink {
    long hash,frames,total;
    int n,max;
    public void joint(DivinePlan.Bone b){hash=hash*31+b.ordinal();}
    public void piece(double x,double y,double z,double a,double b,double h,double d,double r,double p,int rgb,int tile,boolean lit){
        if(!Double.isFinite(x+y+z+a+b+h+d+r+p)||Math.max(Math.abs(x),Math.abs(y))>110||
           a<=0||b<=0||h<=0||d<=0||tile<0||tile>3||lit!=(tile==3)||rgb>>>24!=0)
            throw new AssertionError("invalid prism");
        hash=hash*31+Double.doubleToLongBits(x+y+z+r+p+h)+rgb;
        n++;
    }
    long frame(int f,int phase,int q,int motion,double tick,boolean human){
        hash=0;n=0;
        new DivinePlan(this,f,phase,f%14,phase%7,tick%28,28,tick,motion,q,human,1+(f%10)*.1).draw();
        if(n>720||q<0&&n!=0||q>=0&&n==0)throw new AssertionError(f+" "+phase+" "+n);
        frames++;total+=n;max=Math.max(max,n);return hash;
    }
    public static void main(String[] a){
        PlanTest t=new PlanTest();
        if(!PlanTest.class.desiredAssertionStatus())throw new AssertionError("-ea");
        int[] ranks=new int[5];
        for(int f=5;f<=2500;f+=5){
            ranks[DivinePlan.rank(f)]++;
            int forms=f%500==0?DivinePlan.FORMS[f/500]:1;
            Set<Long> seen=new HashSet<>();
            for(int i=0;i<forms;i++){
                int ph=i*5+1;
                assert seen.add(t.frame(f,ph,3,2,13,true)):f;
                assert t.frame(f,ph,3,0,1,true)==t.frame(f,ph,3,0,19,true);
                for(boolean human:new boolean[]{false,true}){
                    int prev=0;
                    for(int q=-1;q<=3;q++){
                        t.frame(f,ph,q,2,5,human);
                        assert t.n>=prev:f;prev=t.n;
                    }
                }
            }
        }
        Set<Long> royal=new HashSet<>();
        for(int floor=500;floor<=2500;floor+=500)for(int i=0;i<DivinePlan.FORMS[floor/500];i++){
            for(int q=0;q<=3;q++)for(int motion=0;motion<=2;motion++){
                long first=0;
                for(int tick:new int[]{2,11}){
                    t.n=0;t.hash=0;
                    var art=new DivinePlan(t,floor,1+i*5,2,1,tick,24,tick,motion,q,true,1);
                    new DivineBody(art,2,1,tick,24,tick,motion,.15).draw();
                    assert t.n>=17&&t.n<=720;
                    if(tick==2)first=t.hash;
                    else assert (first==t.hash)==(motion==0):floor;
                }
                if(q==3&&motion==2)assert royal.add(first):floor;
            }
        }
        assert royal.size()==25;
        System.out.println("PASS 25 sovereign forms x 4 detail x 3 motion x 2 ticks");
        assert Arrays.equals(ranks,new int[]{250,200,25,20,5});
        for(int f=2505;f<=50000;f+=5)t.frame(f,1+f%1000,3,1,19,true);
        t.frame(Integer.MAX_VALUE,1000,3,2,12,true);
        assert DivinePlan.detail(256,0,false)==3&&DivinePlan.detail(257,0,false)==2;
        assert DivinePlan.detail(0,1,false)==1&&DivinePlan.detail(0,0,true)==1;
        assert DivinePlan.detail(0,2,false)==-1&&DivinePlan.detail(9217,0,false)==-1;
        Random random=new Random(53);
        long end=System.nanoTime()+(a.length==0?0:Long.parseLong(a[0])*1000000000L);
        while(System.nanoTime()<end){
            int f=5*(1+random.nextInt(50000000));
            if(t.frames%4==0)f=500*(1+random.nextInt(5));
            t.frame(f,1+random.nextInt(1000),random.nextInt(4),random.nextInt(3),
                random.nextDouble()*900000,random.nextBoolean());
        }
        System.out.println("PASS ranks="+Arrays.toString(ranks)+" frames="+t.frames+" pieces="+t.total+" max="+t.max);
    }
}
