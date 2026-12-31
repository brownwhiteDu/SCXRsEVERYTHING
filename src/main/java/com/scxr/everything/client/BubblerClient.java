package com.scxr.everything.client;

import com.scxr.everything.ScxrsEverything;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.scxr.everything.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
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

public final class BubblerClient {
    private BubblerClient() {}

    /** Other players see it held up to the mouth while you draw. */
    public static final IClientItemExtensions EXTENSIONS = new Pipe(-0.08F, 0.11F, 0.63F, -0.03F), STORM_WYRM = new Pipe(-0.046F, 0.141F, 0.561F, 0.039F);

    /** The numbers are where the mouthpiece sits relative to the right and left hand (follows from the model's first person display settings). */
    private record Pipe(float mxRight, float mxLeft, float my, float mz) implements IClientItemExtensions {
        @Nullable
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return entity.isUsingItem() && entity.getUsedItemHand() == hand ? HumanoidModel.ArmPose.TOOT_HORN : null;
        }

        /** First person: brings the mouthpiece to your mouth and tips the pipe away from you, so you look down over the glowing bowl. */
        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
            InteractionHand hand = player.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            if (!player.isUsingItem() || player.getUsedItemHand() != hand || player.getUseItemRemainingTicks() <= 0) return false;
            float left = player.getUseItemRemainingTicks() - partialTick + 1.0F, used = stack.getUseDuration() - left;
            float up = Mth.clamp(Math.min(used / 9.0F, left / 6.0F), 0.0F, 1.0F);
            up = up * up * (3.0F - 2.0F * up);
            boolean right = arm == HumanoidArm.RIGHT;
            float mx = right ? mxRight : mxLeft;
            // slowly tips further while you draw, with a slight tremble from the bubbling
            float tip = 60.0F + 8.0F * Mth.clamp(used / stack.getUseDuration(), 0.0F, 1.0F) + Mth.sin(used * 2.4F) * 0.5F;
            pose.translate(Mth.lerp(up, (right ? 0.56F : -0.56F) + mx, 0.0F), Mth.lerp(up, -0.52F + equipProcess * -0.6F + my, -0.19F), Mth.lerp(up, -0.72F + mz, -0.30F));
            pose.mulPose(Axis.XP.rotationDegrees(tip * up));
            pose.mulPose(Axis.YP.rotationDegrees(-25.0F * up));
            pose.translate(-mx, -my, -mz);
            return true;
        }
    }

    /** Switches to the lit model (glowing bowl, bubbling water) while in use. */
    static void registerProperty() {
        for (net.minecraft.world.item.Item item : new net.minecraft.world.item.Item[]{ModItems.VOID_BUBBLER.get(), ModItems.BLOOD_BUBBLER.get(), ModItems.STORM_WYRM_BONG.get()}) ItemProperties.register(item, new ResourceLocation(ScxrsEverything.MODID, "lit"),
                (stack, level, entity, seed) -> (entity instanceof com.scxr.everything.entity.LordScxrEntity ? com.scxr.everything.client.render.LordScxrRenderer.bubblerLit : entity != null && entity.isUsingItem() && entity.getUseItem() == stack) ? 1.0F : 0.0F);
    }
}
