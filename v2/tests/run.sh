set -eu
cd "$(dirname "$0")/../.."
lib=work/run/Server/libraries
jar=output/V2/Isekai-0.3.20.jar
cp="work/champions.jar:$(echo work/run/Server/mods/L_Enders_Cataclysm-*.jar):$(echo work/run/Server/mods/FarmersDelight-*.jar):$(echo work/run/Server/mods/curios-*.jar):$(echo work/run/Server/mods/rpgleveling-*.jar):$(echo work/run/Server/mods/irons_spellbooks-*.jar):$jar:output/V2/classes341:$(echo "$lib"/net/minecraftforge/forge/*/*-server.jar):$(find -L "$lib" -name '*.jar'|paste -sd:)"
rm -rf output/check222
mkdir -p output/check222
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d output/check222 v2/tests/*.java v2/tests/tower/TowerDiversityForgeCheck.java
java -cp "output/check222:$cp" vn.isekai.PactWildBalanceCheck
java -cp "output/check222:$cp" vn.isekai.LegacyHudHintsCheck "$jar"
java -cp "output/check222:$cp" vn.isekai.ConversionMathCheck
java -cp "output/check222:$cp" vn.isekai.TowerLayoutCheck
java -cp "output/check222:$cp" vn.isekai.ChapterLayoutCheck
java -cp "output/check222:$cp" vn.isekai.ChapterRoutesCheck
java -cp "output/check222:$cp" vn.isekai.TowerClockCheck
python3 - <<'PY'
import pathlib,shutil,zipfile
f='output/probe.jar'
shutil.copy('output/V2/Isekai-0.3.20.jar',f)
with zipfile.ZipFile(f,'a') as z:
 for c in [p for g in ('PhaseOneDiskCheck.class','Upgrade222*.class','MobLevelForgeCheck.class','WildRangedForgeCheck*.class','RoundRetryForgeCheck*.class','GearAffixForgeCheck*.class','GearPreservationForgeCheck*.class','GearStationsForgeCheck*.class','GearCraftingForgeCheck*.class','GearCuttingForgeCheck*.class','GearFusionForgeCheck*.class','GearCooldownForgeCheck*.class','GearFreeCastForgeCheck*.class','AppraisalForgeCheck*.class','AppraisalShopForgeCheck*.class','AppraisalRecoveryForgeCheck*.class','AppraisalTypedForgeCheck*.class','DailyShop341Check.class','ConversionForgeCheck*.class','CuttingEconomyForgeCheck*.class','NpcForgeCheck.class','HomeReturnForgeCheck*.class','VanMayTravelForgeCheck*.class','JobSkillsForgeCheck*.class','TowerManaForgeCheck*.class','PartyJobForgeCheck*.class','CareerCombatForgeCheck*.class','MenuReceiptForgeCheck*.class','ShadowUltimateForgeCheck*.class','ShadowDashForgeCheck*.class','ShadowMarkForgeCheck*.class','EquipmentForgeCheck*.class','WorkshopRomanForgeCheck*.class','PingTargetForgeCheck*.class','TowerDiversityForgeCheck*.class','TowerVictoryForgeCheck*.class','TowerIdentity0320ForgeCheck*.class') for p in pathlib.Path('output/check222/vn/isekai').glob(g)]:z.write(c,'vn/isekai/'+c.name)
PY
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.JobSkillsAtlasCheck
java -cp "output/check222:$cp" vn.isekai.PactJobSkillsCheck
java -cp "output/check222:$cp" vn.isekai.PartyJobRulesCheck
java -cp "output/check222:$cp" vn.isekai.BossMotionPlanCheck
java -cp "output/check222:$cp" vn.isekai.BossFxPlanCheck
java -cp "output/check222:$cp" vn.isekai.JobSkillsCooldownCheck
java -cp "output/check222:$cp" vn.isekai.JobSkillsRankCheck
java -cp "output/check222:$cp" vn.isekai.CareerAimCheck
java -cp "output/check222:$cp" vn.isekai.CareerSignatureCheck
java -cp "output/check222:$cp" vn.isekai.CareerBurstCheck
java -cp "output/check222:$cp" vn.isekai.CareerFxPlanCheck
java -cp "output/check222:$cp" vn.isekai.SkillActiveHudCheck
java -cp "output/check222:$cp" vn.isekai.PackKeyProfileCheck
python3 v2/tests/key-profile.py "$jar"
java -cp "output/check222:$cp" vn.isekai.ShadowVeilClockCheck
java -cp "output/check222:$cp" vn.isekai.ShadowMapStateCheck
java -cp "output/check222:$cp" vn.isekai.ShadowUltimateMathCheck
java -cp "output/check222:$cp" vn.isekai.ShadowProbe
java -cp "output/check222:$cp" vn.isekai.ShadowDashPlanCheck
java -cp "output/check222:$cp" vn.isekai.ShadowRecoveryCheck
java -cp "output/check222:$cp" vn.isekai.ShadowStarFxCheck
java -cp "output/check222:$cp" vn.isekai.ShadowAllFxCheck
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.HudCheck output/check222/layout
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.VanMayMenuCheck
python3 v2/tests/van-may-contract.py
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.EquipmentAtlasCheck
bash v2/tests/equipment-detail.sh
mkdir -p output/ui-transport-0320
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/ui-transport-0320 v2/hud/PactUiInput.java v2/hud/PactFxFair.java v2/hud/PactTooltipBounds.java v2/tests/transport/UiInputCheck.java v2/tests/transport/VisualFairnessCheck.java v2/tests/transport/TooltipBoundsCheck.java
java -cp output/ui-transport-0320 vn.isekai.UiInputCheck
java -cp output/ui-transport-0320 vn.isekai.VisualFairnessCheck
java -cp output/ui-transport-0320 vn.isekai.TooltipBoundsCheck
python3 v2/tests/transport/transport-routes.py
python3 v2/tests/transport/visual-routes.py
python3 v2/tests/transport/tooltip-routes.py
mkdir -p output/desk376
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d output/desk376 v2/tests/desk/JourneyCheck.java
java -cp "output/desk376:$cp" vn.isekai.JourneyCheck
mkdir -p output/hub-check
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/hub-check v2/tests/menu/net/minecraft/client/gui/screens/Screen.java v2/tests/menu/net/minecraft/client/Minecraft.java v2/tests/menu/HubFlowCheck.java v2/hud/PactMenuHub.java v2/hud/PactHudKeys.java v2/tests/desk/HudShortcutCheck.java
java -cp output/hub-check vn.isekai.HubFlowCheck
java -cp output/hub-check vn.isekai.HudShortcutCheck

mkdir -p output/maydao-model
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/maydao-model v2/tests/menu/MayaDataCheck.java v2/hud/PactMayaData.java
java -cp output/maydao-model vn.isekai.MayaDataCheck
mkdir -p output/maydao-views
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/maydao-views v2/tests/maydao/net/minecraft/client/gui/*.java v2/tests/maydao/MayaViewsCheck.java v2/hud/PactMayaViews.java v2/hud/PactMayaData.java
java -cp output/maydao-views vn.isekai.MayaViewsCheck

mkdir -p output/tower
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/tower v2/tests/tower/TowerMenuCheck.java v2/hud/PactTowerMenu.java
java -cp output/tower vn.isekai.TowerMenuCheck
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.TowerBoardCheck

mkdir -p output/hotbar
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/hotbar v2/tests/hotbar/SkillPulseCheck.java v2/hud/PactSkillPulse.java
java -cp output/hotbar vn.isekai.SkillPulseCheck
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.SkillHotbarRenderCheck

mkdir -p output/menu-flow
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/menu-flow v2/tests/menuflow/MenuFlowCheck.java v2/tests/menuflow/MenuReceiptCheck.java v2/hud/PactMenuFlow.java v2/hud/PactTravel.java
java -cp output/menu-flow vn.isekai.MenuFlowCheck
java -cp output/menu-flow vn.isekai.MenuReceiptCheck
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.MenuStayScreenCheck

mkdir -p output/npc
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/npc v2/tests/npc/NpcRoutineCheck.java v2/hud/PactNpcRoutine.java
java -cp output/npc vn.isekai.NpcRoutineCheck


mkdir -p output/ping-check
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -d output/ping-check v2/hud/PactPing.java v2/tests/ping/PingCheck.java
java -cp output/ping-check vn.isekai.PingCheck
java -Djava.awt.headless=true -cp "output/check222:$cp" vn.isekai.PingMenuCheck
java -cp "output/check222:$cp" vn.isekai.SkyCampaignCheck
java -cp "output/check222:$cp" vn.isekai.PhaseOneCheck

java -cp "output/check222:$cp" vn.isekai.GearCatalogCheck
java -cp "output/check222:$cp" vn.isekai.GearVisualProfileCheck
java -cp "output/check222:$cp" vn.isekai.GearVfxPlanCheck
java -cp "output/check222:$cp" vn.isekai.GearVfxRobustCheck
java -cp "output/check222:$cp" vn.isekai.GearArmorDetailsCheck
java -cp "output/check222:$cp" vn.isekai.GearDropVisualCheck
java -cp "output/check222:$cp" vn.isekai.GearImpactVisualCheck
java -cp "output/check222:$cp" vn.isekai.GearGuiLodCheck
java -cp "output/check222:$cp" vn.isekai.AppraisalMathCheck
java -cp "output/check222:$cp" vn.isekai.AppraisalLayoutCheck
bash v2/tests/appraisal-screen.sh
