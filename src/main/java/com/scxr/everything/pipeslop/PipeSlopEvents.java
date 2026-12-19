package com.scxr.everything.pipeslop;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Watches pipe/cable placement and shows a "Pipe slop" toast when the placed pipe ends up
 * with three or more connections.
 * <p>
 * The connection check is delayed a few ticks because AE2 parts and Modern Dynamics pipe
 * networks settle their connections after placement.
 */
@Mod.EventBusSubscriber(modid = ScxrsEverything.MODID)
public final class PipeSlopEvents {
    private static final int CHECK_DELAY_TICKS = 10;
    private static final List<PendingCheck> PENDING_CHECKS = new ArrayList<>();
    private static final Set<BlockPos> PENDING_POSITIONS = new HashSet<>();

    /** Forge fires this for every successfully placed block or part, including AE2 cable items. */
    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!PipeSlopDetector.isSupportedBlock(event.getPlacedBlock())) {
            return;
        }
        BlockPos pos = event.getPos();
        if (PENDING_POSITIONS.add(pos)) {
            PENDING_CHECKS.add(new PendingCheck(level, player, pos, CHECK_DELAY_TICKS));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING_CHECKS.isEmpty()) {
            return;
        }

        Iterator<PendingCheck> iterator = PENDING_CHECKS.iterator();
        while (iterator.hasNext()) {
            PendingCheck check = iterator.next();
            if (--check.ticksLeft > 0) {
                continue;
            }
            iterator.remove();
            PENDING_POSITIONS.remove(check.pos);
            check.run();
        }
    }

    private static final class PendingCheck {
        private final ServerLevel level;
        private final ServerPlayer player;
        private final BlockPos pos;
        private int ticksLeft;

        private PendingCheck(ServerLevel level, ServerPlayer player, BlockPos pos, int ticksLeft) {
            this.level = level;
            this.player = player;
            this.pos = pos;
            this.ticksLeft = ticksLeft;
        }

        private void run() {
            if (this.player.hasDisconnected() || this.player.isRemoved() || !this.level.isLoaded(this.pos)) {
                return;
            }
            ItemStack icon = PipeSlopDetector.detectSlop(this.level, this.pos);
            if (icon != null) {
                PipeSlopNetwork.sendTo(this.player, ForgeRegistries.ITEMS.getKey(icon.getItem()));
            }
        }
    }
}
