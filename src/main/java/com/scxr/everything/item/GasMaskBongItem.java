package com.scxr.everything.item;

import com.scxr.everything.client.GasMaskClient;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Gas Mask Bong: goes in the helmet slot, and you hold a key to puff, so both hands stay free. Burns the same fuel and does
 * the same as the Void Bubbler. The puffing is in GasMaskEvents. Not an ArmorItem, so the game draws its 3D model on the head.
 */
public class GasMaskBongItem extends Item implements Equipable {
    private static final String LIT = "lit";

    public GasMaskBongItem(Properties props) { super(props); }

    /** The mask on this entity's head, or an empty stack. */
    public static ItemStack worn(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        return head.getItem() instanceof GasMaskBongItem ? head : ItemStack.EMPTY;
    }

    /** Stored on the item so that everyone sees it glow. */
    public static boolean isLit(ItemStack stack) { return stack.getTag() != null && stack.getTag().getBoolean(LIT); }

    public static void setLit(ItemStack stack, boolean lit) {
        if (lit) stack.getOrCreateTag().putBoolean(LIT, true); else stack.removeTagKey(LIT);
    }

    @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.HEAD; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) { return swapWithEquipmentSlot(this, level, player, hand); }

    /** Taken off in the middle of a puff: goes out. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && isLit(stack) && entity instanceof LivingEntity living && worn(living) != stack) setLit(stack, false);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) { consumer.accept(GasMaskClient.EXTENSIONS); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scxrs_everything.gas_mask_bong.1", Component.keybind("key.scxrs_everything.mask_puff").withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.LIGHT_PURPLE));
        for (int i = 2; i <= 3; i++) tooltip.add(Component.translatable("tooltip.scxrs_everything.gas_mask_bong." + i).withStyle(i == 3 ? ChatFormatting.DARK_GRAY : ChatFormatting.LIGHT_PURPLE));
    }
}
