package vn.isekai;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Client-only visual hand attachment for our held custom cube meshes.
 * The vanilla native pose and the actual selected model's display transform
 * have already been established; render the player's real skin/sleeve on the
 * mesh's hand anchor. This does not cancel or replace vanilla item rendering,
 * input, use state, or native unselected/custom/banner models.
 */
public final class PactHeldGripClient {
    private PactHeldGripClient() {}
    private static final boolean QA=Boolean.getBoolean("isekai.shieldqa");
    static int renderedForQA,pullsForQA;

    private record Selected(String group,int design) {}
    /** Resolve the actual baked model, not just the requested preview. If
     * that variant is absent and the model client falls back to legacy,
     * use the original family grip/nock below. */
    private static Selected actualCelestial(ItemStack stack,BakedModel model) {
        String group;int design,grade;
        if(PactGearModelClient.designated(stack)){
            if(PactGearIdentity.tower(stack)<=0)return null;
            var preview=CelestialForge.preview(stack);
            if(preview.isEmpty())return null;
            var key=preview.get();group=key.group();grade=key.tier();
            design=CelestialForge.DESIGNS.indexOf(key.design());
        }else{
            String id=PactGearIdentity.key(stack);group=CelestialForge.category(id);
            int style=CelestialWardrobe.style(id);if(style<0)return null;
            design=style/12;grade=style%12+1;
        }
        if(design<0||design>=24)return null;
        int draws=switch(group){case "bow"->4;case "crossbow"->5;case "shield","trident"->2;default->1;};
        for(int d=0;d<draws;d++){
            var loc=new ResourceLocation("isekai","item/celestial/"+group+"/"+design+"_"+grade+"_"+d);
            if(PactGearModelClient.models.get(loc)==model)return new Selected(group,design);
        }
        return null;
    }
    static Vector3f grip(ItemStack stack,Selected selected) {
        int f=PactGearAffixes.family(stack);
        String k=selected==null?"":selected.group();
        float x=8, y=3,z=8;
        switch(k) {
            case "bow" -> { x=6; y=8; }
            case "crossbow" -> y=3;
            case "staff","battlestaff","wand" -> y=5.5f;
            case "spear","halberd","glaive" -> y=4.21f;
            case "axe","sickle" -> x=6;
            case "scythe","warglaive" -> {x=6.2f;y=3.2f;}
            case "twinblade","chakram" -> y=8;
            case "claws","gauntlet" -> y=6.36f;
            case "launcher" -> y=4.14f;
            case "shredder","skillet" -> y=3.6f;
            case "shield" -> {y=8;z=6.2f;}
        }
        if(k.isEmpty()) {
            switch(f) {
                case 7,18,35,36,37 -> {
                    x=switch(f){case 7->5.7f;case 18->6.1f;case 35->5.5f;case 36->5.2f;default->4.9f;};
                    y=8;
                }
                case 12 -> {y=8;z=6.2f;}
                case 32,34 -> y=8;
                case 6,31 -> {x=6.2f;y=3.2f;}
                case 4,11,20,28 -> {x=7.8f;y=3.1f;}
                case 2 -> {x=7.7f;y=2.8f;}
                case 27 -> x=7.3f;
                case 8,9,19,40,41 -> y=5.5f;
                case 5,29,30 -> y=4.21f;
            }
        }
        return new Vector3f((x-8)/16,(y-8)/16,(z-8)/16);
    }
    static boolean bow(ItemStack stack) {return stack.m_41720_() instanceof BowItem;}
    static Vector3f bowString(Selected selected, int age) {
        int d=PactGearVisualProfile.draw(age);
        // Native JSON: centered nock at x=12.5+.7*draw in legacy
        // or at the corresponding hand-axis nock in Celestial Forge.
        float x=12.5f+d*.7f, z=8.16f;
        if(selected!=null&&selected.group().equals("bow")){
            int design=selected.design();
            x=6+1.22f+.19f*(design%6)+d*1.49f; z=8.22f;
        }
        return new Vector3f((x-8)/16,.05f/16,(z-8)/16);
    }
    private static Vector3f modelAnchor(PoseStack pose, BakedModel model, ItemDisplayContext context, boolean left, Vector3f point) {
        pose.m_85836_();
        try {
            model.m_7442_().m_269404_(context).m_111763_(left,pose);
            return pose.m_85850_().m_252922_().transformPosition(point);
        } finally {pose.m_85849_();}
    }
    // Project an endpoint in the *current native camera transform* back into
    // local hand space, so the arm follows equip, crouch, swing and draw
    // motion and is independent of model scale. Only rotate the arm;
    // skin width/depth are independent of weapon size; the visible
    // forearm reaches the lower viewport edge.
    private static boolean arm(PoseStack pose, MultiBufferSource buffers,int light,AbstractClientPlayer player,
                            PlayerRenderer renderer, boolean left, Vector3f worldHand, Vector3f worldShoulder, float size) {
        var inverse=new Matrix4f(pose.m_85850_().m_252922_()).invert();
        Vector3f hand=inverse.transformPosition(new Vector3f(worldHand));
        Vector3f shoulder=inverse.transformPosition(new Vector3f(worldShoulder));
        Vector3f direction=new Vector3f(hand).sub(shoulder);
        if(!Float.isFinite(direction.lengthSquared())||direction.lengthSquared()<.0001f)return false;
        float reach=Math.min(1.58f,Math.max(size,direction.length()*1.52f));
        direction.normalize();
        // Humanoid arm model has vertical +Y shoulder-to-hand axis.
        var rotation=new Quaternionf().rotationTo(new Vector3f(0,1,0),direction);
        pose.m_85836_();
        try {
            pose.m_252880_(hand.x,hand.y,hand.z);
            pose.m_252781_(rotation);
            pose.m_85841_(size,reach,size);
            // Native player arm cube centre: signed x = ±6 model pixels;
            // wrist centre y≈10.5 pixels. Remove this baked root offset to
            // attach the visible skin/sleeve to the actual item grip.
            pose.m_252880_(left?-6f/16:6f/16,-10.5f/16,0);
            if(left)renderer.m_117813_(pose,buffers,light,player);
            else renderer.m_117770_(pose,buffers,light,player);
            return true;
        } finally {pose.m_85849_();}
    }
    public static void render(ItemStack stack, ItemDisplayContext context, boolean left, PoseStack pose,MultiBufferSource buffers,int light,BakedModel model) {
        if(context!=ItemDisplayContext.FIRST_PERSON_RIGHT_HAND&&context!=ItemDisplayContext.FIRST_PERSON_LEFT_HAND)return;
        var mc=Minecraft.m_91087_();var player=mc.f_91074_;
        if(player==null||player.m_20145_()||stack.m_41619_()||model==null)return;
        // Never affect a resource pack/custom-model item, vanilla bow,
        // model-less arm, spectator, GUI or other actor.
        if(stack!=player.m_21205_()&&stack!=player.m_21206_())return;
        if(PactGearModelClient.model(stack,player)!=model)return;
        int f=PactGearAffixes.family(stack);
        boolean isShield=f==12;
        if(!isShield&&!PactGearCatalog.weapon(f)&&!CelestialWardrobe.EXTRA.contains(CelestialForge.category(PactGearIdentity.key(stack))))return;
        var r=mc.m_91290_().m_114382_(player);
        if(!(r instanceof PlayerRenderer renderer))return;
        boolean drawn=bow(stack)&&player.m_6117_()&&player.m_21211_()==stack;
        float sign=left?-1f:1f;
        var selected=actualCelestial(stack,model);
        var anchor=modelAnchor(pose,model,context,left,grip(stack,selected));
        if(!Float.isFinite(anchor.lengthSquared())||anchor.z>-.12f)return;
        // Primary forearm emerges from the bottom of the view, below the
        // grip. Drawn bows reveal a distinct pull wrist on the string; the
        // native bow renderer hides the other hand while drawing (keeps
        // offhand shield semantics intact). Only our custom model is drawn.
        boolean bow=bow(stack);
        // Keep the proximal arm deeper and narrower than the initial
        // prototype. Near-camera wrists must not dwarf the bow or cover
        // the shield's own ornate silhouette.
        float shoulderX=drawn?.18f:isShield?.66f:bow?.76f:.61f;
        float shoulderZ=isShield?-.57f:bow?-.49f:-.43f;
        var shoulder=new Vector3f(sign*shoulderX,-.99f,shoulderZ);
        float armWidth=isShield?.42f:drawn?.46f:bow?.47f:.58f;
        if(arm(pose,buffers,light,player,renderer,left,anchor,shoulder,armWidth)&&QA)renderedForQA++;
        if(drawn) {
            var pull=modelAnchor(pose,model,context,left,bowString(selected,player.m_21252_()));
            if(Float.isFinite(pull.lengthSquared())&&pull.z<-.12f){
                if(arm(pose,buffers,light,player,renderer,!left,pull,new Vector3f(sign*.80f,-.86f,-.47f),.39f)&&QA)pullsForQA++;
            }
        }
    }
}
