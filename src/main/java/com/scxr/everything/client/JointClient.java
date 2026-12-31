package com.scxr.everything.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public final class JointClient {
    private JointClient() {}

    /** Third person: the hand comes up right under the mouth. The lit models are placed to match this arm. */
    private static final HumanoidModel.ArmPose SMOKING = HumanoidModel.ArmPose.create("SCXR_SMOKING", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        part.xRot = Mth.clamp(model.head.xRot, -1.2F, 1.2F) - 1.72F;
        part.yRot = model.head.yRot + (right ? -Mth.PI : Mth.PI) / 6.0F;
        part.zRot = 0.0F;
    });

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return entity.isUsingItem() && entity.getUsedItemHand() == hand ? SMOKING : null;
        }

        /** First person: the filter goes to your mouth and it points off to the side a bit, so you can see the glowing end. */
        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
            InteractionHand hand = player.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            if (!player.isUsingItem() || player.getUsedItemHand() != hand || player.getUseItemRemainingTicks() <= 0) return false;
            float left = player.getUseItemRemainingTicks() - partialTick + 1.0F, used = stack.getUseDuration() - left;
            float up = Mth.clamp(Math.min(used / 7.0F, left / 5.0F), 0.0F, 1.0F);
            up = up * up * (3.0F - 2.0F * up);
            float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            // where the filter sits relative to the hand, and how the model is turned there (its first person display settings)
            float mx = side * 0.077F, my = 0.1919F, mz = 0.1291F;
            Quaternionf turn = new Quaternionf().rotateY(side * 50.0F * Mth.DEG_TO_RAD).rotateX((7.0F + Mth.sin(used * 0.5F)) * Mth.DEG_TO_RAD)
                    .rotateY(side * -20.0F * Mth.DEG_TO_RAD).rotateX(-25.0F * Mth.DEG_TO_RAD);
            pose.translate(Mth.lerp(up, side * 0.56F + mx, side * 0.14F), Mth.lerp(up, -0.52F + equipProcess * -0.6F + my, -0.20F), Mth.lerp(up, -0.72F + mz, -0.38F));
            pose.mulPose(new Quaternionf().slerp(turn, up));
            pose.translate(-mx, -my, -mz);
            return true;
        }
    };

    /** burn: how much is gone (shorter models). lit: being smoked right now (glowing end). */
    static void registerProperties() {
        ItemProperties.register(ModItems.VOID_JOINT.get(), new ResourceLocation(ScxrsEverything.MODID, "burn"),
                (stack, level, entity, seed) -> (float) stack.getDamageValue() / stack.getMaxDamage());
        ItemProperties.register(ModItems.VOID_JOINT.get(), new ResourceLocation(ScxrsEverything.MODID, "lit"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }
}
