//AI USED
package project.listenables.fnaf.entity.animatronic;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.WorldSettings;
import project.listenables.fnaf.WorldSettings.NumberRule;
import project.listenables.fnaf.entity.animatronic.goal.GoToStageGoal;
import project.listenables.fnaf.entity.animatronic.goal.RoamGoal;
import project.listenables.fnaf.sound.ModSounds;

/**
 * Shared behavior for every animatronic: day/night state machine, stage
 * tracking and locking, saving/loading, goals, and walk/idle animations.
 *
 * To make a new animatronic, extend this and implement {@link #animationName()}.
 */
public abstract class AnimatronicEntity extends PathfinderMob implements GeoEntity {

    public static final double ARRIVE_DISTANCE = 2.5;
    protected static final double STAGE_LOCK_DISTANCE = 0.25;
    protected static final float STAGE_LOCK_YAW = 3.0f;
    private static final int STATE_CHECK_INTERVAL = 20; // ticks

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<Boolean> DATA_STATIC_STAGE =
            SynchedEntityData.defineId(AnimatronicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(AnimatronicEntity.class, EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, AnimatronicState.TO_STAGE.ordinal());
        builder.define(DATA_CHASING, false);
        builder.define(SCENE, 0);
        builder.define(DATA_STATIC_STAGE, isStaticProp());
    }

    public AnimatronicState getAnimatronicState() {
        return AnimatronicState.values()[this.entityData.get(DATA_STATE)];
    }

    public void setAnimatronicState(AnimatronicState state) {
        if (!level().isClientSide() && getAnimatronicState() != state && WorldSettings.Option.DEBUG.enabled(level())) {
            ListenableSFiveNightsAtFreddyS.LOGGER.info("{} -> {}", getName().getString(), state);
            ((ServerLevel) level()).players()
                    .forEach(p -> p.sendSystemMessage(Component.literal(getName().getString() + " -> " + state)));
        }
        this.entityData.set(DATA_STATE, state.ordinal());
    }

    /** Played when damaged. Return null for silence. */
    protected SoundEvent getAnimatronicHurtSound() { return null; }

    /** Played on death. Return null for silence. */
    protected SoundEvent getAnimatronicDeathSound() { return null; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return getAnimatronicHurtSound();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return getAnimatronicDeathSound();
    }

    @Override
    public float getVoicePitch() {
        return getSoundPitch(); // keeps hurt/death pitch consistent with the other sounds
    }

    /** Random nighttime sound while on stage or roaming. Return null for none. */
//    protected SoundEvent getNightIdleSound() { return null; }

    /** Played when this animatronic first spots a player. Return null for none. */
    protected SoundEvent getNoticeSound() { return isStaticProp() ? null : ModSounds.FOUND; }

    protected float getSoundPitch() { return 1.0f; }

    private static final int AMBIENT_MIN_TICKS = 15 * 20;
    private static final int AMBIENT_MAX_TICKS = 35 * 20;
    private boolean noticePending;
    private static final int NOTICE_COOLDOWN_TICKS = 8 * 20;

    private int ambientSoundCooldown = 0;
    private final Map<UUID, Integer> notices = new HashMap<>();

    public record WeightedSound(@Nullable SoundEvent sound, int weight) {
        public static WeightedSound of(SoundEvent sound, int weight) {
            return new WeightedSound(sound, weight);
        }

        /** A "nothing plays" entry. Its weight sets how often a roll is skipped. */
        public static WeightedSound silence(int weight) {
            return new WeightedSound(null, weight);
        }
    }

    /** Night-time sounds with weights. Empty list means none. */
    protected List<WeightedSound> getNightIdleSounds() { return List.of(); }

    private @Nullable SoundEvent pickNightIdleSound() {
        List<WeightedSound> pool = getNightIdleSounds();

        int total = 0;
        for (WeightedSound entry : pool) {
            total += entry.weight();
        }
        if (total <= 0) {
            return null;
        }

        int roll = random.nextInt(total);
        for (WeightedSound entry : pool) {
            roll -= entry.weight();
            if (roll < 0) {
                return entry.sound();
            }
        }
        return null;
    }

