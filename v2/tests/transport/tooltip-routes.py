from pathlib import Path
p=Path(__file__).resolve().parents[2]/'hud'
s=(p/'PactAppraisalScreen.java').read_text()
assert 'hoverSummary(' in s, 'compact tooltip can cover footer and clip at top'
body=s.split('List<String> detailLines(')[1].split('void details(')[0]
assert body.index('Thông tin món đang xem')<body.index('for(int slot:frame.selected())'), 'focused item is below batch'
assert 'pose.m_85837_(0,0,400)' in s, 'hover layer must be above native 3D item z-depth'
assert 'RenderTooltipEvent.GatherComponents' in (p/'PactGearClient.java').read_text()
print('TOOLTIP ROUTES PASS FOCUS FIRST AND SCOPED NATIVE DISPLAY BOUNDS')
