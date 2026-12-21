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

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ScxrsEverything.MODID, name)));
    }
}
