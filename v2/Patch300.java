import java.nio.file.*;
import java.util.zip.*;
import org.objectweb.asm.*;

// Extend the pinned legacy classes at their return points. Keep their original logic.
public class Patch300 implements Opcodes {
 // Keep the old split layout as the fall-through. Jump over its four groups
 // only when Aurora has drawn the whole card. Reuse the existing join frame.
 static void aurora(Path root)throws Exception{
  Path path=root.resolve(NS+"Overlay.class");
  var node=new org.objectweb.asm.tree.ClassNode();
  new ClassReader(Files.readAllBytes(path)).accept(node,0);
  var method=node.methods.stream().filter(m->m.name.equals("paint")).findFirst().orElseThrow();
  var code=method.instructions;
  var groups=new java.util.ArrayList<org.objectweb.asm.tree.MethodInsnNode>();
  for(var ins:code)if(ins instanceof org.objectweb.asm.tree.MethodInsnNode call&&call.owner.equals(NS+"Painter")&&call.name.equals("group"))groups.add(call);
  var first=groups.get(0);
  var join=groups.get(2).getNext();
  while(join!=null&&join.getOpcode()!=IF_ICMPLE)join=join.getNext();
  if(join==null||code.indexOf(join)>code.indexOf(groups.get(3))||!(join.getPrevious() instanceof org.objectweb.asm.tree.IntInsnNode bound)||bound.operand!=40)throw new IllegalStateException("Aurora join");
  var height=(org.objectweb.asm.tree.VarInsnNode)join.getPrevious().getPrevious();
  var y=(org.objectweb.asm.tree.VarInsnNode)first.getPrevious();
  var add=new org.objectweb.asm.tree.MethodNode();
  add.visitVarInsn(ALOAD,1);
  add.visitVarInsn(ILOAD,4);
  add.visitVarInsn(DLOAD,5);add.visitVarInsn(DLOAD,7);
  for(int i=9;i<=13;i++)add.visitVarInsn(ILOAD,i);
  add.visitVarInsn(ILOAD,height.var);
  add.visitMethodInsn(INVOKESTATIC,NS+"PactAurora","render","(Lvn/isekai/SmartPanel;IIILvn/isekai/HudLink$Frame;IDDIIIIII)Z",false);
  add.instructions.add(new org.objectweb.asm.tree.JumpInsnNode(IFNE,((org.objectweb.asm.tree.JumpInsnNode)join).label));
  add.visitVarInsn(ALOAD,0);add.visitInsn(ICONST_0);add.visitInsn(ICONST_0);add.visitVarInsn(ILOAD,y.var);
  code.insertBefore(first,add.instructions);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(out);Files.write(path,out.toByteArray());
 }
 static void ascent(Path root,String cls)throws Exception{
  String room="Lvn/isekai/Isekai$Room;", player="Lnet/minecraft/server/level/ServerPlayer;";
  Path p=root.resolve(NS+cls+".class");
  ClassReader r=new ClassReader(Files.readAllBytes(p));
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] total={0};
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    MethodVisitor m=super.visitMethod(a,n,d,s,e);
    return new MethodVisitor(ASM9,m){
     boolean party,leech,roomsField; int roomsCalls;
     public void visitCode(){
      super.visitCode();
      if(!cls.equals("Isekai"))return;
      if(n.equals("hurt")&&d.equals("(Lnet/minecraftforge/event/entity/living/LivingDamageEvent;)V")){
       super.visitVarInsn(ALOAD,0);
       super.visitVarInsn(ALOAD,1);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactRescue","intercept","(Lvn/isekai/Isekai;Lnet/minecraftforge/event/entity/living/LivingDamageEvent;)Z",false);
       Label proceed=new Label();
       super.visitJumpInsn(IFEQ,proceed);
       super.visitInsn(RETURN);
       super.visitLabel(proceed);
       super.visitFrame(F_SAME,0,null,0,null);
       total[0]++;
      }
      if(n.equals("leave")&&d.equals("("+player+")V")){
       super.visitVarInsn(ALOAD,1);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactRescue","release","("+player+")V",false);
       total[0]++;
      }
     }
     Label loop;
     void call(String name,String desc){
      super.visitMethodInsn(INVOKESTATIC,NS+"PactAscent",name,desc,false);
      total[0]++;
     }
     public void visitJumpInsn(int op,Label label){
      if(op==GOTO)loop=label;
      super.visitJumpInsn(op,label);
     }
     public void visitLdcInsn(Object v){
      if(cls.equals("Keeper")&&n.equals("save")&&Long.valueOf(3L).equals(v)){v=5L;total[0]++;}
      if("leech".equals(v))leech=true;
      super.visitLdcInsn(v);
     }
     public void visitFieldInsn(int op,String owner,String f,String type){
      if(op==GETFIELD&&cls.equals("Isekai")&&n.equals("win")&&owner.equals(NS+"Isekai$Room")&&f.equals("seconds")){
       call("elapsed","("+room+")I");return;
      }
      roomsField=cls.equals("Isekai")&&n.equals("tick")&&f.equals("rooms");
      party=f.equals("party")&&owner.equals(NS+"Isekai$Room")&&op==GETFIELD;
      if(op==PUTFIELD&&((cls.equals("Stage")&&f.equals("waves"))||(cls.equals("Titan$Life")&&f.equals("phases")))){
       super.visitInsn(POP);
       super.visitVarInsn(ALOAD,cls.equals("Stage")?0:1);
       call(f,"("+ST+")I");
      }
      if(op==GETSTATIC&&owner.equals(NS+"Titan")&&(f.equals("KING")||f.equals("PHASE")))owner=NS+"PactAscent";
      super.visitFieldInsn(op,owner,f,type);
      if(op==PUTFIELD&&f.equals("seconds")&&owner.equals(NS+"Isekai$Room")&&n.equals("tick")){
       for(int i=3;i<=6;i++)if(i!=4)super.visitVarInsn(ALOAD,i);
       super.visitVarInsn(ALOAD,0);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactRescue","step","("+ROOM+"Ljava/util/List;Lvn/isekai/Isekai;)Z",false);
       total[0]++;
       super.visitJumpInsn(IFNE,loop);
      }
     }
     public void visitMethodInsn(int op,String owner,String f,String type,boolean itf){
      if(roomsField&&f.equals("values")&&++roomsCalls==3){
       super.visitMethodInsn(op,owner,f,type,itf);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactReturn","active","(Ljava/util/Collection;)Ljava/util/Collection;",false);
       total[0]++;return;
      }
      if(cls.equals("Isekai")&&owner.equals(NS+"Isekai$Room")&&f.equals("drop")&&(n.equals("logout")||n.equals("tick"))){
       boolean out=n.equals("logout");
       if(out)super.visitVarInsn(ALOAD,1);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactReturn",out?"logout":"drop","("+room+"Ljava/util/UUID;"+(out?"Lnet/minecraftforge/event/entity/player/PlayerEvent$PlayerLoggedOutEvent;":"")+")V",false);
       total[0]++;return;
      }
      if(cls.equals("Menagerie")&&n.equals("follow")&&owner.equals(NS+"Eternal")&&f.equals("pet")){owner=NS+"PactAwake";total[0]++;}
      boolean size=party&&f.equals("size")&&(n.equals("wave")||n.equals("spawn")||n.equals("bind"));
      party=false;
      if(size){
       super.visitInsn(POP);
       super.visitVarInsn(ALOAD,n.equals("bind")?0:1);
       call("count","("+room+")I");return;
      }
      if(f.equals("m_5634_")&&(n.equals("attack")||leech&&n.equals("hurt"))){
       call("drain","("+player+"F)V");leech=false;return;
      }
      if(f.equals("anchor")&&owner.equals(NS+"Titan$Life")){
       super.visitInsn(DUP2);super.visitInsn(POP);
       call("skill","(Lvn/isekai/Titan$Life;)V");
      }
      super.visitMethodInsn(op,owner,f,type,itf);
      if(f.equals("delay"))leech=false;
      if(f.equals("begin")&&owner.equals(NS+"Spire")){
       super.visitVarInsn(ALOAD,1);call("roll","("+room+")V");
      }
     }
    };
   }
  },0);
  System.out.println(cls+" ascent hooks "+total[0]);
  if(total[0]!=switch(cls){case "Isekai"->11;case "Titan","Zones"->2;default->1;})throw new IllegalStateException(cls);
  Files.write(p,w.toByteArray());
 }
 static final String NS="vn/isekai/", ST="Lvn/isekai/Stage;", ROOM="Lnet/minecraft/server/level/ServerLevel;Lvn/isekai/Isekai$Room;", DESK="Lvn/isekai/SmartDesk;", STR="Ljava/lang/String;";
 static void patch(Path root,String cls,String method,String desc,int opcode,String target,String hook,String signature,int... loads)throws Exception{
  Path p=root.resolve(NS+cls+".class");
  ClassReader r=new ClassReader(Files.readAllBytes(p));
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] count={0};
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    MethodVisitor m=super.visitMethod(a,n,d,s,e);
    if(!method.equals(n)||!desc.equals(d))return m;
    return new MethodVisitor(ASM9,m){
     public void visitInsn(int op){
      if(op==opcode){
       for(int i:loads)super.visitVarInsn(i>100?FLOAD:i<0?ILOAD:ALOAD,i>100?i-100:Math.abs(i));
       super.visitMethodInsn(INVOKESTATIC,NS+target,hook,signature,false);
       count[0]++;
      }
      super.visitInsn(op);
     }
    };
   }
  },0);
  if(count[0]==0)throw new IllegalStateException(cls+"."+method);
  Files.write(p,w.toByteArray());
 }
 static void adapt(Path root,String cls,String method)throws Exception{
  Path p=root.resolve(NS+cls+".class");
  ClassReader r=new ClassReader(Files.readAllBytes(p));
  ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);
  int[] count={0};
  r.accept(new ClassVisitor(ASM9,w){
   public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
    MethodVisitor m=super.visitMethod(a,n,d,s,e);
    if(!n.equals(method))return m;
    return new MethodVisitor(ASM9,m){
     public void visitCode(){
      super.visitCode();
      if(cls.equals("Expedition")&&d.equals("("+ROOM+STR+"ZI)I")){
       super.visitVarInsn(ALOAD,2);super.visitVarInsn(ALOAD,1);
       super.visitMethodInsn(INVOKESTATIC,NS+"PactSummit","elite","("+STR+"Lvn/isekai/Isekai$Room;)"+STR,false);
       super.visitVarInsn(ASTORE,2);count[0]++;
      }
     }
     public void visitLdcInsn(Object val){
      if(cls.equals("Aurora")&&"minecraft:food_level".equals(val)){val="isekai:unused_food";count[0]++;}
      super.visitLdcInsn(val);
     }
    };
   }
  },0);
  if(count[0]!=1)throw new IllegalStateException(cls+" hook "+count[0]);
  Files.write(p,w.toByteArray());
 }
 static void hudKeys(Path root)throws Exception{
  Path path=root.resolve(NS+"ClientHud.class");
  ClassReader reader=new ClassReader(Files.readAllBytes(path));
  ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  int[] sites={0};
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String n,String d,String g,String[] e){
    var m=super.visitMethod(a,n,d,g,e);
    if(!n.equals("keys")||!d.equals("(Lnet/minecraftforge/client/event/InputEvent$Key;)V"))return m;
    return new MethodVisitor(ASM9,m){
     public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
      super.visitMethodInsn(op,owner,name,desc,itf);
      if(owner.equals("net/minecraftforge/client/event/InputEvent$Key")&&name.equals("getKey")&&desc.equals("()I")){
       super.visitMethodInsn(INVOKESTATIC,NS+"PactHudKeys","legacyKey","(I)I",false);sites[0]++;
      }
     }
    };
   }
  },0);
  if(sites[0]!=8)throw new IllegalStateException("ClientHud legacy shortcut sites "+sites[0]);
  Files.write(path,writer.toByteArray());
 }
 static void foodLayout(Path root)throws Exception{
  Path file=root.resolve(NS+"SmartPanel.class");
  ClassReader reader=new ClassReader(Files.readAllBytes(file));
  ClassWriter writer=new ClassWriter(reader,0);
  int[] hits={0};
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String n,String d,String sig,String[] ex){
    return new MethodVisitor(ASM9,super.visitMethod(a,n,d,sig,ex)){
     public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
      if(owner.equals(NS+"Painter")&&name.equals("start")&&desc.equals("(IIFZ)V")){
       owner=NS+"PactFood";hits[0]++;
      }
      super.visitMethodInsn(op,owner,name,desc,itf);
     }
    };
   }
  },0);
  if(hits[0]!=1)throw new IllegalStateException("HUD reservation hook "+hits[0]);
  Files.write(file,writer.toByteArray());
 }
 static void hudEditor(Path root,String cls,String method,String callee,String expected)throws Exception{
  Path path=root.resolve(NS+cls+".class");
  ClassReader reader=new ClassReader(Files.readAllBytes(path));
  ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  int[] hit={0};
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String name,String d,String g,String[] e){
    var m=super.visitMethod(a,name,d,g,e);
    if(!name.equals(method))return m;
    return new MethodVisitor(ASM9,m){
     public void visitMethodInsn(int op,String own,String n,String desc,boolean itf){
      if(own.equals(NS+"Studio")&&n.equals(callee)&&desc.equals(expected)){
       super.visitMethodInsn(INVOKESTATIC,NS+"PactHudEditor",n.equals("click")?"action":n,"(L"+NS+"Studio;"+desc.substring(1),false);
       hit[0]++;
      }else super.visitMethodInsn(op,own,n,desc,itf);
     }
    };
   }
  },0);
  if(hit[0]!=1)throw new IllegalStateException("HUD editor "+cls+"."+method+" hook count "+hit[0]);
  Files.write(path,writer.toByteArray());
 }
 static void hudAppearance(Path root,String cls)throws Exception{
  Path path=root.resolve(NS+cls+".class");
  var reader=new ClassReader(Files.readAllBytes(path));
  var writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  int[] sites={0};
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String n,String d,String g,String[] e){
    if(cls.equals("Overlay")&&n.equals("card")&&d.equals("(Lvn/isekai/SmartPanel;III)V")){
     var m=super.visitMethod(a,n,d,g,e);m.visitCode();m.visitVarInsn(ALOAD,0);
     for(int i=1;i<=3;i++)m.visitVarInsn(ILOAD,i);
     m.visitMethodInsn(INVOKESTATIC,NS+"PactBattleHud","classicCard",d,false);
     m.visitInsn(RETURN);m.visitMaxs(0,0);m.visitEnd();sites[0]++;return null;
    }
    var m=super.visitMethod(a,n,d,g,e);
    if(cls.equals("Overlay"))return new MethodVisitor(ASM9,m){
     public void visitLdcInsn(Object val){
      if(val instanceof String text)val=text.replace("Alt+H","HUD");
      super.visitLdcInsn(val);
     }
    };
    if(!cls.equals("Compass")||!n.equals("draw"))return m;
    return new MethodVisitor(ASM9,m){
     public void visitMethodInsn(int op,String owner,String name,String desc,boolean itf){
      if(owner.equals(NS+"Painter")&&name.equals("off")&&desc.equals("()[Z")){
       super.visitMethodInsn(INVOKESTATIC,NS+"PactBattleHud","targetLayers",desc,false);sites[0]++;
      }else super.visitMethodInsn(op,owner,name,desc,itf);
     }
    };
   }
  },0);
  if(sites[0]!=1)throw new IllegalStateException("HUD appearance "+cls+" sites "+sites[0]);
  Files.write(path,writer.toByteArray());
 }
 // Wheel odds and extended equipment grades
 static void album(Path root)throws Exception{
  Path file=root.resolve(NS+"Artisan.class");
  var reader=new ClassReader(Files.readAllBytes(file));
  var writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  int[] hooks={0};
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String name,String d,String sig,String[] ex){
    var m=super.visitMethod(a,name,d,sig,ex);
    String player="Lnet/minecraft/server/level/ServerPlayer;";
    if(name.equals("collect")&&d.equals("("+player+"Lnet/minecraft/world/item/ItemStack;)V")){
     hooks[0]++;
     m.visitCode();m.visitVarInsn(ALOAD,0);m.visitVarInsn(ALOAD,1);
     m.visitMethodInsn(INVOKESTATIC,NS+"PactAlbum","collect",d,false);
     m.visitInsn(RETURN);m.visitMaxs(2,2);m.visitEnd();return null;
    }
    if(!name.equals("menu")||!d.equals("("+player+STR+"Z)V"))return m;
    hooks[0]++;
    return new MethodVisitor(ASM9,m){
     public void visitCode(){
      super.visitCode();
      super.visitVarInsn(ALOAD,0);super.visitVarInsn(ALOAD,1);
      super.visitMethodInsn(INVOKESTATIC,NS+"PactAlbum","menu","("+player+STR+")Z",false);
      var next=new Label();super.visitJumpInsn(IFEQ,next);super.visitInsn(RETURN);
      super.visitLabel(next);super.visitFrame(F_SAME,0,null,0,null);
     }
    };
   }
  },0);
  if(hooks[0]!=2)throw new IllegalStateException("Artisan album hooks");
  Files.write(file,writer.toByteArray());
 }
 static void wheels(Path root,String cls)throws Exception{
  Path path=root.resolve(NS+cls+".class");
  var reader=new ClassReader(Files.readAllBytes(path));
  var writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  boolean kit=cls.equals("TowerKit");
  reader.accept(new ClassVisitor(ASM9,writer){
   public MethodVisitor visitMethod(int a,String name,String d,String sig,String[] ex){
    var m=super.visitMethod(a,name,d,sig,ex);
    if(!kit&&name.equals("draw")&&d.equals("(III)I")){
     m.visitCode();m.visitVarInsn(ILOAD,0);m.visitVarInsn(ILOAD,2);
     m.visitMethodInsn(INVOKESTATIC,NS+"PactOrbit","draw","(II)I",false);
     m.visitInsn(IRETURN);m.visitMaxs(2,3);m.visitEnd();return null;
    }
    return new MethodVisitor(ASM9,m){
     public void visitIntInsn(int op,int value){
      super.visitIntInsn(op,kit&&name.equals("valid")&&op==BIPUSH&&value==10?12:value);
     }
     public void visitFieldInsn(int op,String owner,String field,String type){
      if(kit&&op==PUTSTATIC&&owner.equals(NS+"TowerKit")&&java.util.Set.of("COLOR","ATK","DEF","JEWEL").contains(field))
       super.visitMethodInsn(INVOKESTATIC,NS+"PactOrbit","extend","("+type+")"+type,false);
      super.visitFieldInsn(op,owner,field,type);
      if(kit&&op==GETSTATIC&&owner.equals(NS+"Rarity")&&field.equals("NAME"))
       super.visitMethodInsn(INVOKESTATIC,NS+"PactOrbit","titles","("+type+")"+type,false);
     }
     public void visitInvokeDynamicInsn(String n,String desc,Handle h,Object... args){
      if(kit&&name.equals("make")&&args[0] instanceof String s)args[0]=s.replace("/10","/12");
      if(!kit&&name.equals("panel")&&args[0] instanceof String s&&s.contains("Bảo đảm")){
       super.visitInsn(POP);super.visitInsn(POP);super.visitLdcInsn("Mỗi lượt quay độc lập");return;
      }
      super.visitInvokeDynamicInsn(n,desc,h,args);
     }
     public void visitLdcInsn(Object v){
      if(!kit&&name.equals("odds")&&v instanceof String s&&s.startsWith("Sau 19"))v="Mỗi lượt quay độc lập";
      super.visitLdcInsn(v);
     }
    };
   }
  },0);
  Files.write(path,writer.toByteArray());
 }
 // Shared payout hooks: all ordinary calls retain their exact behavior.
 static void victory(Path root)throws Exception{
  String p="Lnet/minecraft/server/level/ServerPlayer;";
  for(String cls:new String[]{"Isekai","Guild","Cycle","Economy","Spire","Routes","Dawn","Agenda","Season","Constellation","Village"}){
   Path path=root.resolve(NS+cls+".class");
   var node=new org.objectweb.asm.tree.ClassNode();
   new ClassReader(Files.readAllBytes(path)).accept(node,0);
   int changed=0;
   for(var method:node.methods) for(var ins:method.instructions.toArray()){
    if(cls.equals("Isekai")&&method.name.equals("tick")&&ins instanceof org.objectweb.asm.tree.FieldInsnNode field&&field.getOpcode()==PUTFIELD&&field.owner.equals(NS+"Isekai$Room")&&(field.name.equals("finishers")||field.name.equals("bonus"))){
     var b=new org.objectweb.asm.tree.InsnList();b.add(new org.objectweb.asm.tree.InsnNode(DUP2));b.add(new org.objectweb.asm.tree.InsnNode(POP));
     b.add(new org.objectweb.asm.tree.MethodInsnNode(INVOKESTATIC,NS+"PactVictory",field.name,"("+field.desc+"Lvn/isekai/Isekai$Room;)"+field.desc,false));method.instructions.insertBefore(field,b);changed++;
    }
    if(!(ins instanceof org.objectweb.asm.tree.MethodInsnNode call))continue;
    String owner=call.owner,name=call.name;
    String to=null,desc=call.desc;
    if(cls.equals("Isekai")&&method.name.equals("win")&&owner.equals(NS+"Isekai")&&name.equals("leave")){to="leave";desc="(Lvn/isekai/Isekai;"+p+")V";}
    if(cls.equals("Isekai")&&method.name.equals("win")&&owner.equals(NS+"Routes")&&name.equals("finish"))to="routes";
    if(cls.equals("Isekai")&&method.name.equals("win")&&owner.equals(NS+"Journey")&&name.equals("advance")){to="advance";desc="(Lvn/isekai/Journey;Ljava/math/BigInteger;)Z";}
    if(cls.equals("Isekai")&&method.name.equals("login")&&owner.equals(NS+"Guild")&&name.equals("resume")){
     var before=new org.objectweb.asm.tree.InsnList();
     before.add(new org.objectweb.asm.tree.InsnNode(DUP));
     before.add(new org.objectweb.asm.tree.MethodInsnNode(INVOKESTATIC,NS+"PactCheckpoint","claim","("+p+")V",false));
     method.instructions.insertBefore(call,before);changed++;
    }
    if(cls.equals("Agenda")&&method.name.equals("hit")&&owner.equals(NS+"Agenda$Page")&&name.equals("hit")){to="task";desc="(Lvn/isekai/Agenda$Page;IILjava/lang/String;)Z";}
    if((cls.equals("Season")&&method.name.equals("state")||cls.equals("Constellation")&&method.name.equals("weekly"))&&owner.equals(NS+"Season")&&name.equals("progress"))to="week";
    if(cls.equals("Village")&&method.name.equals("activity")&&owner.equals(NS+"Village")&&name.equals("task"))to="villageTask";
    if(cls.equals("Dawn")&&method.name.equals("award")&&owner.equals(NS+"Stage")&&name.equals("award"))to="parcels";
    if(cls.equals("Guild")&&method.name.equals("event")&&owner.equals(NS+"Guild")&&name.equals("valid"))to="valid";
    if(owner.equals("java/time/LocalDate")&&name.equals("now")&&desc.equals("(Ljava/time/ZoneId;)Ljava/time/LocalDate;"))to="date";
    if((cls.equals("Spire")&&method.name.equals("award")||cls.equals("Routes")&&method.name.equals("finish"))&&name.equals("m_21223_")&&desc.equals("()F")){to="health";desc="("+p+")F";}
    if(to!=null){call.setOpcode(INVOKESTATIC);call.owner=NS+"PactVictory";call.name=to;call.desc=desc;call.itf=false;changed++;}
   }
   if(changed==0)throw new IllegalStateException("Victory hook absent: "+cls);
   var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(out);Files.write(path,out.toByteArray());
  }
 }
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);
  if(args.length>1&&args[1].equals("victory")){victory(root);return;}
  wheels(root,"Luck");wheels(root,"TowerKit");
  album(root);
  for(String cls:new String[]{"Stage","Titan$Life","Titan","Isekai","Star","Zones","Keeper","Menagerie"})ascent(root,cls);
  patch(root,"Titan","limit","(Lvn/isekai/Isekai$Room;)I",IRETURN,"PactAscent","limit","(ILvn/isekai/Isekai$Room;)I",0);
  patch(root,"Sculpt$Shape","boss","(IFFF)V",RETURN,"PactCrown","draw","(Lvn/isekai/Sculpt$Shape;FF)V",0,102,103);
  String login="Lnet/minecraftforge/event/entity/player/PlayerEvent$PlayerLoggedInEvent;";
  String finish="(Lnet/minecraft/server/level/ServerPlayer;Lvn/isekai/Isekai$Room;)V";
  patch(root,"Isekai","win",finish,RETURN,"PactEncounter","commit",finish,1,2);
  patch(root,"Isekai","login","("+login+")V",RETURN,"PactReturn","login","(Lvn/isekai/Isekai;"+login+")V",0,1);
  patch(root,"Titan","bind","(Lvn/isekai/Isekai$Room;)V",RETURN,"PactEncounter","restore","(Lvn/isekai/Isekai$Room;)V",0);
  String summit="PactSummit";
  hudKeys(root);
  hudAppearance(root,"Overlay");
  aurora(root);
  hudAppearance(root,"Compass");
  adapt(root,"Aurora","overlay");
  adapt(root,"Expedition","summon");
  patch(root,"Titan","total","("+ST+"I)I",IRETURN,summit,"scale","(I"+ST+"I)I",0,-1);
  patch(root,"Rift","buildRoom","("+ROOM+")V",RETURN,summit,"expand","("+ROOM+")V",0,1);
  patch(root,"Rift","title","("+ST+")"+STR,ARETURN,summit,"title","("+STR+ST+")"+STR,0);
  patch(root,"Zones","mob","("+ST+"ZII)"+STR,ARETURN,summit,"kind","("+STR+ST+"ZII)"+STR,0,-1,-2,-3);
  patch(root,"Zones","pulse","("+ROOM+"Ljava/util/List;)V",RETURN,summit,"pulse","("+ROOM+"Ljava/util/List;)V",0,1,2);
  patch(root,"Boutique","wheel","("+DESK+")Z",IRETURN,"PactWheel","decorate","(Z"+DESK+")Z",0);
  String log="(Lnet/minecraft/server/level/ServerPlayer;"+STR+"Z)V";
  patch(root,"Luck","log",log,RETURN,"PactWire","prize",log,0,1,-2);
  patch(root,"SmartDesk","m_88315_","(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",RETURN,"PactWheel","banner","("+DESK+")V",0);
  PatchMayDao.applyToBuild(root);
  PatchMayDao.applyViews(root);
  foodLayout(root);
  hudEditor(root,"Style","prefs","draw","("+DESK+")V");
  hudEditor(root,"Lantern","click","click","("+DESK+STR+")V");
  PatchDailyShop.applyToBuild(root);
  PatchMayDao.applyHints(root);
 }
}
