package com.scxr.everything.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Static Staff: right-click fires a piercing lightning beam, sneak + right-click calls down a real storm bolt. */
public class StaticStaffItem extends Item {
    public StaticStaffItem(Properties props) {
        super(props);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(com.scxr.everything.registry.ModItems.SCXRITY_GEM.get());
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel sl) {
            Vec3 start = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            boolean storm = player.isShiftKeyDown();
            double range = storm ? 48.0 : 28.0;
            Vec3 end = start.add(look.scale(range));
            BlockHitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (block.getType() != HitResult.Type.MISS) {
                end = block.getLocation();
            }
            if (storm) {
                BlockPos target = block.getType() == HitResult.Type.MISS ? BlockPos.containing(end) : block.getBlockPos().above();
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
                if (bolt != null) {
                    bolt.moveTo(Vec3.atBottomCenterOf(target));
                    if (player instanceof ServerPlayer sp) bolt.setCause(sp);
                    sl.addFreshEntity(bolt);
                }
                stack.hurtAndBreak(12, player, p -> p.broadcastBreakEvent(hand));
                player.getCooldowns().addCooldown(this, 160);
            } else {
                AABB box = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
                EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, end, box,
                        e -> !e.isSpectator() && e.isPickable() && e != player);
                if (entityHit != null) {
                    end = entityHit.getLocation();
                    if (entityHit.getEntity() instanceof LivingEntity target) {
                        target.hurt(sl.damageSources().indirectMagic(player, player), 9.0F);
                        ShockUtil.chain(sl, player, target, 4, 7.0, 6.0F);
                    }
                }
                ShockUtil.arc(sl, start.add(look.scale(0.8)).add(0, -0.25, 0), end);
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5F, 2.0F);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                player.getCooldowns().addCooldown(this, 25);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.static_staff.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.scxrs_everything.static_staff.2").withStyle(ChatFormatting.AQUA));
    }
}
