package com.scxr.everything.world;

import com.scxr.everything.block.ScxrPortalBlock;
import com.scxr.everything.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Frame detection, portal lighting, and finding/creating the exit portal. */
public final class PortalHelper {
    private PortalHelper() {}

    public record Shape(BlockPos bottomLeft, Direction.Axis axis, Direction right, int width, int height) {}

    private static boolean isEmpty(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).isAir();
    }

    private static boolean isFrame(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.SCXRITE_FRAME.get());
    }

    @Nullable
    public static Shape findShape(BlockGetter level, BlockPos start, Direction.Axis axis) {
        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        Direction left = right.getOpposite();
        if (!isEmpty(level, start)) return null;

        BlockPos p = start;
        int guard = 0;
        while (isEmpty(level, p.below()) && guard++ < 22) p = p.below();
        if (!isFrame(level, p.below())) return null;

        int l = 0;
        while (l < 22 && isEmpty(level, p.relative(left, l + 1)) && isFrame(level, p.relative(left, l + 1).below())) l++;
        if (!isFrame(level, p.relative(left, l + 1))) return null;
        int r = 0;
        while (r < 22 && isEmpty(level, p.relative(right, r + 1)) && isFrame(level, p.relative(right, r + 1).below())) r++;
        if (!isFrame(level, p.relative(right, r + 1))) return null;

        int width = l + r + 1;
        if (width < 2 || width > 21) return null;
        BlockPos bl = p.relative(left, l);

        int height = 0;
        for (; height <= 21; height++) {
            BlockPos rowStart = bl.above(height);
            boolean allEmpty = true;
            for (int w = 0; w < width; w++) {
                if (!isEmpty(level, rowStart.relative(right, w))) {
                    allEmpty = false;
                    break;
                }
            }
            if (allEmpty) {
                if (!isFrame(level, rowStart.relative(left, 1)) || !isFrame(level, rowStart.relative(right, width))) return null;
                continue;
            }
            for (int w = 0; w < width; w++) {
                if (!isFrame(level, rowStart.relative(right, w))) return null;
            }
            break;
        }
        if (height < 3 || height > 21) return null;
        return new Shape(bl, axis, right, width, height);
    }

    /** Lights a portal if the position is inside a valid frame. Returns true if one exists (placed on the server only). */
    public static boolean trySpawnPortal(LevelAccessor level, BlockPos pos) {
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            Shape shape = findShape(level, pos, axis);
            if (shape != null) {
                if (!level.isClientSide()) fill(level, shape);
                return true;
            }
        }
        return false;
    }

    private static void fill(LevelAccessor level, Shape s) {
        BlockState portal = ModBlocks.SCXR_PORTAL.get().defaultBlockState().setValue(ScxrPortalBlock.AXIS, s.axis());
        for (int w = 0; w < s.width(); w++) {
            for (int h = 0; h < s.height(); h++) {
                level.setBlock(s.bottomLeft().relative(s.right(), w).above(h), portal, 18);
            }
        }
    }

    // ---------------------------------------------------------------- exit portal

    /** Finds an existing portal near (x,z) in the destination, or builds one, and returns a safe standing position. */
    public static Vec3 findOrCreateExit(ServerLevel dest, double x, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int surface = dest.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        int minY = dest.getMinBuildHeight() + 8;
        int maxY = dest.getMaxBuildHeight() - 12;
        int y0 = Mth.clamp(surface, minY, maxY);

        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int y = Math.max(dest.getMinBuildHeight(), y0 - 16); y <= Math.min(dest.getMaxBuildHeight() - 1, y0 + 24); y++) {
                    m.set(bx + dx, y, bz + dz);
                    if (dest.getBlockState(m).is(ModBlocks.SCXR_PORTAL.get())) {
                        double d = m.distToLowCornerSqr(bx, y0, bz);
                        if (d < bestDist) {
                            bestDist = d;
                            best = m.immutable();
                        }
                    }
                }
            }
        }
        if (best != null) {
            Vec3 stand = standBeside(dest, best);
            if (stand != null) return stand;
        }
        return buildPortal(dest, bx, y0, bz);
    }

    @Nullable
    private static Vec3 standBeside(ServerLevel level, BlockPos portalPos) {
        BlockPos bottom = portalPos;
        while (level.getBlockState(bottom.below()).is(ModBlocks.SCXR_PORTAL.get())) bottom = bottom.below();
        Direction.Axis axis = level.getBlockState(bottom).getValue(ScxrPortalBlock.AXIS);
        Direction side = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
        Vec3 fallback = null;
        for (Direction d : new Direction[]{side, side.getOpposite()}) {
            BlockPos p = bottom.relative(d);
            boolean free = level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                    && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
            boolean ground = !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty();
            if (free && ground) return Vec3.atBottomCenterOf(p);
            if (free && fallback == null) fallback = Vec3.atBottomCenterOf(p);
        }
        if (fallback != null) return fallback;
        return Vec3.atBottomCenterOf(bottom);
    }

    private static Vec3 buildPortal(ServerLevel level, int bx, int y, int bz) {
        var stone = ModBlocks.SCXR_STONE.get().defaultBlockState();
        var frame = ModBlocks.SCXRITE_FRAME.get().defaultBlockState();
        var air = Blocks.AIR.defaultBlockState();
        var portal = ModBlocks.SCXR_PORTAL.get().defaultBlockState().setValue(ScxrPortalBlock.AXIS, Direction.Axis.X);

        for (int x = bx - 2; x <= bx + 3; x++) {
            for (int z = bz - 1; z <= bz + 3; z++) {
                level.setBlock(new BlockPos(x, y - 1, z), stone, 3);
                for (int h = 0; h <= 5; h++) level.setBlock(new BlockPos(x, y + h, z), air, 3);
            }
        }
        for (int h = 0; h < 3; h++) {
            level.setBlock(new BlockPos(bx - 1, y + h, bz), frame, 3);
            level.setBlock(new BlockPos(bx + 2, y + h, bz), frame, 3);
        }
        for (int w = 0; w < 2; w++) {
            level.setBlock(new BlockPos(bx + w, y - 1, bz), frame, 3);
            level.setBlock(new BlockPos(bx + w, y + 3, bz), frame, 3);
        }
        for (int w = 0; w < 2; w++) {
            for (int h = 0; h < 3; h++) level.setBlock(new BlockPos(bx + w, y + h, bz), portal, 18);
        }
        return new Vec3(bx + 1.0, y, bz + 1.5);
    }
}
