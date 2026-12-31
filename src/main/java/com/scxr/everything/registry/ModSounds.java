package com.scxr.everything.registry;

import com.scxr.everything.ScxrsEverything;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ScxrsEverything.MODID);

    public static final RegistryObject<SoundEvent> PIPE_SLOP = register("pipe_slop");
    public static final RegistryObject<SoundEvent> PAIN_SCREAM = register("pain_scream");

    /** Looping battle theme for the last two stages of Lord Scxr. */
    public static final RegistryObject<SoundEvent> SCXR_THEME = register("scxr_theme");
    public static final RegistryObject<SoundEvent> SIN_BOOM = register("sin_boom");
    public static final RegistryObject<SoundEvent> SIN_CHARGE = register("sin_charge");
    public static final RegistryObject<SoundEvent> SIN_CUT = register("sin_cut");

    /** "What's your deal though!" */
    public static final RegistryObject<SoundEvent> DOE_YELL = register("doe_yell");

    public static final RegistryObject<SoundEvent> BUBBLER_LIGHT = register("bubbler_light");
    public static final RegistryObject<SoundEvent> BUBBLER_DRAW = register("bubbler_draw");
    public static final RegistryObject<SoundEvent> BUBBLER_EXHALE = register("bubbler_exhale");
    public static final RegistryObject<SoundEvent> JOINT_DRAW = register("joint_draw");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ScxrsEverything.MODID, name)));
    }
}
