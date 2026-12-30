"""Hand-authored 12px profession icon atlas. All strokes represent the move itself;
no profession-ID, slot-ID, border checksum or color used to distinguish silhouettes.
Waves, slash trails, targets and protective effects are integrated in the composition.
The generated Java source is runtime dependency-free. Pillow is only an authoring tool."""
from PIL import Image, ImageDraw
from pathlib import Path
from math import sin, cos, pi, hypot
import re,sys

N=12
class Art:
    def __init__(self): self.im=Image.new('L',(N,N)); self.d=ImageDraw.Draw(self.im)
    def l(self,pts,w=1): self.d.line(pts,fill=1,width=w); return self
    def p(self,pts): self.d.polygon(pts,fill=1); return self
    def e(self,box,filled=False): self.d.ellipse(box,fill=1 if filled else None,outline=1); return self
    def a(self,box,start,end,w=1): self.d.arc(box,start,end,fill=1,width=w); return self
    def r(self,box,filled=True): self.d.rectangle(box,fill=1 if filled else None,outline=1); return self
    def dot(self,x,y): self.d.point((x,y),fill=1); return self
    def cut(self,pts,w=1): self.d.line(pts,fill=0,width=w); return self
    def clear(self,box): self.d.rectangle(box,fill=0); return self
    def h(self,pts,w=1): self.d.line(pts,fill=2,width=w); return self # integrated highlight, no separate identity bits
    def hp(self,pts): self.d.polygon(pts,fill=2); return self
    def star(self,x,y,r=2,inner=None,points=4):
        inner=inner or r*.35
        return self.p([(round(x+(r if i%2==0 else inner)*sin(i*pi/points)),round(y-(r if i%2==0 else inner)*cos(i*pi/points))) for i in range(points*2)])
    def arrow(self,x1,y1,x2,y2,w=1,head=2):
        vx,vy=x2-x1,y2-y1;l=hypot(vx,vy);ux,uy=vx/l,vy/l
        self.l([(x1,y1),(x2,y2)],w)
        return self.p([(x2,y2),(round(x2-head*ux+head*.7*uy),round(y2-head*uy-head*.7*ux)),(round(x2-head*ux-head*.7*uy),round(y2-head*uy+head*.7*ux))])
    def blade(self,x1,y1,x2,y2,w=2):
        # grip at first point, blade at second. guard normal to the blade.
        vx,vy=x2-x1,y2-y1;length=hypot(vx,vy);ux,uy=vx/length,vy/length
        g=(round(x1+2*ux),round(y1+2*uy));n=(-uy,ux)
        self.l([(x1,y1),g],1).l([(round(g[0]-2*n[0]),round(g[1]-2*n[1])),(round(g[0]+2*n[0]),round(g[1]+2*n[1]))],1)
        self.l([g,(x2,y2)],w).h([(round(g[0]+ux),round(g[1]+uy)),(x2,y2)])
        return self
    def cross(self,x,y,r=2):
        return self.l([(x-r,y),(x+r,y)],2).l([(x,y-r),(x,y+r)],2)
    def shield(self,x,y,w=5,h=6):
        return self.p([(x,y),(x+w,y),(x+w,y+h//2),(x+w//2,y+h),(x,y+h//2)])
    def drop(self,x,y,r=2):
        return self.p([(x,y-r-1),(x-r,y+1),(x-r+1,y+r),(x+r-1,y+r),(x+r,y+1)])
    def snow(self,x,y,r=4):
        self.l([(x-r,y),(x+r,y)]).l([(x,y-r),(x,y+r)])
        step=round(r*.72)
        self.l([(x-step,y-step),(x+step,y+step)]).l([(x-step,y+step),(x+step,y-step)])
        return self.dot(x,y)
    def target(self,x,y,r=3):
        return self.e((x-r,y-r,x+r,y+r)).cross(x,y,1)
    def person(self,x,y):
        return self.e((x-1,y-2,x+1,y),True).l([(x,y+1),(x,y+3)],2).l([(x-2,y+5),(x,y+3),(x+2,y+5)])
    def heart(self,x,y):
        return self.p([(x-3,y-1),(x-2,y-3),(x,y-2),(x+2,y-3),(x+3,y-1),(x,y+3)])
    def flame(self,x,y,r=3):
        self.p([(x,y-r-1),(x+1,y-r+1),(x+r,y),(x+r-1,y+r-1),(x,y+r),(x-r,y+r-1),(x-r,y),(x-1,y+1)])
        return self.h([(x,y+1),(x+1,y+r-1)])
    def paw(self,x,y):
        return self.e((x-2,y,x+2,y+3),True).e((x-3,y-2,x-2,y-1),True).e((x-1,y-4,x,y-2),True).e((x+1,y-3,x+2,y-1),True).dot(x+3,y)
    def spiral(self,x,y,r=5):
        pts=[]
        for k in range(24):
            t=k*.39;d=r*(1-k/28)
            pts.append((round(x+cos(t)*d),round(y+sin(t)*d)))
        return self.l(pts)
    def starpath(self,x,y,r):
        pts=[(round(x+sin(i*2*pi/5)*r),round(y-cos(i*2*pi/5)*r)) for i in range(5)]
        return self.l([pts[i] for i in [0,2,4,1,3,0]])
    def skull(self,x,y):
        self.e((x-3,y-3,x+3,y+1),True).r((x-2,y+1,x+2,y+3))
        self.clear((x-2,y-1,x-1,y)).clear((x+1,y-1,x+2,y)).clear((x,y+2,x,y+3))
        return self
    def note(self,x,y,up=4):
        return self.e((x-2,y-1,x+1,y+1),True).l([(x+1,y),(x+1,y-up),(x+3,y-up+1)],1)
    def bolt(self,x,y):
        return self.p([(x+1,y-5),(x-3,y),(x,y),(x-1,y+4),(x+4,y-2),(x+1,y-2)])
    def hood(self,x,y):
        self.p([(x,y-4),(x-3,y-3),(x-5,y+2),(x-3,y+4),(x+3,y+4),(x+5,y+2),(x+3,y-3)])
        self.e((x-3,y-1,x+3,y+2),False).clear((x-2,y,x+2,y+1))
        return self
    def result(self):
        # Accent the lit top/left surfaces, not the border or slot position.
        p=self.im.load()
        for y in range(N):
            for x in range(N):
                if p[x,y]==1 and (x==0 or p[x-1,y]==0) and (y==0 or p[x,y-1]==0):
                    p[x,y]=2
        return self.im

icons=[]
def add(name,image,meaning): icons.append((name,image.result(),meaning))

# 00 Chiến binh
add("Đòn thép",Art().blade(1,10,10,1,3).l([(7,2),(9,0)]).star(9,5,2),"Khiêm thép: one heavy blade, impact spark")
add("Vung ngang",Art().a((0,0,11,11),16,171,3).blade(1,8,8,5,2),"Broad horizontal sweep and curved slash")
add("Trụ vững",Art().shield(3,1,5,6).clear((5,2,6,4)).l([(0,9),(11,9)],2).l([(2,7),(1,9),(1,11)]).l([(9,7),(10,9),(10,11)]),"Braced shield anchored on firm ground")
add("Xung kích",Art().shield(5,2,5,6).cut([(7,3),(8,4)],1).arrow(0,4,4,4).arrow(0,8,5,8).l([(9,0),(11,0)]),"Forward shield with twin push arrows")
add("Thế thép",Art().blade(2,10,10,1,2).l([(0,8),(8,0)],1).l([(4,11),(11,4)],1).star(9,8,2),"Focused piercing steel with twin thrust paths")
# 01 Pháp sư
add("Pháp lưu",Art().e((5,1,10,6),True).clear((7,2,8,3)).l([(0,9),(3,8),(5,6)],2).l([(1,5),(4,4)]).dot(10,9),"Orb cast along flowing mana trail")
add("Sương phép",Art().e((1,5,7,10),True).e((5,4,10,9),True).clear((3,6,4,7)).snow(7,2,2).dot(1,2),"Cold cloud and a falling crystal")
add("Hồi lưu",Art().a((0,1,11,10),45,302,2).arrow(7,5,11,5).e((4,4,6,6),True),"Mana return wave repels its target")
add("Vệ quang",Art().e((0,0,11,11)).p([(5,1),(8,4),(7,8),(5,10),(3,8),(2,4)]).clear((4,4,6,6)).dot(5,5),"Radiant prismatic self shield")
add("Xung mana",Art().star(5,5,4,1,6).a((0,0,10,10),198,340,2).a((1,1,11,11),16,145,2),"Mana burst through two sweeping currents")
# 02 Sát thủ
add("Dao chớp",Art().blade(1,9,8,2,2).bolt(9,4).l([(0,6),(3,4)],1),"Dagger followed by a lightning flash")
add("Lách bóng",Art().p([(2,2),(5,2),(7,5),(5,7),(1,6),(3,5)]).arrow(4,9,11,4,2).l([(0,9),(2,8)]),"Silhouette sidesteps into a shadow trail")
add("Màn khuya",Art().e((2,0,11,9),True).clear((5,0,11,6)).l([(0,9),(4,8),(8,10),(11,9)],2).dot(1,1).dot(8,2),"Crescent moon sinking into night mist")
add("Cú kết",Art().blade(1,10,10,1,2).heart(8,8).cut([(6,7),(9,9)],1).dot(3,1),"Finishing dagger breaks low-health heart")
add("Nguyệt nhận",Art().p([(9,0),(11,3),(10,7),(6,10),(1,11),(3,8),(6,6),(8,2)]).cut([(8,4),(7,7),(4,9)],1).star(2,3,2),"Moon-shaped blade lunging from the shadows")
# 03 Cung thủ
add("Mũi tên thẳng",Art().a((0,0,8,11),-94,94,1).l([(4,0),(4,11)]).arrow(1,6,11,6,2),"Drawn bow releasing a straight arrow")
add("Ghìm bước",Art().arrow(0,2,10,8,1).snow(4,8,3).l([(8,10),(11,10)]),"Chilling arrow pins movement to frost")
add("Đốm hiệu",Art().target(7,4,3).arrow(0,11,6,5,1).star(2,2,2),"Arrow lights up a target's mark")
add("Tiễn truy",Art().a((0,1,11,11),30,235,1).arrow(3,8,10,3,2).dot(2,4),"Pursuing arrow curves back toward prey")
add("Trận mưa tên",Art().arrow(0,0,6,9,1).arrow(4,0,9,9,1).arrow(8,0,11,6,1).l([(1,11),(10,11)]),"Three arrows rain over a landing zone")
# 04 Hỗ trợ
add("Tia nâng đỡ",Art().person(2,5).arrow(4,7,9,2,2).cross(9,2,2),"Healing ray sent directly to ally")
add("Che chở",Art().a((0,0,11,10),180,360,2).person(5,5).l([(1,5),(1,9),(10,9),(10,5)]),"Protective canopy around an ally")
add("Bước nhẹ",Art().p([(1,8),(3,4),(6,7),(10,7),(11,9),(9,10),(1,10)]).arrow(1,2,10,2,1).l([(0,5),(2,5)]),"Swift winged step and speed trail")
add("Rửa độc",Art().drop(4,5,3).clear((3,6,4,7)).cross(9,3,2).l([(1,10),(6,10)]),"Cleansing water drop with purification cross")
add("Đồng hành",Art().person(2,5).person(9,5).heart(5,3).h([(4,3),(6,3)]),"Two allies bound by healing heart")
# 05 Triệu hồi sư
add("Ấn tinh",Art().p([(5,0),(10,5),(5,10),(0,5)]).clear((3,3,7,7)).star(5,5,2).dot(1,1).dot(10,10),"Diamond-shaped astral summoning seal")
add("Linh thể nhỏ",Art().p([(4,1),(8,2),(10,5),(9,8),(6,10),(4,8),(1,9),(2,4)]).clear((5,4,6,5)).clear((8,4,8,5)).star(1,1,1),"Small floating familiar, visible eyes")
add("Dây trói",Art().l([(1,0),(3,4),(6,4),(7,7),(3,9),(1,7),(4,5),(10,5),(11,9)],2).l([(3,10),(9,10)]),"Curving binding rope ensnares feet")
add("Thu sinh lực",Art().heart(8,4).arrow(6,6,1,10,2).e((0,8,3,11)).dot(4,1),"Life drawn from a heart back to caster")
add("Trận linh thể",Art().e((0,0,11,11)).p([(3,2),(5,4),(4,7),(1,8),(1,4)]).p([(8,4),(11,6),(10,10),(7,8),(6,5)]).clear((2,4,2,5)).clear((8,6,8,7)),"Two spirits orbit summoning arena")
# 06 Kiếm sĩ
add("Kiếm tuyến",Art().blade(0,10,10,0,2).arrow(2,11,11,2,1).l([(5,0),(10,0),(10,5)]),"Long sword with forward thrust trajectory")
add("Bán nguyệt",Art().e((0,0,11,11),True).clear((0,0,8,7)).p([(0,6),(4,10),(8,9),(11,3),(11,8),(8,11),(3,11)]),"Broad half-moon sword arc")
add("Dấn kiếm",Art().blade(4,9,11,2,2).arrow(0,4,6,4).l([(0,7),(4,7)],2).dot(0,10),"Forward sword dash, directional movement trails")
add("Bẻ thế",Art().shield(5,1,6,6).cut([(8,1),(7,4),(9,6),(7,7)],2).blade(0,10,7,3,1),"Sword cracking enemy guard")
add("Vạn kiếm lạc",Art().blade(1,0,3,8,1).blade(5,0,5,10,1).blade(10,0,8,8,1).star(5,10,2),"Falling volley of three distinct blades")
# 07 Cuồng chiến
add("Rìu phá thế",Art().l([(2,10),(8,2)],2).p([(5,0),(11,0),(11,5),(8,5),(6,3)]).arrow(0,8,4,8).dot(10,9),"Axe head smashing and pushing aside")
add("Hút huyết",Art().drop(8,4,3).clear((7,4,7,6)).arrow(7,8,1,8,2).heart(2,4),"Blood sucked from drop toward heart")
add("Tiếng gầm",Art().p([(1,2),(4,2),(6,4),(5,6),(2,7),(1,5)]).clear((3,4,4,5)).a((4,1,10,10),-90,90,2).a((6,0,11,11),-90,90),"Open roar muzzle with sound waves")
add("Đoạt hơi",Art().p([(0,1),(4,1),(9,6),(10,9),(7,10),(5,7),(3,4)]).cut([(3,3),(7,7)],1).drop(10,2,1).l([(0,11),(4,11)],2),"Heavy execution axe with falling blood")
add("Bão huyết",Art().spiral(5,5,5).drop(3,3,1).drop(8,8,2).h([(5,1),(8,2)]),"Blood drops circulating in a storm vortex")
# 08 Kỵ sĩ
add("Khiên dẫn đường",Art().shield(3,3,6,7).clear((5,5,7,6)).arrow(6,3,6,0,1).l([(0,7),(2,5)]).l([(9,5),(11,7)]),"Leading shield, front-facing marker and taunt rays")
add("Dựng thế thủ",Art().shield(2,1,7,8).p([(4,2),(7,2),(7,5),(5,7),(4,5)]).clear((5,3,6,4)).l([(1,10),(10,10)],2),"Set large shield in defense stance")
add("Hiệu lệnh bảo hộ",Art().shield(4,0,4,5).person(2,6).person(9,6).a((0,0,11,11),190,350),"Signal shield over two protected allies")
add("Phản xung",Art().shield(0,2,4,7).clear((1,4,2,5)).arrow(5,4,11,4,2).arrow(5,7,10,9,1),"Shield sends two returning pushes")
add("Thành vàng",Art().p([(0,3),(0,0),(2,0),(2,3),(4,3),(4,1),(7,1),(7,3),(9,3),(9,0),(11,0),(11,11),(0,11)]).clear((4,7,7,11)).l([(0,5),(11,5)]),"Fortification battlements with protective gate")
# 09 Hỏa pháp sư
add("Tàn hỏa",Art().flame(6,6,3).l([(1,10),(2,8),(0,9)]).star(10,1,1),"Lone flame ember flickering upward")
add("Vành than",Art().e((0,3,11,10)).flame(2,3,1).flame(9,3,1).drop(5,6,1),"Circle of smoldering coals")
add("Nổ tàn tro",Art().star(5,5,5,1,8).clear((4,4,6,6)).dot(1,1).dot(10,10),"Ash ignition explosion with hollow hot core")
add("Hỏa vực",Art().flame(2,6,2).flame(6,5,3).flame(10,7,1).l([(0,11),(11,11)],2),"Field of flames rising from burning ground")
add("Nhật giáng",Art().e((2,0,9,7),True).clear((4,2,5,3)).l([(0,2),(1,4)]).l([(10,1),(11,3)]).p([(4,7),(7,7),(9,11),(5,9),(2,11)]),"Falling incandescent sun breaking into fire rays")
# 10 Băng pháp sư
add("Kim sương",Art().p([(1,10),(7,1),(9,0),(9,3),(4,10)]).h([(4,7),(8,1)]).snow(9,8,2),"Long frost needle accompanied by cold crystal")
add("Giá tỏa",Art().r((2,4,9,10),False).a((3,0,8,8),180,360,2).snow(5,7,2),"Ice lock binding an enemy")
add("Vỡ tinh băng",Art().p([(5,0),(8,4),(6,8),(3,5)]).cut([(5,2),(6,4),(4,6)]).p([(1,1),(3,2),(1,4)]).p([(9,7),(11,6),(11,10)]).p([(0,8),(3,9),(1,11)]),"Cracked ice crystal scattering sharp fragments")
add("Màn tuyết trắng",Art().snow(3,3,3).snow(8,6,3).snow(2,10,1).l([(0,1),(11,1)]),"Overlapping snowflakes form a cold veil")
add("Băng kỷ vỡ",Art().p([(0,10),(2,1),(4,7),(6,0),(7,7),(10,2),(11,11)]).cut([(1,8),(4,6),(6,8),(9,6),(10,8)],1).star(10,0,1),"Jagged colossal ice sheet splintering")
# 11 Không gian sư
add("Mũi gấp",Art().p([(0,0),(5,0),(10,5),(5,10),(0,10),(6,5)]).clear((3,4,4,6)).arrow(4,5,11,5,1),"Folded space wedge, piercing through")
add("Bước gấp",Art().e((0,0,5,9)).e((6,2,11,11)).arrow(2,7,9,4,2),"Dash between two linked portals")
add("Đảo cực",Art().arrow(5,4,1,0,2).arrow(6,7,10,11,2).e((3,3,8,8)).clear((5,5,6,6)),"Opposing poles around displaced center")
add("Neo vực",Art().l([(5,0),(5,7)],2).e((3,0,7,3)).a((0,4,10,11),0,180,2).arrow(0,6,3,6).arrow(11,6,8,6),"Abyss anchor draws targets inward")
add("Nếp gãy chân trời",Art().l([(0,2),(4,4),(3,6),(8,6),(7,9),(11,11)],3).arrow(0,8,4,6,1).arrow(11,3,7,6,1),"Broken horizon rift pulls opposite sides inward")
# 12 Ảnh vệ
add("Bước vô thanh",Art().p([(0,9),(2,4),(5,4),(7,7),(10,8),(10,10),(1,10)]).cut([(4,6),(7,7)],1).dot(2,1).dot(6,2),"Silent foot silhouette with fading tracks")
add("Ám kích",Art().hood(4,5).blade(5,10,11,2,1).clear((3,5,4,6)),"Hidden hood beside ambush blade")
add("Đổi bóng",Art().p([(0,3),(3,1),(5,3),(3,6),(0,5)]).p([(6,6),(9,4),(11,6),(9,9),(6,8)]).arrow(4,1,11,3).arrow(7,10,0,9),"Two shadow figures switching positions")
add("Dập đèn",Art().l([(1,4),(5,4),(6,8),(8,10),(0,10),(2,8),(3,4)],2).flame(4,2,1).l([(0,0),(11,11)],2),"Extinguished lantern and disabling slash")
add("Vết chém vô ảnh",Art().a((0,0,11,11),-12,142,2).a((1,1,11,10),188,315,1).blade(0,9,9,1,1).dot(2,0),"Nearly invisible crossing slash paths")
# 13 Độc sư
add("Mạch độc",Art().l([(0,10),(2,8),(3,6),(5,6),(6,3),(10,1)],2).drop(7,8,2).dot(1,3).dot(4,1),"Venom coursing along a winding vein")
add("Sương úa",Art().e((0,4,7,8),True).e((4,2,11,8),True).clear((3,5,4,6)).dot(1,10).dot(6,10).dot(9,9).dot(10,11),"Poison fog with scattered droplets")
add("Ăn mòn huyết",Art().drop(4,5,3).cut([(1,6),(4,4),(5,7)],1).p([(8,0),(10,0),(10,4),(11,6),(7,6),(8,4)]).dot(9,9),"Corrosive potion eating blood drop")
add("Dịch suy",Art().p([(0,1),(5,1),(5,6),(8,6),(8,10),(0,10)]).cut([(1,3),(3,5),(2,6),(5,7)],1).arrow(10,1,10,11,2),"Deteriorating body and downward plague arrow")
add("Dịch triều",Art().l([(0,10),(1,5),(4,3),(7,4),(10,1),(11,0)],3).drop(8,8,2).skull(3,7),"Surging poisonous tide with sickened skull")
# 14 Song đao
add("Nhị nhận",Art().blade(0,1,10,11,2).blade(0,11,10,1,2),"Two crossed blades in sweeping cross")
add("Đảo lưỡi",Art().blade(1,10,8,4,2).a((0,1,11,11),180,335,1).arrow(9,1,11,4),"Twin blade reversal, turning motion")
add("Lưỡi rút",Art().blade(9,1,2,9,2).arrow(10,10,5,10,1).drop(2,3,2),"Retracting blade siphons a blood drop")
add("Cắt mạch",Art().l([(0,3),(3,3),(4,6),(7,6),(9,9),(11,9)],2).blade(0,11,10,0,2).dot(8,2),"Blade severs blood vessel")
add("Ngàn lưỡi kết",Art().blade(0,10,7,0,1).blade(4,11,11,2,1).blade(0,2,9,8,1).star(8,9,2),"Multi-directional finisher blades converge")
# 15 Xạ thủ
add("Tâm tiễn",Art().target(6,5,4).arrow(0,5,11,5,2).dot(6,5),"Arrow passes through centered bullseye")
add("Tiễn xuyên",Art().arrow(0,5,11,5,2).l([(4,0),(4,3),(2,4)],2).l([(8,6),(7,8),(7,11)],2).l([(6,1),(8,3),(9,2)],1),"Horizontal arrow punctures broken protective plates")
add("Lấy tầm",Art().e((0,0,11,11)).e((4,4,7,7)).l([(0,5),(3,5)]).l([(8,5),(11,5)]).l([(5,0),(5,3)]).l([(5,8),(5,11)]),"Focused targeting scope and range reticle")
add("Hạ cánh chim",Art().p([(0,2),(4,3),(6,6),(9,3),(11,2),(10,7),(6,9),(2,7)]).arrow(3,0,8,11,1),"Arrow grounds a flying bird")
add("Đường tên viễn",Art().arrow(0,11,11,0,2).l([(0,7),(7,0)]).l([(4,11),(11,4)]).star(2,2,1),"Long-distance arrow with two parallel pressure paths")
# 16 Thợ săn
add("Đánh dấu con mồi",Art().paw(5,4).l([(0,0),(2,0),(0,2)]).l([(9,0),(11,0),(11,2)]).l([(0,9),(0,11),(2,11)]).l([(11,9),(11,11),(9,11)]),"Paw print within hunting mark brackets")
add("Cước bẫy",Art().p([(0,7),(1,5),(3,7),(5,5),(7,7),(9,5),(11,7),(11,10),(0,10)]).cut([(2,8),(9,8)],1).l([(5,0),(5,4)],2),"Toothed trap snags the victim's foot")
add("Đuổi dấu",Art().paw(2,7).paw(8,2).arrow(5,10,10,5,1),"Two tracked footprints and pursuit arrow")
add("Thú dẫn lối",Art().p([(0,0),(2,3),(5,2),(8,3),(11,0),(10,6),(6,10),(3,9),(1,6)]).clear((3,5,4,6)).clear((7,5,8,6)).dot(6,8),"Hunter's companion, wolf-like head")
add("Cuộc săn đêm",Art().e((4,0,11,7),True).clear((7,0,11,4)).paw(3,7).arrow(7,11,11,7,1),"Night hunt: crescent, paw and pursuit")
# 17 Ma cung
add("Tiễn nguyền",Art().arrow(0,10,9,1,1).skull(8,7).dot(0,1),"Cursed arrow carries skull hex")
add("Tiễn tro",Art().arrow(0,7,11,3,2).flame(3,9,2).dot(0,2).dot(5,1),"Flaming arrow sheds small ash embers")
add("Tiễn dòng chảy",Art().l([(0,1),(4,3),(1,5),(5,7),(2,10)],2).arrow(5,6,11,6,2).dot(7,1),"Arrow driven by a moving energy current")
add("Tiễn chuyển pha",Art().arrow(0,11,11,0,1).e((2,2,6,6)).p([(8,8),(11,9),(9,11),(6,10)]).bolt(9,4),"Arrow moves through three elemental phases")
add("Vòm sao ma",Art().a((0,0,11,11),180,360,2).star(2,6,2).star(6,3,2).star(9,8,2).arrow(5,10,5,5,1),"Magic arch shelters constellation of arcane arrows")
# 18 Mục sư
add("Ban phúc",Art().p([(0,5),(2,3),(5,6),(8,3),(10,4),(9,8),(6,10),(3,8)]).cross(6,2,2),"Blessing cross bestowed by open hands")
add("Ánh sạch",Art().star(5,5,5,1,4).e((3,3,7,7)).dot(1,8).dot(10,2),"Purifying light crystal and ring")
add("Lá chắn thánh",Art().shield(1,0,9,10).clear((4,2,6,7)).cross(5,4,2).h([(4,2),(5,2),(5,4)]),"Sacred shield with central highlighted cross")
add("Tia răn",Art().star(2,2,2).l([(3,3),(10,10)],2).arrow(8,2,8,7,1).l([(5,9),(11,9)]),"Admonishing beam lowers enemy strength")
add("Phúc lành lớn",Art().heart(5,6).star(5,1,2).cross(1,7,1).cross(10,6,1).a((0,0,11,11),210,330),"Grand healing blessing over group")
# 19 Nhạc sĩ
add("Nhịp chân",Art().note(3,8,5).arrow(6,3,11,3,1).l([(0,10),(9,10),(11,8)]),"Musical beat accelerates footsteps")
add("Bản hùng ca",Art().p([(0,1),(4,3),(9,0),(9,8),(4,9),(0,6)]).note(6,6,3).star(10,10,1),"Heroic score sheet and soaring note")
add("Âm dội",Art().p([(0,3),(4,3),(7,0),(7,11),(4,8),(0,8)]).a((6,2,11,9),-90,90,1).dot(11,5),"Echo speaker pulse knocks targets outward")
add("Âm phục hồi",Art().heart(4,5).note(8,8,5).cross(1,9,1),"Restorative musical note and heart")
add("Khúc vang cuối",Art().note(2,8,6).note(7,5,4).l([(3,2),(8,1)],2).a((0,0,11,11),20,150),"Final anthem with connected rising notes and echo")
# 20 Kết giới sư
add("Hộ ấn",Art().p([(5,0),(10,3),(9,8),(5,11),(1,8),(0,3)]).clear((3,3,7,7)).p([(5,3),(7,5),(5,7),(3,5)]),"Hexagonal barrier seal")
add("Tường dội",Art().r((4,0,6,11)).arrow(4,3,0,3,2).arrow(7,8,11,8,2),"Wall redirects attacks to opposite sides")
add("Vùng bất động",Art().r((0,0,11,11),False).person(5,4).l([(1,9),(10,9)]).l([(2,8),(2,11)]).l([(9,8),(9,11)]),"Fixed boundary immobilizes figure")
add("Vành tĩnh",Art().e((0,0,11,11)).e((2,2,9,9)).cross(5,5,1).dot(5,0).dot(5,11),"Calm cleansing double ring")
add("Lũy thiên không",Art().p([(0,11),(0,6),(3,2),(5,0),(8,2),(11,6),(11,11)]).clear((2,7,9,10)).l([(5,1),(5,6)],2).l([(1,7),(10,7)]),"Sky-dome fortification and shield ribs")
# 21 Tử linh sư
add("Lời rút hồn",Art().skull(7,4).l([(6,8),(4,10),(0,9)],2).arrow(4,8,0,8),"Soul trail siphoned out of skull")
add("Linh cốt",Art().e((0,0,3,3),True).e((0,3,3,6),True).l([(2,3),(9,10)],2).e((8,7,11,10),True).e((8,9,11,11),True),"Animated skeletal bone")
add("Mộ chú",Art().p([(2,10),(2,3),(4,1),(8,1),(10,3),(10,10)]).clear((5,3,7,4)).cross(6,6,1).l([(0,11),(11,11)]),"Cursed tombstone")
add("Tàn hồn trỗi",Art().p([(0,10),(2,8),(3,5),(5,3),(5,0),(9,2),(10,5),(8,8),(11,10)]).clear((6,3,7,4)).arrow(1,2,4,6),"Rising ghost draws nearby spirit inward")
add("Triều âm hồn",Art().skull(3,4).p([(7,1),(11,4),(10,8),(7,11),(4,9),(7,6)]).clear((8,4,9,5)).l([(0,10),(4,10)]),"Skull and sweeping soul wave")
# 22 Khế ước sư
add("Dấu gọi khế",Art().r((1,1,10,10),False).r((3,3,8,8),False).l([(0,5),(11,5)]).star(5,5,2),"Nested contract glyph calling a familiar")
add("Hỏa hiến",Art().p([(0,9),(11,9),(9,11),(2,11)]).flame(5,4,3).drop(1,3,1),"Sacrificial flame atop offering altar")
add("Khế đoạt mạng",Art().heart(4,4).blade(1,11,10,2,2).cut([(2,4),(6,4)],1),"Blood contract blade exchanges health")
add("Hồi khế",Art().r((0,3,7,10),False).l([(2,5),(5,5)]).l([(2,7),(5,7)]).arrow(10,9,6,1,2),"Contract scroll returns life energy")
add("Đại khế hiến",Art().drop(5,4,3).clear((4,3,5,4)).p([(0,8),(11,8),(9,11),(2,11)]).l([(1,0),(1,5),(3,6)]).l([(10,0),(10,5),(8,6)]),"Grand sacrifice: blood drop suspended above contract altar")
# 23 Tinh linh sư
add("Mạch sơ tố",Art().flame(2,4,1).snow(8,3,2).bolt(7,8).l([(1,8),(4,9),(5,7)]),"Three elemental sources flowing together")
add("Gió tinh linh",Art().l([(0,2),(7,2),(9,1),(10,0)],2).l([(1,5),(9,5),(11,4)],1).arrow(0,9,10,9,2),"Three wind currents accelerate allies")
add("Tinh vệ nguyên tố",Art().p([(5,0),(9,3),(10,8),(6,11),(1,8),(2,3)]).clear((4,4,7,6)).star(1,1,1).dot(10,1),"Elemental guardian crystal spirit")
add("Suối sao",Art().star(5,2,2).l([(5,4),(3,6),(1,7),(0,10)],2).l([(6,4),(8,6),(10,7),(11,10)],2).cross(5,9,1),"Starlight fountain flows into healing cross")
add("Bão hợp tố",Art().spiral(5,5,5).flame(2,2,1).snow(9,8,2).bolt(5,6),"Blended storm of flame, frost and lightning")
# 24 Kiếm sĩ Hội
add("Nhất tuyến",Art().blade(1,5,11,5,2).l([(1,2),(7,2)]).l([(2,8),(10,8)]),"One horizontal sword line with speed paths")
add("Kiếm rẽ sóng",Art().blade(1,10,8,1,2).l([(0,8),(2,8),(5,6),(8,8),(11,8)],2).l([(2,11),(5,10),(8,11)]),"Sword divides breaking waves")
add("Mũi kiếm phá giáp",Art().shield(7,1,4,8).cut([(8,2),(9,4),(8,6),(10,8)],1).blade(0,9,10,3,2),"Pointed blade penetrates cracked armor")
add("Vào thế chém",Art().person(3,5).blade(4,8,11,1,2).a((1,0,11,11),200,305),"Fighter enters raised cutting stance")
add("Vòm kiếm giáng",Art().a((0,0,11,10),180,360,2).blade(3,2,3,9,1).blade(9,2,9,9,1).blade(6,0,6,11,1),"Arcing canopy of three descending swords")
# 25 Pháp sư Hội
add("Hỏa quang nguyên tố",Art().flame(5,6,3).star(2,2,2).star(9,3,2).l([(4,10),(7,10)]),"Elemental fire with radiant points")
add("Phấn sương lạnh",Art().snow(6,5,4).dot(0,3).dot(1,9).dot(3,11).dot(11,1).dot(10,10),"Dusty frost crystal with spray")
add("Cộng hưởng tro",Art().e((3,3,8,8),True).clear((5,5,6,6)).a((0,0,11,11),45,145,2).a((0,0,11,11),225,325,2).dot(1,1).dot(10,10),"Ash resonance ripples from burning core")
add("Bẻ hướng pháp lực",Art().arrow(0,10,5,5,2).l([(5,5),(5,1)],1).arrow(5,5,11,3,2).star(5,5,2),"Mana beam bends into a new direction")
add("Đại tuần hoàn",Art().arrow(1,5,4,1,2).arrow(5,1,10,5,2).arrow(10,6,5,10,2).arrow(4,10,1,6,2).star(5,5,2),"Closed rotating cycle of elemental power")
# 26 Ảnh Bộ / Sát thủ Hội signature icons
add("Ẩn Thân",Art().p([(5,0),(2,2),(0,7),(3,8),(1,11),(10,11),(8,8),(11,7),(8,2)]).clear((3,5,4,6)).clear((7,5,8,6)).cut([(5,8),(4,10),(4,11)],1).clear((1,11,2,11)).clear((9,11,10,11)),"Fading hooded shadow with hollow eyes and dissolving cloak")
add("Ảnh sát đâm lén",Art().e((8,0,10,2),True).l([(9,3),(9,7),(10,10)],2).l([(8,5),(6,5)],1).blade(0,10,7,5,2).star(5,2,1),"Backstab from behind victim's shoulder")
add("Lướt màn đêm",Art().e((8,0,10,2),True).l([(9,3),(6,6)],2).l([(6,6),(9,8),(11,8)],2).l([(6,6),(4,9),(2,10)],1).l([(7,4),(11,4)],1).l([(0,2),(6,2)],1).l([(0,6),(4,6)],1).dot(0,10),"Shadow runner darts through long speed trails")
add("Thu lưỡi kết liễu",Art().l([(0,0),(4,5)],2).l([(5,0),(6,4)],1).l([(11,1),(7,5)],2).l([(0,10),(4,6)],2).l([(11,11),(7,6)],2).star(5,6,2),"Five slashes converge on a marked finisher")
add("Dư ảnh đoạn mệnh",Art().starpath(5,5,5).star(5,5,2).dot(0,5).dot(10,5).dot(5,11),"Distinct five-point star execution seal")
# 27 Cung thủ Hội
add("Tiễn mục kích",Art().e((0,2,10,10)).e((3,4,7,8),True).arrow(10,0,7,4,1).dot(10,10),"Target sight locked by marking arrow")
add("Xuyên mũi tên",Art().arrow(0,10,11,0,2).r((3,0,4,5)).r((7,7,8,11)).l([(0,5),(1,6)]),"Diagonal arrow bores through two armor plates")
add("Truy tiễn",Art().arrow(0,1,6,7,1).arrow(0,5,10,10,1).target(9,1,2),"Tracking arrows from two angles")
add("Trói bằng tên",Art().arrow(0,1,10,10,1).arrow(10,1,1,10,1).l([(2,10),(9,10)],2).e((3,4,7,8)),"Two binding arrows cross and trap")
add("Trận tiễn truy tung",Art().target(5,5,2).arrow(0,0,4,4).arrow(11,0,6,4).arrow(0,11,4,6).arrow(11,11,6,6),"Four pursuing arrows home into center")
# 28 Triệu hồi sư Hội
add("Linh vệ tầm gần",Art().hood(5,5).shield(4,5,4,5).clear((4,6,5,7)).dot(0,9),"Close-range guardian spirit with tiny shield")
add("Phù vướng chân",Art().r((1,0,6,7),False).l([(3,2),(4,2),(3,4),(5,4)]).snow(8,8,3).l([(1,10),(10,10)]),"Binding talisman slows feet with frost")
add("Rút hồn mục tiêu",Art().p([(5,1),(9,2),(11,5),(8,8),(5,7),(3,9),(1,8),(2,4)]).clear((6,4,7,5)).arrow(6,9,0,11,1),"Spirited phantom drawn out of enemy")
add("Luồng dắt hồn",Art().p([(8,1),(11,4),(9,7),(7,5),(7,2)]).l([(9,6),(6,7),(4,5),(2,7),(1,10)],2).arrow(4,8,0,9,1),"Curving spirit tether guides soul inward")
add("Bão ấn triệu linh",Art().spiral(5,5,5).r((0,1,3,4),False).r((8,7,11,10),False).p([(5,4),(7,6),(5,8),(3,6)]),"Sigils spiral around summoned spirit")
# 29 Tu sĩ Hội
add("Chữa lành tiếp sức",Art().cross(3,3,3).arrow(5,3,11,3,1).person(8,6),"Healing cross sends support to ally")
add("Tẩy uế",Art().drop(6,5,4).clear((5,4,7,6)).star(1,1,1).star(10,9,2),"Large cleansing drop washes away impurity")
add("Áo choàng thánh",Art().p([(4,0),(7,0),(9,3),(11,11),(1,11),(3,3)]).cut([(5,2),(5,11)],1).cross(7,6,2),"Holy cloak with embroidered cross")
add("Nhịp chân hành hương",Art().p([(0,9),(2,5),(4,5),(6,8),(9,8),(10,10),(1,10)]).l([(7,0),(7,6)],2).l([(7,0),(10,1),(7,3)],1),"Pilgrim's step and travelling staff")
add("Phúc lành tái sinh",Art().a((0,0,11,11),30,315,2).arrow(9,2,11,5,1).heart(5,5).cross(5,5,1),"Renewal ring around healing heart")
# 30 Kỵ sĩ Hội
add("Khiên tuyến đầu",Art().shield(0,1,6,8).clear((2,3,4,5)).person(9,6).l([(0,10),(6,10)],1),"Front-line knight shielding an ally")
add("Giữ vững trận tuyến",Art().person(5,4).shield(1,3,3,5).shield(8,3,3,5).l([(0,10),(11,10)],2),"Stable formation between two shields")
add("Xung kích khiên",Art().shield(6,1,5,8).clear((8,3,9,5)).arrow(0,2,6,2,1).arrow(0,6,6,6,2).arrow(0,10,8,10,1),"Shield charges forward on three trails")
add("Che đồng đội",Art().shield(3,0,5,5).person(5,7).person(10,7).a((0,2,11,11),190,350),"Shield canopy directly above teammates")
add("Trấn thủ thành trì",Art().p([(0,11),(0,3),(2,1),(4,3),(7,3),(9,1),(11,3),(11,11)]).clear((2,5,9,9)).shield(4,5,3,5),"Fortified keep with central defending shield")
# 31 Kẻ mang ấn Hội
add("Ấn màn đêm",Art().e((2,0,11,9),True).clear((6,0,11,5)).starpath(3,7,3).dot(10,11),"Dark crescent laid over weakening seal")
add("Khế ấn máu",Art().drop(5,5,4).clear((4,3,6,5)).l([(2,8),(8,8)]).l([(1,10),(9,10)]),"Marked blood drop anchored to oath")
add("Kéo bóng người",Art().person(8,5).p([(0,2),(4,3),(4,9),(0,11)]).arrow(7,7,2,7,2),"Shadow of a person dragged toward dark funnel")
add("Thôn phệ ấn",Art().spiral(5,5,5).p([(5,2),(8,5),(5,8),(2,5)]).clear((4,4,5,5)).dot(10,1),"Devouring vortex wraps contract rune")
add("Vết cắt nhật thực",Art().e((0,0,11,11),True).clear((2,2,9,9)).blade(0,11,10,1,2).star(8,3,1),"Eclipse disc split by a sacrificial blade")

# Separate G weapon-power artwork. Existing non-staff legacy G silhouettes
# remain byte-identical; these 13 new powers + five redesigned staff spells
# reflect the approved family mechanics without relying on family-ID bits.
weapons=[]
def weapon(fid,name,image,meaning): weapons.append((fid,name,image.result(),meaning))
weapon(3,"Lưu Quang Phá Giáp",Art().blade(1,10,10,1,2).p([(7,1),(11,1),(11,7),(9,7)]).cut([(9,1),(8,4),(10,6)],1).star(2,2,1),"Narrow luminous sword opens a crack in armor")
weapon(4,"Thiên Thạch Chấn",Art().l([(2,1),(8,7)],2).p([(0,0),(5,0),(7,2),(4,5),(0,2)]).a((0,6,11,11),180,360,2).l([(2,9),(5,7),(8,10)],1),"Meteor hammer strikes ground, sending a shock ring")
weapon(6,"Dạ Khúc Đoạt Hồn",Art().l([(3,11),(8,1)],2).p([(4,0),(11,0),(11,3),(8,4),(6,2)]).drop(2,4,1).arrow(2,6,5,9),"Scythe harvests a spirit into its sweeping blade")
weapon(8,"Băng Liên Tuyệt Vực",Art().p([(5,0),(7,3),(10,1),(9,6),(11,8),(7,8),(5,11),(3,8),(0,8),(2,5),(1,1),(4,3)]).snow(5,5,2).clear((4,4,4,4)),"Ice lotus forms enclosing frost field")
weapon(9,"Huyết Nguyệt Hấp Linh",Art().e((1,0,11,10),True).clear((4,0,11,6)).drop(8,8,2).arrow(1,9,5,5),"Blood moon and draining droplet")
weapon(10,"Kiếm Ý Điểm Tâm",Art().target(8,3,3).blade(0,11,8,3,2).dot(10,10),"Single precise sword strike at center point")
weapon(11,"Trọng Kích Phá Vệ",Art().l([(0,10),(7,3)],3).p([(3,1),(10,0),(11,3),(8,6),(4,5)]).p([(6,8),(11,6),(9,11)]).cut([(9,8),(8,10)],1),"Heavy axe cleaves a broken shield fragment")
weapon(18,"Liên Tiễn Xuyên Phong",Art().arrow(0,3,10,3,2).arrow(1,8,11,8,2).l([(0,0),(3,1),(5,0)]).l([(1,11),(4,10),(6,11)]),"Two penetrating arrows fly through wind streams")
weapon(19,"Tinh Môn Phá Giới",Art().p([(5,0),(10,4),(5,9),(0,4)]).clear((3,3,7,5)).arrow(0,11,11,0,1).star(10,9,1),"Astral gate splits into an outgoing piercing ray")
weapon(27,"Bạch Phong Hoàn Trảm",Art().a((0,0,11,10),160,352,3).a((1,1,10,9),12,130,1).blade(0,10,6,6,1),"Fast white wind crescent slash")
weapon(28,"Phá Sơn Tuyệt Phủ",Art().l([(1,10),(8,2)],2).p([(4,0),(11,0),(11,6),(8,7),(6,4)]).p([(3,11),(8,7),(11,11)]).cut([(7,9),(8,11)],1),"Great axe shatters a mountain")
weapon(30,"Liên Hoa Vũ",Art().p([(5,0),(7,3),(5,6),(3,3)]).p([(0,6),(2,3),(5,6),(3,10),(1,9)]).p([(10,6),(8,3),(5,6),(7,10),(9,9)]).blade(4,11,10,1,1),"Three lotus petals around a dancing blade")
weapon(31,"Song Nguyệt Toàn Luân",Art().p([(0,1),(6,0),(4,2),(3,5),(5,8),(2,7),(0,5)]).p([(11,10),(5,11),(7,9),(8,6),(6,3),(9,4),(11,6)]).e((4,4,7,7)),"Two opposing crescent blades spinning around center")
weapon(35,"Tuyết Linh Hàn Tiễn",Art().arrow(0,10,10,1,2).snow(8,7,3).snow(2,2,2),"Frost arrow and two spreading ice crystals")
weapon(37,"U Minh Liệp Sát",Art().a((0,0,8,11),-90,90,2).arrow(1,5,11,5,1).heart(8,8).cut([(6,8),(9,9)],1),"Dark bow hunts low-health heart")
weapon(39,"Tinh Hà Phá Mạch",Art().blade(0,11,11,0,2).star(3,2,2).star(7,7,2).l([(1,7),(4,4)],1),"Galaxy blade pierces two astral marks")
weapon(40,"Phượng Viêm Thiên Hỏa",Art().p([(0,1),(3,3),(5,5),(8,3),(11,1),(10,7),(7,8),(6,11),(5,8),(2,9),(1,6)]).flame(6,5,2).cut([(1,3),(3,5)],1).cut([(9,5),(10,3)],1),"Phoenix wings spread a central inferno")
weapon(41,"Lôi Vực Thiên Dẫn",Art().bolt(5,5).l([(0,1),(2,3),(4,2),(6,5)],2).l([(6,5),(9,3),(11,4)],1).l([(6,6),(9,9),(11,10)],1).dot(0,10),"Forked lightning leads three chained branches")

root=Path(__file__).resolve().parents[2]
def canonical_names():
    # PactJobSkills source order Journey 24..31 then base/evolved 0..23.
    text=(root/'v2/hud/PactJobSkills.java').read_text()
    kits={}
    for line in text.splitlines():
        m=re.search(r'k\((\d+),"[^"]+",m\(',line)
        if m:kits[int(m.group(1))]=re.findall(r'm\("([^"]+)",',line)
    return [(k,s,n) for k in range(32) for s,n in enumerate(kits[k])]

def masks(im):
    pix=im.load()
    return tuple(sum((1<<(11-x)) for x in range(N) if pix[x,y]) for y in range(N))

def accents(im):
    pix=im.load()
    return tuple(sum((1<<(11-x)) for x in range(N) if pix[x,y]==2) for y in range(N))

def distance(a,b): return sum((x^y).bit_count() for x,y in zip(a,b))

def write():
    names=canonical_names()
    assert len(icons)==len(names)==160
    for (name,im,_),(kit,slot,n) in zip(icons,names):
        assert name==n,(kit,slot,name,n)
        assert im.getbbox(),name
        assert sum(v.bit_count() for v in masks(im))>=25 and sum(v.bit_count() for v in accents(im))>=2,name
    pairs=sorted((distance(masks(a[1]),masks(b[1])),i,j) for i,a in enumerate(icons) for j,b in enumerate(icons) if i<j)
    print('Closest pairs',[(d,icons[i][0],icons[j][0]) for d,i,j in pairs[:10]])
    assert pairs[0][0]>=20,'inadequately distinct silhouette'
    core=min(sum(((a^b)&0x7fe).bit_count() for a,b in zip(masks(icons[i][1])[1:11],masks(icons[j][1])[1:11])) for i in range(160) for j in range(i+1,160))
    assert core>=12,'overly similar interior silhouette'
    assert len(weapons)==18 and len(set(fid for fid,_,_,_ in weapons))==18
    assert min(distance(masks(a[2]),masks(b[2])) for i,a in enumerate(weapons) for b in weapons[i+1:])>=20
    p=root/'v2/hud038/src/SkillGlyphArt045.java'
    lines=['package vn.isekai;','/** Generated by v2/professionicons045/design.py. Authored silhouettes, no ID bits. */','final class SkillGlyphArt045 {',' private SkillGlyphArt045(){}',' static final String[] DATA={']
    for k,(name,im,meaning) in enumerate(icons):
        shape=''.join(f'{v:03x}' for v in masks(im));hi=''.join(f'{v:03x}' for v in accents(im))
        lines.append(f'  "{shape}{hi}", // {k//5}:{k%5} {name}: {meaning}')
    lines += [' };',' static final String[] NAMES={']
    lines += [f'  "{name}",' for name,_,_ in icons]
    lines += [' };',' static final int[] WEAPON_IDS={'+','.join(str(fid) for fid,_,_,_ in weapons)+'};',
             ' static final String[] WEAPON_DATA={']
    for fid,name,im,meaning in weapons:
        shape=''.join(f'{v:03x}' for v in masks(im));hi=''.join(f'{v:03x}' for v in accents(im))
        lines.append(f'  "{shape}{hi}", // {fid} {name}: {meaning}')
    lines += [' };',' static int[] mask(int id,boolean highlight){','  return decode(DATA[id],highlight);',' }',' static int[] weaponMask(int family,boolean highlight){','  int at=java.util.Arrays.binarySearch(WEAPON_IDS,family);return at<0?null:decode(WEAPON_DATA[at],highlight);',' }',' private static int[] decode(String data,boolean highlight){','  int[] out=new int[12];int offset=highlight?36:0;','  for(int y=0;y<12;y++)out[y]=Integer.parseInt(data.substring(offset+y*3,offset+y*3+3),16);return out;',' }','}']
    p.write_text('\n'.join(lines)+'\n')
    print(f'Generated {p.name}: {len(icons)} icons, nearest shape distance {pairs[0][0]} pixels')

def preview(out):
    sheet=Image.new('RGB',(5*72+150,32*42+32),(11,25,46));draw=ImageDraw.Draw(sheet)
    for i,(name,im,meaning) in enumerate(icons):
        row=i//5;col=i%5;x=145+72*col;y=24+42*row
        # Show the actual 12px silhouette enlarged, not a synthetic concept.
        tile=Image.new('RGB',(N,N),(13,31,51));px=tile.load();art=im.load()
        tones=[(158,225,249),(108,238,207),(194,176,255),(255,184,118),(255,220,121)]
        tint=tones[col];accent=tuple((v+255)//2 for v in tint)
        for yy in range(N):
            for xx in range(N):
                if art[xx,yy]:px[xx,yy]=accent if art[xx,yy]==2 else tint
        sheet.paste(tile.resize((36,36),Image.Resampling.NEAREST),(x,y))
        draw.text((x+38,y+13),str(col+1),fill=(220,225,235))
        if col==0:draw.text((5,y+13),f'{row:02d}',fill=(255,220,121))
    sheet.save(out)
if __name__=='__main__':
    write()
    if len(sys.argv)>1:preview(sys.argv[1])
