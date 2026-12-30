package vn.isekai;
import java.util.*;
public class CollectionPageProbe{
 static void need(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
  var rows=new ArrayList<PactCollectionPage.Row>();for(int i=0;i<58;i++)rows.add(new PactCollectionPage.Row(i%3,"Model "+i,"Status "+i));
  var q=PactCollectionPage.page(1,2,0,0,rows);need(q.pages()==8&&q.rows().size()==8&&q.count()==58,"actual 58 list pages");
  need(PactCollectionPage.decode(q.wire()).equals(q),"round trip");
  q=PactCollectionPage.page(2,2,1,99,rows);need(q.page()==q.pages()-1&&q.rows().stream().allMatch(r->r.status()>0),"only evidence");
  q=PactCollectionPage.page(3,2,2,0,rows);need(q.rows().stream().allMatch(r->r.status()==0),"unknown filter");
  need(PactCollectionPage.decode("1|5|0|0|3|0")==null,"malformed page count");
  need(PactCollectionPage.decode("1|0|0|0|1|1\n3\tx\tx")==null,"invalid evidence");
  var safe=PactCollectionPage.page(4,1,0,0,List.of(new PactCollectionPage.Row(1,"Boss\r\n\t test","detail\n§a")));
  need(PactCollectionPage.decode(safe.wire())!=null,"bounded sanitized wire");
  System.out.println("Collection pages: 58 slots, actual evidence filters, empty/stale malformed wire PASS");
 }
}
