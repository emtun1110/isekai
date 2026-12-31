"""Add native debit, replay and restart assertions to the disposable Maya fixture."""
import os
from pathlib import Path
assert os.environ['GITHUB_REF']=='refs/heads/qa/ultimate-stability-053-f621e36c'
p=Path('qa/ultimate/MayaNativeProbe.java')
s=p.read_text()
anchor='  need(PactMayaWork.decorate(owner,-1,2)'
assert s.count(anchor)==1
s=s.replace(anchor,'''  {
   for(int dx:new int[]{-1,1})for(int dz:new int[]{-1,1})
    l.m_6325_((PactIsles.x(id)+dx)>>4,(PactIsles.Z+dz)>>4);
   var lamp=PactIsles.decorPos(id,0);
   l.m_7731_(lamp.m_7495_(),Island.block("grass_block"),2);
   l.m_7731_(lamp,Island.block("lantern"),2);
   b.put("jade",200);b.put("m3",9);
   var page=new PactHarbor(owner,b);page.house();
   int row=0;while(!page.lines.get(row).startsWith("Nhà gỗ"))row++;
   var light=page.actions.get(row+1);
   need(light.get().startsWith("Giữ nguyên")&&l.m_8055_(lamp).equals(Island.block("lantern")),"same lamp retained");
   l.m_7731_(lamp,Island.block("air"),2);
   need(light.get().startsWith("Đã đặt")&&light.get().startsWith("Đã thay đổi"),"placement replay");
   var upgrade=page.actions.get(row);
   var end=PactIsles.pos(id,2,1,-5);
   l.m_7731_(end,Island.block("diamond_block"),2);
   need(upgrade.get().startsWith("Vị trí")&&b.g("jade")==200&&b.g("m3")==9&&b.g("house8")==0&&l.m_8055_(PactIsles.pos(id,0,8,-6)).m_60795_(),"blocked footprint no debit");
   l.m_7731_(end,Island.block("air"),2);
   need(upgrade.get().startsWith("Đã nâng")&&!upgrade.get().startsWith("Đã nâng")&&b.g("jade")==140&&b.g("m3")==5&&b.g("house8")==1,"first debit exactly once");
   page=new PactHarbor(owner,b);page.house();
   need(page.actions.get(row).get().startsWith("Đã nâng")&&b.g("jade")==20&&b.g("m3")==1&&b.g("house8")==2,"second debit");
  }
'''+anchor)
anchor='  var plan=PactMayaWork.get(owner,OWNER);'
i=s.index(anchor,s.index('static void read('))
s=s[:i]+'''  {
   var saved=new PactBloom(Pact.world(owner),OWNER.toString());
   var roof=PactIsles.pos(7,0,12,-6);var lamp=PactIsles.decorPos(7,0);
   l.m_6325_(roof.m_123341_()>>4,roof.m_123343_()>>4);
   l.m_6325_(lamp.m_123341_()>>4,lamp.m_123343_()>>4);
   need(saved.g("house8")==2&&saved.g("jade")==20&&saved.g("m3")==1&&saved.g("decor53_7_0")==1,"restart exact debit and lamp record");
   need(l.m_8055_(roof).equals(Island.block("gold_block"))&&l.m_8055_(lamp).equals(Island.block("lantern")),"restart world state");
  }
'''+s[i:]
p.write_text(s)
