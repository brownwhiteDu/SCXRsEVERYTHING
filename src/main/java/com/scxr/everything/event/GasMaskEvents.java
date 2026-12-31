package com.scxr.everything.event;

import com.scxr.everything.ScxrsEverything;
import com.scxr.everything.item.GasMaskBongItem;
import com.scxr.everything.item.VoidBubblerItem;
import com.scxr.everything.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/** Puffing on the Gas Mask Bong: the client only says when the key goes down and up, everything else is decided here. */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public class GasMaskEvents {
    /** Players who are drawing right now, and for how many ticks. */
    private static final Map<ServerPlayer, Integer> DRAWING = new WeakHashMap<>();

    public static void setPuffing(ServerPlayer player, boolean puffing) {
        if (!puffing) { DRAWING.remove(player); return; }
        ItemStack mask = GasMaskBongItem.worn(player);
        if (mask.isEmpty() || !player.isAlive() || player.isSpectator() || player.isUnderWater() || player.getCooldowns().isOnCooldown(mask.getItem()) || DRAWING.containsKey(player)) return;
        if (!VoidBubblerItem.hasFuel(player)) return;
        DRAWING.put(player, 0);
        player.serverLevel().playSound(null, player.blockPosition(), ModSounds.BUBBLER_LIGHT.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ItemStack mask = GasMaskBongItem.worn(player);
        Integer drawn = DRAWING.get(player);
        if (drawn != null && (mask.isEmpty() || player.isUnderWater() || !player.isAlive())) {
            DRAWING.remove(player);
            drawn = null;
        }
        if (mask.isEmpty()) return;
        if (GasMaskBongItem.isLit(mask) != (drawn != null)) GasMaskBongItem.setLit(mask, drawn != null);
        if (drawn == null) return;
        ServerLevel level = player.serverLevel();
        VoidBubblerItem.drawSound(level, player, drawn);
        if (drawn % 5 == 0) {
            // from the bowl, which hangs in front of the chest and follows the head
            Vec3 look = player.getLookAngle(), up = player.getUpVector(1.0F);
            Vec3 bowl = player.getEyePosition().add(look.scale(0.92)).add(up.scale(-0.38));
            level.sendParticles(ParticleTypes.SMOKE, bowl.x, bowl.y, bowl.z, 1, 0.02, 0.01, 0.02, 0.002);
        }
        if (drawn + 1 < VoidBubblerItem.DRAW_TICKS) { DRAWING.put(player, drawn + 1); return; }
        DRAWING.remove(player);
        VoidBubblerItem.smoke(level, player, mask.getItem());
    }
}
