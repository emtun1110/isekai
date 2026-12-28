package vn.isekai;
import static vn.isekai.Royal.*;
final class Badge{
 static String[] prev;static String[][] details=new String[5][],party=new String[0][];
 static void parse(){
 if(prev==PactWire.profile)return;prev=PactWire.profile;details=new String[5][];party=new String[0][];
 for(String row:prev)if(row.startsWith("ui32:")){
 String[] sides=row.substring(5).split("[|]",-1);String[] skills=sides[0].split(";",-1);
 for(int i=0;i<5;i++)details[i]=at(skills,i).split(",",5);
 String[] allies=at(sides,1).split(";");party=new String[allies.length][];
 for(int i=0;i<party.length;i++)party[i]=allies[i].split(",");}}
 static final String[] empty={};
 static String[] detail(int j,String name){parse();String[] v=details[j];return v!=null&&v.length==5&&v[4].equals(name)?v:empty;}
 static void party(Royal u,String name,int y){parse();for(String[] m:party)if(m.length==3&&name.contains(m[0])){u.bar(3,y+13,132,2,num(m[1]),num(m[2]),0xff4faafc);break;}}
 static final int[][] shapes={
 {0x007,0x00f,0x01e,0x03c,0x078,0x4f0,0x6e0,0x3c0,0x180,0x2c0,0x460,0xc00},
 {0x000,0x03e,0x0fe,0x3c0,0x700,0xe10,0xc3c,0xe10,0x780,0x3fe,0x0ff,0x000},
 {0x002,0x00f,0x03e,0x0fc,0x038,0x170,0x0e0,0x1c4,0x388,0x710,0xe20,0x400},
 {0x060,0x1f8,0x7fe,0xc63,0xc63,0xc63,0x663,0x666,0x366,0x1fc,0x0f8,0x060},
 {0x060,0x060,0x462,0x264,0x1f8,0xf9f,0xf9f,0x1f8,0x264,0x462,0x060,0x060}};
 static int[] colors={0xff9ce7ff,0xff63f3ce,0xffc3b0ff,0xffffb876,0xffffdc79};
 static void glyph(Royal u,int i,int x,int y,int tint){
 for(int r=0;r<12;r++)for(int c=0;c<12;c++)if((shapes[i][r]&(2048>>c))!=0)u.box(x+c,y+r,1,1,r<3&&tint!=D?W:tint);}
 static final int[] last=new int[5];
 static final long[] since=new long[5],flash=new long[5];
 static void render(Royal u,int x,int icon,int key,int cost,int mana,int active,int cd,int full,int bg){
 long now=System.nanoTime();
 if(last[key]!=cd){if(last[key]>0&&cd==0)flash[key]=now;since[key]=now;last[key]=cd;}
 boolean poor=cost>mana;int tint=active>0?u.A:cd>0?D:poor?R:colors[icon];
 u.box(x+1,2,33,20,active>0?0xff354865:0xff152943);
 u.box(x,3,1,19,0xff516079);
 u.box(x+2,2,31,1,cd>0?0xff4b6783:poor?R:colors[icon]);
  SkillGlyph.draw(u,Royal.at(PactWire.lines,3+2*key),key,x+3,5,tint);
 u.t(PactKeys.binding(key),x+19,3,u.A,14);
 String label=active>0?""+active:cd>0?""+cd:cost>=0?""+cost:"";
 if(cd>0&&cd<5&&active<=0&&val("still",0)==0){
 int tenths=cd*10-(int)Math.min(9,(now-since[key])/100000000L);
 label=tenths/10+"."+tenths%10;}
 if(!label.isEmpty()){u.push(x+18,13,.8f);u.t(label,0,0,active>0?M:cd>0?W:poor?R:0xff84caff,19);u.pop();}
 u.bar(x+1,22,32,1,cd<=0||active>0?1:Math.max(0,full-cd),cd<=0||active>0?1:Math.max(full,cd),poor&&cd==0?R:active>0?u.A:M);
 if(cd==0&&!poor&&now-flash[key]<550000000L&&val("still",0)==0)Trim33.rim(u.g,x+1,2,33,21,0xffa4ffdf);
 if(cd>0&&active<=0)u.box(x+2,19,12,1,0xff637b99);
 if(poor&&cd==0)u.box(x+16,13,1,6,R);
 }
}
