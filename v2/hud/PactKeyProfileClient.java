package vn.isekai;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyModifier;
import vn.isekai.mixin.PactKeyDefaultAccessor;

/** Client adapter kept outside mixin classes so ordinary Java helpers are used. */
public final class PactKeyProfileClient {
 public static void install(KeyMapping[] keys){
  if(keys==null)return;
  PactKeyProfile.applyDefaults(Arrays.stream(keys).filter(java.util.Objects::nonNull)
    .map(Entry::new).toList());
 }
 private record Entry(KeyMapping key) implements PactKeyProfile.Binding{
  public String id(){return key.m_90860_();}
  public boolean usesCurrentDefault(){return key.m_90864_();}
  public void setResetDefault(String value){
   var accessor=(PactKeyDefaultAccessor)(Object)key;
   accessor.isekai$profileDefaultKey(InputConstants.m_84851_(value));
   accessor.isekai$profileDefaultModifier(KeyModifier.NONE);
  }
  public void setCurrent(String value){key.setKeyModifierAndCode(KeyModifier.NONE,InputConstants.m_84851_(value));}
 }
 private PactKeyProfileClient(){}
}
