import java.nio.file.*;
import java.util.*;
import java.lang.instrument.Instrumentation;
public class Observe {
 static Object read(Class<?> c,String k)throws Exception{
  var f=c.getDeclaredField(k);f.setAccessible(true);return f.get(null);
 }
 public static void premain(String opts,Instrumentation inst){
  var thread=new Thread(()->{
   try{
    while(!Files.exists(Path.of("inspect.now")))Thread.sleep(500);
    ClassLoader loader=Arrays.stream(inst.getAllLoadedClasses()).filter(c->c.getName().equals("vn.isekai.ClientHud")).findFirst().orElseThrow().getClassLoader();
    for(String spec:List.of("ClientHud mode right story","HudPrefs size","Plan live","PactFood live avoid unified","CelestialFxSettings value","PactLayout mode size alpha hidden","Finder pin favorites")){
     try{
      String[] tokens=spec.split(" ");
      Class<?> c=Class.forName("vn.isekai."+tokens[0],true,loader);
      StringBuilder s=new StringBuilder("INSPECT "+tokens[0]);
      for(int i=1;i<tokens.length;i++){
       Object o=read(c,tokens[i]);
       if(tokens[0].equals("Plan")){
        var encode=o.getClass().getDeclaredMethod("encode");encode.setAccessible(true);
        var actual=(Properties)encode.invoke(o);var goal=new Properties();
        try(var in=Files.newInputStream(Path.of("config/isekai-hud-studio.properties"))){goal.load(in);}
        s.append(" count="+actual.size()+" matches="+actual.equals(goal));
        for(var k:goal.keySet())if(!Objects.equals(actual.get(k),goal.get(k)))s.append(" "+k+"->"+actual.get(k));
       }else s.append(" "+tokens[i]+"="+o);
      }
      System.out.println(s);
     }catch(Throwable t){System.out.println("INSPECT "+spec+" "+t);}
    }
   }catch(Throwable t){System.out.println("INSPECT failed "+t);}
  });thread.setDaemon(true);thread.start();
 }
}
