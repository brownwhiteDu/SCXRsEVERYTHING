package com.scxr.everything.pipeslop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * Counts the connections of a placed pipe/cable and decides whether it is "slop".
 * Supported pipe mods: Applied Energistics 2, Pipez and Modern Dynamics.
 */
public final class PipeSlopDetector {
    /** A pipe with this many connected sides (a T junction or a cross) counts as slop. */
    public static final int SLOP_THRESHOLD = 3;

    private static final Set<String> PIPE_NAMESPACES = Set.of("ae2", "pipez", "moderndynamics");
    private static final int ALL_SIDES = 0x3F;

    private PipeSlopDetector() {
    }

    public static boolean isSupportedBlock(BlockState state) {
        return PIPE_NAMESPACES.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()).getNamespace());
    }

    /**
     * Checks the pipe/cable at the given position.
     *
     * @return the item to show in the "Pipe slop" toast, or {@code null} if it is not slop
     */
    @Nullable
    public static ItemStack detectSlop(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());

        int connections = switch (blockId.getNamespace()) {
            case "pipez" -> countDirectionalProperties(state);
            case "moderndynamics" -> countModernDynamicsConnections(level, pos);
            case "ae2" -> countAe2Connections(level, pos);
            default -> 0;
        };

        if (connections < SLOP_THRESHOLD) {
            return null;
        }
        return new ItemStack(getIcon(state, level, pos));
    }

    private static Item getIcon(BlockState state, ServerLevel level, BlockPos pos) {
        if ("ae2".equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()).getNamespace())) {
            Object part = getAe2Cable(level, pos);
            if (part != null) {
                Object partItem = invoke(part, "getPartItem");
                if (partItem instanceof ItemLike itemLike) {
                    return itemLike.asItem();
                }
            }
        }
        return state.getBlock().asItem();
    }

    // ---- Pipez ----

    /** Pipez encodes every connected side as a boolean block state property (north/south/...). */
    private static int countDirectionalProperties(BlockState state) {
        int connections = 0;
        for (Direction direction : Direction.values()) {
            Property<?> property = state.getBlock().getStateDefinition().getProperty(direction.getSerializedName());
            if (property instanceof BooleanProperty bool && state.getValue(bool)) {
                connections++;
            }
        }
        return connections;
    }

    // ---- Modern Dynamics ----

    /**
     * Modern Dynamics keeps its connections in bitmasks on the pipe block entity
     * (bit N = side N). The getters are protected, so they are called reflectively.
     */
    private static int countModernDynamicsConnections(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !isModClass(be.getClass(), "dev.technici4n.moderndynamics")) {
            return 0;
        }

        Object pipe = invoke(be, "getPipeConnections");
        Object inventory = invoke(be, "getInventoryConnections");
        if (pipe instanceof Integer pipeBits && inventory instanceof Integer inventoryBits) {
            return Integer.bitCount((pipeBits | inventoryBits) & ALL_SIDES);
        }

        // Fallback: read the masks from the data that Modern Dynamics syncs to clients.
        Method toClientTag = findMethod(be.getClass(), "toClientTag", CompoundTag.class);
        if (toClientTag != null) {
            try {
                CompoundTag tag = new CompoundTag();
                toClientTag.invoke(be, tag);
                if (tag.contains("connections")) {
                    return Integer.bitCount(tag.getByte("connections") & ALL_SIDES)
                            + Integer.bitCount(tag.getByte("inventoryConnections") & ALL_SIDES);
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    // ---- Applied Energistics 2 ----

    /**
     * AE2 cables are parts inside a cable bus. The cable's grid node knows on which sides it is
     * actually connected, which is exactly what is drawn in the world.
     */
    private static int countAe2Connections(ServerLevel level, BlockPos pos) {
        Object part = getAe2Cable(level, pos);
        if (part == null) {
            return 0;
        }

        Object node = invoke(part, "getGridNode");
        if (node != null) {
            Object sides = invoke(node, "getConnectedSides");
            if (sides instanceof Set<?> set) {
                return set.size();
            }
        }

        // Fallback: ask the cable part itself side by side.
        Method isConnected = findMethod(part.getClass(), "isConnected", Direction.class);
        if (isConnected == null) {
            return 0;
        }
        int connections = 0;
        for (Direction direction : Direction.values()) {
            try {
                if (Boolean.TRUE.equals(isConnected.invoke(part, direction))) {
                    connections++;
                }
            } catch (Throwable ignored) {
            }
        }
        return connections;
    }

    @Nullable
    private static Object getAe2Cable(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return null;
        }
        Object part = invoke(be, "getPart", new Class<?>[] { Direction.class }, (Object) null);
        if (part != null && hasType(part.getClass(), "ICablePart")) {
            return part;
        }
        return null;
    }

    // ---- reflection helpers ----

    @Nullable
    private static Object invoke(Object target, String name, Class<?>[] parameterTypes, Object... args) {
        Method method = findMethod(target.getClass(), name, parameterTypes);
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static Object invoke(Object target, String name) {
        return invoke(target, name, new Class<?>[0]);
    }

    @Nullable
    private static Method findMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        try {
            Method method = clazz.getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isModClass(Class<?> clazz, String packagePrefix) {
        for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
            if (current.getName().startsWith(packagePrefix + ".")) {
                return true;
            }
        }
        return false;
    }

    /** Checks the class, its superclasses and their interfaces for a type with the given simple name. */
    private static boolean hasType(Class<?> clazz, String simpleName) {
        for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
            if (current.getSimpleName().equals(simpleName)) {
                return true;
            }
            for (Class<?> itf : current.getInterfaces()) {
                if (itf.getSimpleName().equals(simpleName)) {
                    return true;
                }
            }
        }
        return false;
    }
}
