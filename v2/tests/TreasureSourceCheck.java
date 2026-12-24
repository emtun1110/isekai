package vn.isekai;
import java.util.*;
public class TreasureSourceCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
  int drops=0;for(int i=0;i<10000;i++)if(TreasureSourceRules.monster(true,i))drops++;
  check(drops==300,"exact 3 percent eligible rolls");
  for(int i=0;i<10000;i++)check(!TreasureSourceRules.monster(false,i),"ineligible never rolls");
  check(TreasureSourceRules.boss(true,true,false,25),"earned milestone boss");
  check(!TreasureSourceRules.boss(false,true,false,25),"not contributed");
  check(!TreasureSourceRules.boss(true,false,false,25),"not first clear");
  check(!TreasureSourceRules.boss(true,true,true,25),"training");
  int[] depths={5,25,100,500,1000,2500,2505,100000000};
  int prior=0;for(int floor:depths){int tier=TreasureSourceRules.bossMilestoneGrade(floor);check(tier>=prior&&tier<=7,"bounded monotone");prior=tier;}
  check(TreasureSourceRules.campaignKey("VIP2026").equals("gift:VIP2026"),"stable code source");
  System.out.println("TREASURE SOURCES PASS");
 }
}
