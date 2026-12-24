package vn.isekai;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Physical, owner-bound token. Holding forged NBT never creates an entitlement. */
@Mod.EventBusSubscriber(modid="isekai",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class TreasureToken extends Item {
 static final ResourceLocation KEY=new ResourceLocation("isekai","treasure_chest");
 static final String ID="ikTreasureId",OWNER="ikTreasureOwner";
 TreasureToken(){super(new Item.Properties().m_41487_(1).setNoRepair());}
 @SubscribeEvent public static void register(RegisterEvent event){
  event.register(ForgeRegistries.Keys.ITEMS,h->h.register(KEY,new TreasureToken()));
 }
 static boolean is(ItemStack x){return x!=null&&!x.m_41619_()&&x.m_41720_() instanceof TreasureToken;}
 static UUID id(ItemStack x,UUID owner){
  if(!is(x)||x.m_41613_()!=1||x.m_41783_()==null)return null;
  var t=x.m_41783_();
  if(!t.m_128403_(ID)||!t.m_128403_(OWNER)||!owner.equals(t.m_128342_(OWNER)))return null;
  return t.m_128342_(ID);
 }
 static ItemStack make(UUID owner,UUID id,TreasureConfig.Definition definition){
  Item item=ForgeRegistries.ITEMS.getValue(KEY);if(!(item instanceof TreasureToken))throw new IllegalArgumentException("Rương chưa đăng ký");
  var x=new ItemStack(item);
  x.m_41784_().m_128362_(ID,id);x.m_41784_().m_128362_(OWNER,owner);
  x.m_41784_().m_128405_("ikTreasureGrade",definition.fixed());x.m_41784_().m_128405_("CustomModelData",definition.fixed()+1);
  x.m_41784_().m_128359_("ikTreasureKind",definition.key());
  x.m_41714_(Component.m_237113_("Rương Báu "+(definition.fixed()==0?"Bí Ẩn":"• "+TreasureConfig.ROMAN.get(definition.fixed()-1))));
  return x;
 }
 @Override public InteractionResultHolder<ItemStack> m_7203_(Level level,Player player,InteractionHand hand){
  ItemStack x=player.m_21120_(hand);
  if(player instanceof ServerPlayer p)PactTreasure.rightClick(p,x);
  return InteractionResultHolder.m_19090_(x);
 }
}
