package vn.isekai;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;

final class PactPingXaero implements PactPing.Display {
 private static final class Api {
  final Method session,manager,world,dimension,set,add,remove,rename;
  final Object minimap;
  final Constructor<?> constructor;
  final Object gold,normal;
  Api() throws ReflectiveOperationException {
   var builtin=Class.forName("xaero.hud.minimap.BuiltInHudModules");
   var module=Class.forName("xaero.hud.module.HudModule");
   var s=Class.forName("xaero.hud.minimap.module.MinimapSession");
   var m=Class.forName("xaero.hud.minimap.world.MinimapWorldManager");
   var w=Class.forName("xaero.hud.minimap.world.MinimapWorld");
   var ws=Class.forName("xaero.hud.minimap.waypoint.set.WaypointSet");
   var p=Class.forName("xaero.common.minimap.waypoints.Waypoint");
   var c=Class.forName("xaero.hud.minimap.waypoint.WaypointColor");
   var t=Class.forName("xaero.hud.minimap.waypoint.WaypointPurpose");
   minimap=builtin.getField("MINIMAP").get(null);
   session=module.getMethod("getCurrentSession");manager=s.getMethod("getWorldManager");
   world=m.getMethod("getAutoWorld");dimension=w.getMethod("getDimId");set=w.getMethod("getCurrentWaypointSet");
   add=ws.getMethod("add",p);remove=ws.getMethod("remove",p);rename=p.getMethod("setName",String.class);
   constructor=p.getConstructor(int.class,int.class,int.class,String.class,String.class,c,t,boolean.class,boolean.class);
   gold=c.getField("GOLD").get(null);normal=t.getField("NORMAL").get(null);
  }
 }
 private boolean looked;
 private Api api;
 private Object set,point;
 private PactPing.Mark mark;
 private int lastMeters=-1;
 private Api api(){
  if(!looked){
   looked=true;
   try{api=new Api();}catch(ReflectiveOperationException|LinkageError ignored){/* optional provider */}
  }
  return api;
 }
 @Override public boolean show(PactPing.Mark m){
  var a=api();if(a==null)return false;
  try{
   var s=a.session.invoke(a.minimap);
   if(s==null)return false;
   var mgr=a.manager.invoke(s);
   if(mgr==null)return false;
   var w=a.world.invoke(mgr);
   if(w==null||!(a.dimension.invoke(w) instanceof ResourceKey<?> key)||
      !PactPing.sameWorld(m.world(),key.m_135782_().toString()))return false;
   var nextSet=a.set.invoke(w);
   if(nextSet==null)return false;
   // Same temporary, Y-included flags as Xaero's own temporary waypoint action.
   var nextPoint=a.constructor.newInstance(m.x(),m.y(),m.z(),"Ping · "+m.name(),"!",a.gold,a.normal,true,true);
   a.add.invoke(nextSet,nextPoint);
   set=nextSet;point=nextPoint;mark=m;lastMeters=-1;
   return true;
  }catch(ReflectiveOperationException|LinkageError ignored){return false;}
 }
 void distance(Entity viewer){
  if(mark==null||point==null||viewer==null)return;
  double x=viewer.m_20185_()-mark.x()-.5,y=viewer.m_20186_()-mark.y(),z=viewer.m_20189_()-mark.z()-.5;
  int meters=(int)Math.min(Integer.MAX_VALUE,Math.round(Math.sqrt(x*x+y*y+z*z)));
  if(lastMeters==meters)return;
  try{api.rename.invoke(point,"Ping · "+mark.name()+" · "+meters+" m");lastMeters=meters;}
  catch(ReflectiveOperationException|LinkageError ignored){/* the location remains useful */}
 }
 @Override public void hide(){
  if(point!=null){
   try{api.remove.invoke(set,point);}catch(ReflectiveOperationException|LinkageError ignored){/* session may have ended */}
  }
  point=null;set=null;mark=null;lastMeters=-1;
 }
}
