package vn.isekai;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.function.Supplier;

final class Fast {
    private static final String[] labels={"Tháp","HUD","Mây Đào","Nhà","Lưu world","ZIP nền","Đảo mới"};
    private static final long[] start=new long[7], total=new long[7], peak=new long[7], calls=new long[7];
    private static final int[] cap={0,0,560,400};
    private static final Executor worker=job->{
        Thread t=new Thread(job,"Isekai-live-backup");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY-1);
        t.start();
    };
    static void begin(int i){ start[i]=System.nanoTime(); }
    static void end(int i){
        long elapsed=System.nanoTime()-start[i];
        if(i==5){ synchronized(Fast.class){recordTime(i,elapsed);} }
        else recordTime(i,elapsed);
    }
    private static void recordTime(int i,long elapsed){
        calls[i]++;
        total[i]+=elapsed;
        peak[i]=Math.max(peak[i],elapsed);
        if(i==2||i==3){
            int max=i==2?560:400;
            if(elapsed>2000000) cap[i]=Math.max(64,cap[i]/2);
            else if(elapsed<1000000 && elapsed>30000) cap[i]=Math.min(max,cap[i]+16);
        }
    }
    static int due(float ms){return ms>=40.0f?1860:1800;}
    static int budget(int i){return Boolean.getBoolean("isekai.fixedBuild")?(i==2?560:400):cap[i];}
    static synchronized String report(){
        StringBuilder s=new StringBuilder("Beta 3 · lượt / TB / đỉnh (ms)");
        for(int i=0;i<labels.length;i++) if(calls[i]>0)
            s.append(String.format(Locale.ROOT,"\n%s %d / %.3f / %.3f",labels[i],calls[i],total[i]/1e6/calls[i],peak[i]/1e6));
        return s.toString();
    }
    static synchronized void reset(){
        for(int i=0;i<7;i++) calls[i]=total[i]=peak[i]=0;
        cap[2]=560;cap[3]=400;
    }
    static <T> CompletableFuture<T> background(Supplier<T> job){
        return CompletableFuture.supplyAsync(()->{
            begin(5);
            try{return job.get();}finally{end(5);}
        },worker);
    }
    // Preserve z,x,y order, identity comparison and first mismatch exit.
    static boolean scan(int center,Object[] states,ArenaCache.Probe probe,boolean save){
        int k=0;
        for(int z=-13;z<=13;z++)for(int x=center-13;x<=center+13;x++){
            if(save){
                for(int y=79;y<=91;y++) states[k++]=probe.at(x,y,z);
            }else{
                for(int y=79;y<=91;y++) if(states[k++]!=probe.at(x,y,z))return false;
            }
        }
        return true;
    }
}
