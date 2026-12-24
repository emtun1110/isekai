package vn.isekai;

import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Verify actual instructions (not stale, unused constant-pool entries). */
public final class LegacyHudHintsCheck implements Opcodes {
 static void check(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 public static void main(String[] args)throws Exception{
  String[] owners={"Demo","DeskGuide","HudPrefs","Lantern","Overlay","Plan","SmartDesk","SmartLog","SmartPanel","CloudMap","Isekai","PactPark","PactSearch","Retreat","Saga","Special","Spire","TowerKit","Pact","PactBloom","PactEstate","PactAurora"};
  Set<String> strings=new HashSet<>();int count=0,hook=0;
  try(var zip=new ZipFile(args[0])){
   for(String owner:owners){
    var node=new ClassNode();new ClassReader(zip.getInputStream(zip.getEntry("vn/isekai/"+owner+".class"))).accept(node,0);
    for(var method:node.methods){
     if(owner.equals("Overlay")&&method.name.equals("paint")){
      new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name,method);
     }
     for(var ins:method.instructions){
      if(ins instanceof LdcInsnNode l&&l.cst instanceof String t)strings.add(t);
      if(ins instanceof InvokeDynamicInsnNode d)for(var a:d.bsmArgs)if(a instanceof String t)strings.add(t);
      if(owner.equals("Overlay")&&ins instanceof MethodInsnNode m&&m.owner.equals("vn/isekai/PactAurora")&&m.name.equals("reserve"))hook++;
     }
    }
    count++;
   }
  }
  for(String t:strings){
   check(!t.matches("(?s).*Alt\\s*\\+\\s*[GVHKL](?![A-Za-z]).*"),"Obsolete enabled-key hint: "+t);
   check(!t.contains("N → Mây Đào")&&!t.contains("J • Nhật ký ngày")&&!t.contains("P → Nhận lời")&&!t.contains("K mở cây kỹ năng"),"Obsolete fixed mapping: "+t);
  }
  check(hook==1,"exactly one reserve hook into existing legacy Tower card flow");
  for(String retained:new String[]{"Alt+B","Alt+N","Alt+J","Alt+I","Bố cục HUD","Sổ dị giới"})
   check(strings.stream().anyMatch(t->t.replace("Alt + ","Alt+").contains(retained)),"Existing route must remain "+retained);
  System.out.println("LEGACY HUD ACTIVE STRINGS AND AURORA BYTECODE PASS "+count);
 }
}