    private void updateAmbientSound() {
        boolean canPlay = WorldSettings.night(level()) && WorldSettings.Option.AMBIENT.enabled(level())
                && getAnimatronicState() != AnimatronicState.TO_STAGE
                && !getNightIdleSounds().isEmpty();

        if (!canPlay) {
            ambientSoundCooldown = 0;
            return;
        }
        if (ambientSoundCooldown-- > 0) {
            return;
        }

        SoundEvent sound = pickNightIdleSound(); // null = silence was rolled
        if (sound != null) {
            playSound(sound, 1.0f, getSoundPitch());
        }

        ambientSoundCooldown = AMBIENT_MIN_TICKS
                + random.nextInt(AMBIENT_MAX_TICKS - AMBIENT_MIN_TICKS + 1);
        ambientSoundCooldown = (ambientSoundCooldown * 2) >> NumberRule.AMBIENT_FREQUENCY.get(level());
    }

    /** Footstep sound. Return null to keep vanilla block-based steps. */
    protected SoundEvent getAnimatronicStepSound() { return null; }

    protected float getStepVolume() { return 0.5f; }

    private int lastStepSoundTick = -1000;

    /** Minimum ticks between step sounds. Set to roughly the length of the sound. */
    protected int getStepSoundCooldown() { return 45; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        SoundEvent sound = getAnimatronicStepSound();
        if (sound == null) {
            super.playStepSound(pos, state);
            return;
        }

        if (tickCount - lastStepSoundTick < getStepSoundCooldown()) {
            return;
        }
        lastStepSoundTick = tickCount;

        playSound(sound, getStepVolume(), getSoundPitch());
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity previous = getTarget();
        super.setTarget(target);
        if (previous == getTarget()) return;
        noticePending = isRoaming() && getTarget() instanceof ServerPlayer;
        updateNoticeSound();
    }

