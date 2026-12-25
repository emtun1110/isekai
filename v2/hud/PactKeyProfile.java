package vn.isekai;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Single checked-in snapshot of the player's photographed defaults. */
public final class PactKeyProfile {
 public static final String RESOURCE="/assets/isekai/key-profile.tsv";
 private static final Map<String,String> DEFAULTS=load();
 public static Map<String,String> defaults(){return DEFAULTS;}
 static Map<String,String> read(Reader input)throws IOException{
  var out=new LinkedHashMap<String,String>();
  try(var reader=new BufferedReader(input)){
   for(String line;(line=reader.readLine())!=null;){
    if(line.isBlank()||line.startsWith("#"))continue;
    String[] pair=line.split("\t",-1);
    if(pair.length!=2||pair[0].isBlank()||!pair[1].matches("key\\.(keyboard|mouse)\\.[a-z0-9.]+")||out.putIfAbsent(pair[0],pair[1])!=null)
     throw new IOException("Invalid duplicate or malformed ISEKAI key profile: "+line);
   }
  }
  return Collections.unmodifiableMap(out);
 }
 private static Map<String,String> load(){
  try(var stream=PactKeyProfile.class.getResourceAsStream(RESOURCE)){
   if(stream==null)throw new IOException("Missing "+RESOURCE);
   return read(new InputStreamReader(stream,StandardCharsets.UTF_8));
  }catch(IOException e){throw new ExceptionInInitializerError(e);}
 }
 /** ISEKAI registration itself uses the profile, including intentional unbound defaults. */
 static int isekaiCode(String label){
  String key=DEFAULTS.get("Khế Ước • "+label);
  if("key.keyboard.unknown".equals(key))return -1;
  if("key.keyboard.apostrophe".equals(key))return 39;
  if(key!=null&&key.matches("key\\.keyboard\\.[a-z]"))return Character.toUpperCase(key.charAt(key.length()-1));
  throw new IllegalArgumentException("Invalid ISEKAI shortcut "+label);
 }
 /** Assign reset defaults before Options restores explicit file values. */
 public interface Binding {
  String id();
  boolean usesCurrentDefault();
  void setResetDefault(String value);
  void setCurrent(String value);
 }
 public static void applyDefaults(Iterable<? extends Binding> bindings){
  for(Binding binding:bindings){
   String target=DEFAULTS.get(binding.id());
   if(target==null)continue; // cropped/unseen/other modpack additions
   boolean oldDefault=binding.usesCurrentDefault();
   binding.setResetDefault(target);
   if(oldDefault)binding.setCurrent(target);
   // A custom value already present is not changed. Options then loads any
   // explicit saved key or modifier, including the previous default value.
  }
 }
 private PactKeyProfile(){}
}
