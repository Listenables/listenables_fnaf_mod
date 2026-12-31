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

    public static final SoundEvent BREAKER_POWER_ON = register("listenables.breaker.power_on");
    public static final SoundEvent BREAKER_POWER_OFF = register("listenables.breaker.power_off");
    public static final SoundEvent VOICE_0_0 = register("listenables.voice.0_0");
    public static final SoundEvent VOICE_0_1 = register("listenables.voice.0_1");
    public static final SoundEvent VOICE_0_2 = register("listenables.voice.0_2");
    public static final SoundEvent VOICE_0_3 = register("listenables.voice.0_3");
    public static final SoundEvent VOICE_0_4 = register("listenables.voice.0_4");
    public static final SoundEvent VOICE_1_0 = register("listenables.voice.1_0");
    public static final SoundEvent VOICE_1_1 = register("listenables.voice.1_1");
    public static final SoundEvent VOICE_1_2 = register("listenables.voice.1_2");
    public static final SoundEvent VOICE_1_3 = register("listenables.voice.1_3");
    public static final SoundEvent VOICE_1_4 = register("listenables.voice.1_4");
    public static final SoundEvent VOICE_2_0 = register("listenables.voice.2_0");
    public static final SoundEvent VOICE_2_1 = register("listenables.voice.2_1");
    public static final SoundEvent VOICE_2_2 = register("listenables.voice.2_2");
    public static final SoundEvent VOICE_2_3 = register("listenables.voice.2_3");
    public static final SoundEvent VOICE_2_4 = register("listenables.voice.2_4");
    public static final SoundEvent[] VOICES = {VOICE_0_0, VOICE_0_1, VOICE_0_2, VOICE_0_3, VOICE_0_4, VOICE_1_0, VOICE_1_1, VOICE_1_2, VOICE_1_3, VOICE_1_4, VOICE_2_0, VOICE_2_1, VOICE_2_2, VOICE_2_3, VOICE_2_4};
    public static final int[] LENGTHS = {85, 39, 95, 127, 75, 139, 74, 107, 112, 108, 92, 117, 35, 174, 119};

    private static SoundEvent register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id,
                SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {
        ListenableSFiveNightsAtFreddyS.LOGGER.info("Registering Mod Sounds for: "+ ListenableSFiveNightsAtFreddyS.MOD_ID);
    } // call from your mod initializer to load the class
}
