package net.minecraft.world.item;
/** Isolated headless render identity fixture. Runtime packet test separately uses real Forge stacks. */
public final class ItemStack {
 public static final ItemStack f_41583_=new ItemStack(-1,0);
 public final int identity,count;
 public ItemStack(int identity,int count){this.identity=identity;this.count=count;}
 public boolean m_41619_(){return count==0;}
 public int m_41613_(){return count;}
 public int m_41776_(){return 300;}
 public int m_41773_(){return 22;}
 public boolean m_41763_(){return true;}
 public net.minecraft.nbt.CompoundTag m_41783_(){return null;}
 public net.minecraft.network.chat.Component m_41786_(){return net.minecraft.network.chat.Component.m_237113_("Món thử "+identity);}
}
