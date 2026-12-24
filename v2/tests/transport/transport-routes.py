from pathlib import Path
p=Path(__file__).resolve().parents[2]/'hud'
shop=(p/'PactAppraisalScreen.java').read_text()
keys=(p/'PactKeys.java').read_text()
atlas=(p/'PactAtlas.java').read_text()
wire=(p/'PactWire.java').read_text()
assert 'PactWire.requestUi' in shop, 'modern shop currently uses vanilla command spam counter'
assert 'con.m_246623_("khue "+cmd)' not in shop
assert 'con.m_246623_("khue appraisal abandon' not in shop
assert 'PactWire.requestSkill' in keys
assert 'mc.m_91403_().m_246623_("khue "+actions[i]);' not in keys.split('if(i>=6&&i<=10)')[1].split('}else if(i==3)')[0]
assert 'PactWire.requestAtlas' in atlas
assert 'c.m_246623_("khue atlas ' not in atlas
assert 'registerMessage(13,PactUiInput.Request.class' in wire
assert '"205"::equals' in wire
assert 'Optional.of(NetworkDirection.PLAY_TO_SERVER)' in wire
assert 'uiCurrent(p,connection)' in wire and 'm_11259_(p.m_20148_())==p' in wire
assert 'computeIfAbsent(connection' in wire
print('UI TYPED ROUTES PASS LEGACY MANUAL COMMANDS UNCHANGED')
