package com.scxr.everything.block;

import com.scxr.everything.registry.ModBlocks;
import com.scxr.everything.registry.ModDimensions;
import com.scxr.everything.world.ScxrTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ScxrPortalBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    protected static final VoxelShape X_SHAPE = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    protected static final VoxelShape Z_SHAPE = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public ScxrPortalBlock() {
        super(BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(-1.0F, 3600000.0F)
                .sound(SoundType.GLASS).lightLevel(s -> 12).noLootTable().pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_SHAPE : X_SHAPE;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        if (rot == Rotation.COUNTERCLOCKWISE_90 || rot == Rotation.CLOCKWISE_90) {
            return state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
        }
        return state;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction.Axis own = state.getValue(AXIS);
        boolean inPlane = dir.getAxis() == own || dir.getAxis() == Direction.Axis.Y;
        if (inPlane && !neighbor.is(this) && !neighbor.is(ModBlocks.SCXRITE_FRAME.get())) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel sl) handleInside(sl, pos, entity);
    }

    /** Charges and triggers the teleport. Safe to call from several places; it only counts once per game tick. */
    public static void handleInside(ServerLevel sl, BlockPos pos, Entity entity) {
        if (entity.isPassenger() || entity.isVehicle() || !entity.canChangeDimensions()) return;
        if (entity.isOnPortalCooldown()) {
            entity.setPortalCooldown();
            return;
        }
        CompoundTag data = entity.getPersistentData();
        long now = sl.getGameTime();
        long last = data.getLong("scxr_portal_last");
        if (last == now) return;
        // time spent continuously inside the portal (gaps of a few ticks are tolerated: resting items only tick every 4 ticks)
        long start = (now - last <= 6) ? data.getLong("scxr_portal_start") : now;
        data.putLong("scxr_portal_last", now);
        data.putLong("scxr_portal_start", start);
        int ticks = (int) (now - start) + 1;

        int needed;
        if (entity instanceof Player player) {
            needed = player.getAbilities().instabuild ? 1 : 60;
            if (ticks % 10 == 0 && ticks < needed) {
                player.displayClientMessage(Component.translatable("message.scxrs_everything.portal_charging", ticks * 100 / needed), true);
            }
        } else {
            needed = 15;
        }
        if (ticks < needed) return;

        data.putLong("scxr_portal_start", now + 1000000L);
        var key = sl.dimension() == ModDimensions.SCXR_REALM ? Level.OVERWORLD : ModDimensions.SCXR_REALM;
        ServerLevel dest = sl.getServer().getLevel(key);
        if (dest == null) return;
        entity.setPortalCooldown();
        sl.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.7F, 1.4F);
        entity.changeDimension(dest, new ScxrTeleporter());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(), 0, 0.02, 0);
        }
        if (random.nextInt(80) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_RESONATE,
                    SoundSource.BLOCKS, 0.6F, random.nextFloat() * 0.4F + 0.8F, false);
        }
    }
}