    private void updateNoticeSound() {
        if (!noticePending) return;
        if (!(getTarget() instanceof ServerPlayer player) || !player.isAlive()
                || player.level() != level() || player.isCreative() || player.isSpectator()
                || !isRoaming() || !WorldSettings.Option.NOTICE.enabled(level())
                || !WorldSettings.Option.ROAM.enabled(level())) {
            noticePending = false;
            return;
        }
        if (distanceToSqr(player) > Math.pow(NumberRule.NOTICE_DISTANCE.get(level()), 2)) return;

        // Consume this acquisition once, even if the cooldown suppresses playback.
        noticePending = false;
        SoundEvent sound = getNoticeSound();
        if (sound == null) return;
        notices.values().removeIf(expiry -> expiry <= tickCount);
        if (notices.putIfAbsent(player.getUUID(), tickCount + NOTICE_COOLDOWN_TICKS) != null) return;
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                getSoundSource(), getX(), getY(), getZ(), 1, 1, random.nextLong()));
    }

    // Use the entity footprint so partial blocks (including slabs) retain their actual height.
    private @Nullable Vec3 floorBelow(Vec3 pos) {
        var box = getBoundingBox().move(pos.subtract(position()));
        if (Entity.collideBoundingBox(this, new Vec3(0, -0.01, 0), box, level(), List.of()).y == 0) return pos;
        double drop = level().getMinY() - 1.0 - pos.y;
        if (drop >= 0) return null;
        double dy = Entity.collideBoundingBox(this, new Vec3(0, drop, 0), box, level(), List.of()).y;
        return dy == drop ? null : pos.add(0, dy, 0);
    }

    private static Vec3 stageCenter(Vec3 pos) {
        return new Vec3(Math.floor(pos.x) + 0.5, pos.y, Math.floor(pos.z) + 0.5);
    }

    public void faceEggUser(Player player) {
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        float yaw = dx * dx + dz * dz < 1.0e-6 ? player.getYRot() + 180.0f
                : (float) Math.toDegrees(Math.atan2(-dx, dz));
        stageYaw = Math.round(yaw / 45.0f) * 45.0f;
        faceStageYaw();
    }

    public boolean relocateStage(Player player) {
        Vec3 floor = floorBelow(stageCenter(player.position()));
        if (floor == null) return false;
        setTarget(null);
        setStage(floor, player.level().dimension(), player.getYRot());
        teleportToStage();
        return true;
    }
    private Vec3 stagePosition;
    private ResourceKey<Level> stageDimension;
    private float stageYaw;

    private int stateCheckCooldown = 0;

    protected AnimatronicEntity(EntityType<? extends AnimatronicEntity> entityType, Level level) {
        super(entityType, level);
        setPersistenceRequired();
    }

    // ------------------------------------------------------------------
    // Things a subclass supplies
    // ------------------------------------------------------------------

    /** The name used in animation ids, e.g. "bonnie_the_rabbit" -> animation.bonnie_the_rabbit.walk */
    protected abstract String animationName();

    /** Default stats. Subclasses can start from this and override with .add(...). */
    public static AttributeSupplier.Builder createAnimatronicAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0);
    }

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------


    public void becomeDay() {
        setTarget(null);
        setAnimatronicState(AnimatronicState.TO_STAGE);
    }

    public void arrivedAtStage() {
        setAnimatronicState(AnimatronicState.ON_STAGE);
    }

    public void becomeNight() {
        setAnimatronicState(AnimatronicState.ROAM);
    }

    public boolean isRoaming() {
        return scene()==0 && getAnimatronicState() == AnimatronicState.ROAM;
    }

    // ------------------------------------------------------------------
    // Stage
    // ------------------------------------------------------------------

    public Vec3 getStagePosition() {
        return stagePosition;
    }

    public void setStagePosition(Vec3 position) {
        this.stagePosition = position;
    }

    public ResourceKey<Level> getStageDimension() {
        return stageDimension;
    }

    public void setStageDimension(ResourceKey<Level> dimension) {
        this.stageDimension = dimension;
    }

    public float getStageYaw() {
        return stageYaw;
    }

    public void setStageYaw(float yaw) {
        this.stageYaw = yaw;
    }

    /** Sets a new stage: block center, snapped to 45 degree facing (for the hand truck item). */
    public void setStage(Vec3 pos, ResourceKey<Level> dimension, float yaw) {
        this.stagePosition = stageCenter(pos);
        this.stageDimension = dimension;
        this.stageYaw = Math.round(yaw / 45.0f) * 45.0f;
        // Heading to the new stage rather than being locked to the old one
        if (isStaticProp()) {
            if (hasStageInThisDimension()) {
                snapToStage();
            }
            arrivedAtStage();
        } else {
            becomeDay(); // normal animatronics walk to the new stage
        }
    }

    private boolean hasStageInThisDimension() {
        return stagePosition != null
                && stageDimension != null
                && level().dimension().equals(stageDimension);
    }

    private void snapToStage() {
        getNavigation().stop();
        teleportTo(stagePosition.x, stagePosition.y, stagePosition.z);
        faceStageYaw();
    }

    private void faceStageYaw() {
        setYRot(stageYaw);
        setYHeadRot(stageYaw);
        setYBodyRot(stageYaw);
        yRotO = stageYaw;
        yHeadRotO = stageYaw;
        yBodyRotO = stageYaw;
    }

    // ------------------------------------------------------------------
    // Tick
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide()) {
            return;
        }

        if (scene()==-3) return;
        if (project.listenables.fnaf.Scares.paused(this)) { setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); return; }
        if (tickCount % 20 == 1) getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(NumberRule.DETECTION_DISTANCE.get(level()));
        if (stagePosition == null) {
            if (!onGround()) return;
            setStage(position(), level().dimension(), getYRot());
        }

        // Repair a floating saved stage or a removed floor before the position lock runs.
        if (hasStageInThisDimension() && !isRoaming() && (!onGround() || tickCount % 20 == 0)
                && level().hasChunkAt(BlockPos.containing(stagePosition))) {
            Vec3 floor = floorBelow(stagePosition);
            if (floor == null) {
                stagePosition = null;
                return;
            }
            if (floor.y < stagePosition.y) {
                stagePosition = floor;
                if (getAnimatronicState() == AnimatronicState.ON_STAGE) snapToStage();
            }
        }

        if (isStaticProp()) {
            if (getAnimatronicState() != AnimatronicState.ON_STAGE) {
                arrivedAtStage();
            }
            updateAmbientSound();
            lockStagePosition(); // holds position and facing every tick
            return;
        }


        this.entityData.set(DATA_CHASING, isRoaming() && getTarget() != null);

        updateChaseSound();
        updateDayNightState();
        updateNoticeSound();
        updateAmbientSound();
        checkStageDisplacement();
        checkStageArrival();
        checkStuckGoingToStage();
        lockStagePosition();
    }

    @Override
    public void push(Entity other) {
        if (other instanceof AnimatronicEntity && getAnimatronicState() == AnimatronicState.TO_STAGE) {
            return;
        }
        super.push(other);
    }

    private void updateDayNightState() {
        if (stateCheckCooldown-- > 0) {
            return;
        }
        stateCheckCooldown = STATE_CHECK_INTERVAL;

        boolean isDay = !WorldSettings.night(level()) || !WorldSettings.Option.ROAM.enabled(level());

        if (!isDay && getAnimatronicState() != AnimatronicState.ROAM) {
            becomeNight();
        } else if (isDay && getAnimatronicState() == AnimatronicState.ROAM) {
            becomeDay();
        }
    }

    /** On stage but pushed too far away -> walk back. */
    private void checkStageDisplacement() {
        if (getAnimatronicState() != AnimatronicState.ON_STAGE || !hasStageInThisDimension()) {
            return;
        }

        if (distanceToSqr(stagePosition) > ARRIVE_DISTANCE * ARRIVE_DISTANCE) {
            becomeDay();
        }
    }

    /** Walking to stage and close enough -> snap into place. */
    private void checkStageArrival() {
        if (getAnimatronicState() != AnimatronicState.TO_STAGE || !hasStageInThisDimension()) {
            return;
        }

        if (distanceToSqr(stagePosition) <= ARRIVE_DISTANCE * ARRIVE_DISTANCE) {
            snapToStage();
            arrivedAtStage();
        }
    }

    /** On stage: hold position and facing exactly. */
    private void lockStagePosition() {
        if (getAnimatronicState() != AnimatronicState.ON_STAGE || !hasStageInThisDimension()) {
            return;
        }

        if (distanceToSqr(stagePosition) > STAGE_LOCK_DISTANCE * STAGE_LOCK_DISTANCE) {
            getNavigation().stop();
            teleportTo(stagePosition.x, stagePosition.y, stagePosition.z);
        }

        setDeltaMovement(Vec3.ZERO);
        faceStageYaw(); // every tick, so body/head can never drift
    }

    @Override
    public boolean isPushable() {
        return getAnimatronicState() != AnimatronicState.ON_STAGE && super.isPushable();
    }

    // ------------------------------------------------------------------
    // Save / load
    // ------------------------------------------------------------------

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (scene()!=0) output.putBoolean("NoAI",super.isNoAi());
        if (breaker!=null) output.store("Breaker",BlockPos.CODEC,breaker);
        if (blackoutSpot!=null) output.store("BlackoutSpot",BlockPos.CODEC,blackoutSpot);
        output.putLong("LastOutage", lastOutage);
        output.putBoolean("StaticStage", isStaticStage());

        output.putString("AnimatronicState", getAnimatronicState().name());

        if (stagePosition != null && stageDimension != null) {
            output.putDouble("StageX", stagePosition.x);
            output.putDouble("StageY", stagePosition.y);
            output.putDouble("StageZ", stagePosition.z);
            output.putString("StageDimension", stageDimension.identifier().toString());
            output.putFloat("StageYaw", stageYaw);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        breaker=input.read("Breaker",BlockPos.CODEC).orElse(null);
        blackoutSpot=input.read("BlackoutSpot",BlockPos.CODEC).orElse(null);
        lastOutage=input.getLongOr("LastOutage",0L);
        // Vanilla restores PersistenceRequired from disk, including false in older saves.
        setPersistenceRequired();
        entityData.set(DATA_STATIC_STAGE, input.getBooleanOr("StaticStage", isStaticProp()));

        try {
            setAnimatronicState(AnimatronicState.valueOf(
                    input.getStringOr("AnimatronicState", "TO_STAGE")));
        } catch (IllegalArgumentException exception) {
            setAnimatronicState(AnimatronicState.TO_STAGE);
        }

        String dimensionId = input.getStringOr("StageDimension", "");

        if (!dimensionId.isEmpty()) {
            stagePosition = new Vec3(
                    input.getDoubleOr("StageX", 0.0),
                    input.getDoubleOr("StageY", 0.0),
                    input.getDoubleOr("StageZ", 0.0));
            stageDimension = ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimensionId));
            stageYaw = input.getFloatOr("StageYaw", 0.0f);
        }
    }

    // ------------------------------------------------------------------
    // Goals
    // ------------------------------------------------------------------

    /** Static props never walk, roam, chase or attack. They sit on their stage and are only moved or packed by the hand truck. */
    private static final EntityDataAccessor<Integer> SCENE =
            SynchedEntityData.defineId(AnimatronicEntity.class, EntityDataSerializers.INT);
    public BlockPos breaker, blackoutSpot;
    public long lastOutage;
    public int scene() { return entityData.get(SCENE); }
    public void scene(int value) { entityData.set(SCENE, value); }
    @Override public boolean isNoAi() { return super.isNoAi() || (scene()!=0 && scene()!=-3); }

    public boolean isStaticProp() { return false; }

    /** Chase speed multiplier used by the melee goal. 1.0 = normal. */
    protected double getChaseSpeedMultiplier() { return 1.0; }

    /** Override and return true if this animatronic has an animation.<name>.chase. */
    protected boolean hasChaseAnimation() { return false; }

    private static final EntityDataAccessor<Boolean> DATA_CHASING =
            SynchedEntityData.defineId(AnimatronicEntity.class, EntityDataSerializers.BOOLEAN);

    public boolean isChasing() {
        return this.entityData.get(DATA_CHASING);
    }

    /** Repeating sound while chasing a target. Return null for none. */
    protected @Nullable SoundEvent getChaseSound() { return null; }

    /** Ticks between repeats. Match this to the length of the trimmed clip. */
    protected int getChaseSoundInterval() { return 20; }

    private int chaseSoundCooldown = 0;

    private void updateChaseSound() {
        SoundEvent sound = getChaseSound();
        boolean running = sound != null
                && isChasing()
                && getDeltaMovement().horizontalDistanceSqr() > 0.0025;

        if (chaseSoundCooldown > 0) chaseSoundCooldown--;
        if (!running || chaseSoundCooldown > 0) return;

        playSound(sound, 1.0f, getSoundPitch());
        chaseSoundCooldown = getChaseSoundInterval();
    }

    private static final int STUCK_CHECK_INTERVAL = 40;          // every 2 s
    private static final double STUCK_MIN_PROGRESS = 0.75;       // blocks closer per check
    private static final int STUCK_CHECKS_BEFORE_TELEPORT = 5;   // about 10 s with no progress

    private int toStageTicks = 0;
    private int stuckChecks = 0;
    private double lastStageDistance = Double.MAX_VALUE;

    private void checkStuckGoingToStage() {
        if (getAnimatronicState() != AnimatronicState.TO_STAGE
                || !hasStageInThisDimension()
                || !level().hasChunkAt(BlockPos.containing(stagePosition))) {
            resetStuckTracking();
            return;
        }

        toStageTicks++;
        if (toStageTicks >= 20 * NumberRule.STAGE_TIMEOUT.get(level())) {
            teleportToStage();
            return;
        }
        if (toStageTicks % STUCK_CHECK_INTERVAL != 0) {
            return;
        }

        double distance = position().distanceTo(stagePosition);
        if (lastStageDistance - distance < STUCK_MIN_PROGRESS) {
            stuckChecks++;
        } else {
            stuckChecks = 0;
        }
        lastStageDistance = distance;

        if (stuckChecks >= STUCK_CHECKS_BEFORE_TELEPORT) {
            teleportToStage();
        }
    }

    private void teleportToStage() {
        snapToStage();
        arrivedAtStage();
        resetStuckTracking();
    }

    private void resetStuckTracking() {
        toStageTicks = 0;
        stuckChecks = 0;
        lastStageDistance = Double.MAX_VALUE;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        if (isStaticProp()) {
            return; // no goals at all: he never moves, targets or attacks
        }
        // Daytime: go back to stage
        this.goalSelector.addGoal(2, new GoToStageGoal(this));

        // Night: chase and attack
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, getChaseSpeedMultiplier(), false, 20) {
            @Override
            public boolean canUse() {
                return isRoaming() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isRoaming() && super.canContinueToUse();
            }
        });

        // Night: wander and look around
        this.goalSelector.addGoal(6, new RoamGoal(this, 0.9));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return isRoaming() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isRoaming() && super.canContinueToUse();
            }
        });

        // Night: find players (not Creative / Spectator)
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                20,
                true,
                true,
                (entity, level) -> entity instanceof Player player
                        && !player.isCreative()
                        && !player.isSpectator()
        ) {
            @Override
            public boolean canUse() {
                return isRoaming() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isRoaming() && super.canContinueToUse();
            }
        });

    }

    // ------------------------------------------------------------------
    // GeckoLib
    // ------------------------------------------------------------------

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this::animationHandler));
    }

    // This pose preference never changes movement goals or roaming eligibility.
    public boolean isStaticStage() { return entityData.get(DATA_STATIC_STAGE); }

    public void toggleStagePose() { entityData.set(DATA_STATIC_STAGE, !isStaticStage()); }

    protected String stageAnimation() { return ".stage"; }

    public boolean hasStageAnimation() { return true; }

    private PlayState animationHandler(AnimationTest<AnimatronicEntity> state) {
        String base = "animation." + animationName();
        if (scene()>0) return state.setAndContinue(RawAnimation.begin().thenPlayAndHold(base+".jumpscare"));
        if (scene()==-3) return state.setAndContinue(RawAnimation.begin().thenLoop(base+".walk"));
        if (scene()!=0) return state.setAndContinue(RawAnimation.begin().thenLoop(base+".static"));

        // Fallback in case an animatronic has no animations besides a static pose.
        if (!hasStageAnimation()) return state.setAndContinue(RawAnimation.begin().thenLoop(base + ".static"));

        if (getAnimatronicState() == AnimatronicState.ON_STAGE) {
            return state.setAndContinue(RawAnimation.begin().thenLoop(base + (isStaticStage() ? ".static" : stageAnimation())));
        }

        if (isChasing() && hasChaseAnimation() && state.isMoving()) {
            return state.setAndContinue(RawAnimation.begin().thenLoop(base + ".chase"));
        }

        return state.setAndContinue(RawAnimation.begin()
                .thenLoop(base + (state.isMoving() ? ".walk" : ".idle")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
