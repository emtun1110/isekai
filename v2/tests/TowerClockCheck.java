package vn.isekai;
import java.time.*;
public final class TowerClockCheck {
 static final ZoneOffset VN=ZoneOffset.ofHours(7);
 static void req(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[]args){
  long midnight=Instant.parse("2026-12-23T17:00:00Z").getEpochSecond();
  int date=(int)LocalDate.of(2026,12,24).toEpochDay();
  req(PactSaga.dayAt(midnight-1)==date-1&&PactSaga.dayAt(midnight)==date,"daily hunt at VN midnight");
  req(PactSaga.guildWeekAt(midnight-1)+1==PactSaga.guildWeekAt(midnight),"guild weekly Thursday VN midnight");
  long monday=Instant.parse("2027-01-03T17:00:00Z").getEpochSecond();
  req(PactSaga.guildWeekAt(monday)==PactSaga.guildWeekAt(monday-1),"guild Thursday anchor retained, no Monday reset");
  req(PactChallenge.weekAt(monday)==PactChallenge.weekAt(monday-1)+1,"weekly training at VN Monday midnight");
  long month=(28L*744L)*86400L-7L*3600L;
  req(PactSaga.seasonAt(month-1)==743&&PactSaga.seasonAt(month)==744,"28-day Saga season at VN midnight");
  req(PactSaga.hoursRemainingAt(month-1)==1&&PactSaga.hoursRemainingAt(month)==672,"season countdown matches actual boundary");
  for(long second=midnight-370L*86400;second<midnight+370L*86400;second+=3600){
   int expected=(int)Instant.ofEpochSecond(second).atOffset(VN).toLocalDate().toEpochDay();
   req(PactSaga.dayAt(second)==expected,"VN day across dates and hours");
   req(PactSaga.guildWeekAt(second)==Math.floorDiv(expected,7),"saved guild Thursday week index parity");
   req(PactChallenge.weekAt(second)==Math.floorDiv(expected+3,7),"saved weekly index parity");
   req(PactSaga.seasonAt(second)==Math.floorDiv(expected,28),"saved season index parity");
  }
  int before=(int)LocalDate.now(VN).toEpochDay();
  int observedDay=PactSaga.day(),observedWeek=PactChallenge.week(),guildWeek=PactSaga.guildWeek();
  int after=(int)LocalDate.now(VN).toEpochDay();
  req(observedDay>=before&&observedDay<=after&&observedWeek>=Math.floorDiv(before+3,7)&&observedWeek<=Math.floorDiv(after+3,7),"actual local date across clock tick");
  req(guildWeek>=Math.floorDiv(before,7)&&guildWeek<=Math.floorDiv(after,7),"actual guild local date");
  System.out.println("GUILD VN WEEK CLOCK PASS THURSDAY ANCHOR");
  System.out.println("TOWER VN CLOCK PASS 740 DAYS/24 HOURS");
 }
}
