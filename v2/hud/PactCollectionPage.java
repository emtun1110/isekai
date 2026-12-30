package vn.isekai;

import java.util.*;

/** Bounded server page; statuses represent evidence, never guessed achievements. */
final class PactCollectionPage {
 static final String ENTRY="@collection51";
 static final int CATEGORIES=6,PAGE_SIZE=8;
 record Row(int status,String title,String detail){
  Row{if(status<0||status>2||title==null||title.isBlank()||detail==null)throw new IllegalArgumentException("collection row");}
 }
 record Page(int serial,int category,int filter,int page,int pages,int count,List<Row> rows){
  Page{
   if(serial<=0||category<0||category>=CATEGORIES||filter<0||filter>2||page<0||pages<1||page>=pages||count<0||count>32768||rows.size()>PAGE_SIZE)throw new IllegalArgumentException("collection page");
   rows=List.copyOf(rows);
  }
  String wire(){
   var out=new StringBuilder().append(serial).append('|').append(category).append('|').append(filter).append('|').append(page).append('|').append(pages).append('|').append(count);
   for(var row:rows)out.append('\n').append(row.status).append('\t').append(clean(row.title,90)).append('\t').append(clean(row.detail,220));
   return out.toString();
  }
 }
 static String clean(String text,int max){
  String s=text.replaceAll("[\\p{Cntrl}§|]"," ").strip();return s.length()>max?s.substring(0,max-1)+"…":s;
 }
 static Page page(int serial,int category,int filter,int want,List<Row> values){
  var selected=values.stream().filter(r->filter==0||filter==1&&r.status>0||filter==2&&r.status==0).limit(32768).toList();
  int pages=Math.max(1,(selected.size()+PAGE_SIZE-1)/PAGE_SIZE),page=Math.max(0,Math.min(want,pages-1));
  return new Page(serial,category,filter,page,pages,selected.size(),selected.subList(page*PAGE_SIZE,Math.min(selected.size(),(page+1)*PAGE_SIZE)));
 }
 static Page decode(String raw){
  if(raw==null||raw.length()>5000)return null;
  var lines=raw.split("\n",-1);if(lines.length<1||lines.length>PAGE_SIZE+1)return null;
  var head=lines[0].split("\\|",-1);if(head.length!=6)return null;int[] ns=new int[6];
  try{
   for(int i=0;i<6;i++){if(!head[i].matches("[0-9]{1,10}"))return null;ns[i]=Integer.parseInt(head[i]);}
   var rows=new ArrayList<Row>();
   for(int i=1;i<lines.length;i++){
    var cells=lines[i].split("\t",-1);if(cells.length!=3||!cells[0].matches("[0-2]")||cells[1].length()>90||cells[2].length()>220)return null;
    if(cells[1].chars().anyMatch(c->c<32)||cells[2].chars().anyMatch(c->c<32))return null;
    rows.add(new Row(Integer.parseInt(cells[0]),cells[1],cells[2]));
   }
   if(ns[4]!=Math.max(1,(ns[5]+PAGE_SIZE-1)/PAGE_SIZE)||rows.size()!=Math.max(0,Math.min(PAGE_SIZE,ns[5]-ns[3]*PAGE_SIZE)))return null;
   return new Page(ns[0],ns[1],ns[2],ns[3],ns[4],ns[5],rows);
  }catch(IllegalArgumentException bad){return null;}
 }
}
