import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
final class LegacyKeyCheck {
 static List<Object> commands(Path file)throws Exception{
  var node=new ClassNode();
  new ClassReader(Files.readAllBytes(file)).accept(node,0);
  var result=new ArrayList<Object>();
  for(var m:node.methods)if(m.name.equals("keys"))for(var i:m.instructions)
   if(i instanceof LdcInsnNode literal && i.getNext() instanceof MethodInsnNode call && call.name.equals("m_246623_")) result.add(literal.cst);
  return result;
 }
 public static void main(String[] args)throws Exception{
  var after=commands(Path.of(args[0]));var expected=commands(Path.of(args[1]));
  if(!expected.remove("hoi skill")||!expected.contains("hoi phuc")||!after.equals(expected))
   throw new AssertionError("Alt+G must stop dispatching without changing other shortcuts: "+after);
  System.out.println("LEGACY ALT+G DISABLED PASS");
 }
}
