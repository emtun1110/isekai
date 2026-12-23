package net.minecraft.world.item;
/** Isolated headless render identity fixture. Runtime packet test separately uses real Forge stacks. */
public final class ItemStack {
 public static final ItemStack f_41583_=new ItemStack(-1,0);
 public final int identity,count;
 public ItemStack(int identity,int count){this.identity=identity;this.count=count;}
 public boolean m_41619_(){return count==0;}
 public int m_41613_(){return count;}
 public net.minecraft.network.chat.Component m_41786_(){return net.minecraft.network.chat.Component.m_237113_("Món thử "+identity);}
}
