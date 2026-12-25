package project.listenables.fnaf.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;

public final class ModSounds {
    public static final SoundEvent GROAN = register("listenables.animatronic.groan");
    public static final SoundEvent FOUND = register("listenables.animatronic.notice");
    public static final SoundEvent HURT = register("listenables.animatronic.hurt");
    public static final SoundEvent DEATH = register("listenables.animatronic.jumpscare1");
    public static final SoundEvent WITHERED_DEATH = register("listenables.animatronic_fnaf2.jumpscare");
    public static final SoundEvent PROTOTYPE_DEATH = register("listenables.prototype_bonnie.jumpscare");
    public static final SoundEvent STEP = register("listenables.animatronic.step");
    public static final SoundEvent GF_JUMPSCARE = register("listenables.golden_freddy.jumpscare");
    public static final SoundEvent GF_VOICES = register("listenables.golden_freddy.voices");
    public static final SoundEvent LAUGH = register("listenables.freddy_fazbear.laugh");
    public static final SoundEvent FREDDY_FAZBEAR_MUSIC_BOX = register("listenables.freddy_fazbear.music_box");
    public static final SoundEvent FOXY_HUM = register("listenables.foxy_the_pirate.hum");
    public static final SoundEvent FOXY_RUN = register("listenables.foxy_the_pirate.run");
    public static final SoundEvent GF_LAUGH = register("listenables.golden_freddy.laugh");

    public static final SoundEvent SECURITY_DOOR = register("listenables.security_door.move");
    public static final SoundEvent DISABLED = register("listenables.buttons.disabled");
    public static final SoundEvent LIGHT_ON = register("listenables.buttons.light_on");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id,
                SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {
        ListenableSFiveNightsAtFreddyS.LOGGER.info("Registering Mod Sounds for: "+ ListenableSFiveNightsAtFreddyS.MOD_ID);
    } // call from your mod initializer to load the class
}
