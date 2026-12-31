package project.listenables.fnaf;

import java.util.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import project.listenables.fnaf.block.*;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.entity.animatronic.*;
import project.listenables.fnaf.item.ModItems;
import project.listenables.fnaf.sound.ModSounds;
import static project.listenables.fnaf.WorldSettings.NumberRule.*;
import static project.listenables.fnaf.WorldSettings.Option.*;

public final class Scares {
    private static final String PENDING="lfnaf_lethal", PREVIEW="lfnaf_preview";
    private static final Map<UUID,Scares> active=new HashMap<>();
    private static final Map<UUID,int[]> voices=new HashMap<>();
    private enum Phase { APPROACH, WAIT, MUSIC, SILENCE, SCARE, VOICE }
    private final ServerPlayer player;
    private final AnimatronicEntity actor;
    private final ServerLevel level;
    private final boolean preview;
    private final BlockPos source, initialLink;
    private final int mode;
    private Vec3 anchor;
    private Phase phase;
    private int ticks, duration;
    private boolean lethal, blind, hidden;

    private static boolean freddy(AnimatronicEntity a) { return a.getType()==ModEntities.FREDDYFAZBEAR; }
    private static boolean eligible(ServerPlayer p) { return !p.isCreative() && !p.isSpectator() && p.isAlive(); }

    public static void initialize() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim,damage,amount) -> {
            if (victim instanceof AnimatronicEntity actor && actor.scene()!=0) return false;
            if (!(victim instanceof ServerPlayer p)) return true;
            var scene=active.get(p.getUUID());
            if (scene==null) return true;
            if (scene.scaring()) return false;
            if (scene.phase==Phase.APPROACH) return damage.getEntity()!=scene.actor;
            return scene.threats() || !(damage.getEntity() instanceof AnimatronicEntity);
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((victim,damage,amount) -> {
            if (!(victim instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()
                    || !(damage.getEntity() instanceof AnimatronicEntity a) || a.isStaticProp() || !JUMPSCARES.enabled(p.level())) return true;
            var scene=active.get(p.getUUID());
            if (scene!=null) {
                if (!scene.preview && !scene.scaring() && scene.mode!=4) scene.scare();
            } else if (a.scene()!=0) return true;
            else if (freddy(a)) {
                var source=Power.get(p.level()).outage(p.level(),a);
                if (source==null || BLACKOUT_MODE.get(p.level())!=3) return true;
                new Scares(a,p,false,source);
            } else new Scares(a,p,false,null);
            p.setHealth(1);
            return false;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var scene:List.copyOf(active.values())) scene.tick();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server) -> {
            var id=handler.getPlayer().getUUID();
            var scene=active.get(id);
            if (scene!=null) scene.finish(false);
            voices.remove(id);
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server) -> {
            var p=handler.getPlayer();
            if (p.removeTag(PENDING)) server.execute(() -> p.kill(p.level()));
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (var scene:List.copyOf(active.values())) scene.finish(false);
            voices.clear();
        });
        UseEntityCallback.EVENT.register((player,l,hand,target,hit) -> {
            if (!(target instanceof AnimatronicEntity a) || !freddy(a) || player.isSpectator()
                    || !ModItems.CONNECTORS.subList(0,4).contains(player.getItemInHand(hand).getItem())) return InteractionResult.PASS;
            if (l instanceof ServerLevel level && player.mayBuild()) {
                var pos=Power.get(level).selected(player);
                if (player.isShiftKeyDown()) a.breaker=null;
                else if (pos!=null && pos.closerThan(a.blockPosition(),CONNECTOR_RANGE.get(l)+.001)) a.breaker=pos;
                player.sendSystemMessage(Component.literal(a.breaker==null?"Freddy disconnected":"Freddy linked to "+a.breaker.toShortString()));
            }
            return InteractionResult.SUCCESS;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher,access,environment) -> {
            var root=Commands.literal("lfnaf");
            RuleHelp.register(root);
            root.then(Commands.literal("set_stage")
                    .executes(ctx -> project.listenables.fnaf.item.custom.HandTruckItem.moveNearest(ctx.getSource().getPlayerOrException(),""))
                    .then(Commands.argument("name",com.mojang.brigadier.arguments.StringArgumentType.word())
                        .executes(ctx -> project.listenables.fnaf.item.custom.HandTruckItem.moveNearest(ctx.getSource().getPlayerOrException(),
                                com.mojang.brigadier.arguments.StringArgumentType.getString(ctx,"name")))));
            var jumpscare=Commands.literal("jumpscare");
            Map<String,EntityType<? extends AnimatronicEntity>> types=Map.of("bonnie",ModEntities.BONNIETHERABBIT,
                    "chica",ModEntities.CHICATHECHICKEN,"foxy",ModEntities.FOXYTHEPIRATE,"freddy",ModEntities.FREDDYFAZBEAR,
                    "withered_bonnie",ModEntities.WITHEREDBONNIE,"withered_freddy",ModEntities.WITHEREDFREDDY);
            types.forEach((name,type) -> jumpscare.then(Commands.literal(name).executes(ctx -> {
                var p=ctx.getSource().getPlayerOrException();
                if ((!p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !p.entityTags().contains("fnaf_admin"))
                        || active.containsKey(p.getUUID())) return 0;
                var a=type.create(p.level(),EntitySpawnReason.COMMAND);
                if (a==null) return 0;
                a.addTag(PREVIEW);
                a.snapTo(p.position().add(Vec3.directionFromRotation(0,p.getYRot()).scale(2)),p.getYRot()+180,0);
                if (!p.level().addFreshEntity(a)) return 0;
                new Scares(a,p,true,null);
                return 1;
            })));
            dispatcher.register(root.then(jumpscare));
        });
    }

    public static boolean paused(AnimatronicEntity a) {
        if (a.scene()!=0) return true;
        if (!(a.level() instanceof ServerLevel l)) return false;
        if (a.entityTags().contains(PREVIEW)) { a.discard(); return true; }
        if (!active.isEmpty()) {
            for (var scene:active.values()) if (scene.level==l && !scene.scaring() && scene.phase!=Phase.APPROACH && !scene.threats()
                    && a.distanceToSqr(scene.player)<=Math.pow(BLACKOUT_RANGE.get(l),2)) {
                a.getNavigation().stop();
                a.setTarget(null);
                return true;
            }
        }
        if (!freddy(a) || a.tickCount%20!=0 || !JUMPSCARES.enabled(l)) return false;
        int mode=BLACKOUT_MODE.get(l);
        if (mode==0 || mode==3) return false;
        var power=Power.get(l);
        var source=power.outage(l,a);
        if (source==null) return false;
        var origin=mode==1 && a.blackoutSpot!=null?a.blackoutSpot:a.blockPosition();
        var target=l.players().stream().filter(p -> eligible(p) && !active.containsKey(p.getUUID())
                && origin.closerThan(p.blockPosition(),BLACKOUT_RANGE.get(l)))
                .min(Comparator.comparingDouble(p->p.blockPosition().distSqr(origin)));
        target.ifPresent(p -> new Scares(a,p,false,source));
        return target.isPresent();
    }

    private Scares(AnimatronicEntity a,ServerPlayer p,boolean preview,BlockPos source) {
        this.actor=a;
        this.player=p;
        this.level=p.level();
        this.preview=preview;
        this.source=source;
        initialLink=a.breaker;
        this.mode=preview?2:BLACKOUT_MODE.get(level);
        active.put(p.getUUID(),this);
        anchor=p.position();
        a.setTarget(null);
        a.getNavigation().stop();
        if (!freddy(a)) { scare(); return; }
        if (!preview) {
            a.lastOutage=Power.get(level).outageStart(source);
            if (mode!=3) {
                if (a.blackoutSpot!=null && warp(Vec3.atBottomCenterOf(a.blackoutSpot))) { arrive(); return; }
                if (!close() && !(mode==1 && fallback())) {
                    a.scene(-3);
                    phase=Phase.APPROACH;
                    return;
                }
            }
        }
        arrive();
    }

    private boolean threats() {
        return !preview && mode!=4 && BLACKOUT_THREATS.enabled(level) && ALLOW_MOVEMENT.enabled(level);
    }

    private boolean close() { return actor.distanceToSqr(player)<=25 && actor.hasLineOfSight(player); }

    private boolean warp(Vec3 spot) {
        var floor=BlockPos.containing(spot).below();
        if (!level.hasChunkAt(floor) || !level.getBlockState(floor).isFaceSturdy(level,floor,net.minecraft.core.Direction.UP)
                || !level.noCollision(actor,actor.getBoundingBox().move(spot.subtract(actor.position())))) return false;
        actor.teleportTo(spot.x,spot.y,spot.z);
        return true;
    }

    private boolean fallback() {
        if (!BLACKOUT_TELEPORT.enabled(level)) return false;
        for (int i=0;i<16;i++) {
            var direction=Vec3.directionFromRotation(0,player.getYRot()+i*22.5f);
            var pos=BlockPos.containing(player.position().add(direction.scale(random(WARP_MIN,WARP_MAX))));
            if (warp(Vec3.atBottomCenterOf(pos))) return true;
        }
        return false;
    }

    private void arrive() {
        actor.getNavigation().stop();
        actor.setTarget(null);
        anchor=player.position();
        phase=Phase.WAIT;
        duration=random(MUSIC_MIN,MUSIC_MAX)*20;
        ticks=random(MUSIC_DELAY_MIN,MUSIC_DELAY_MAX)*20;
        if (mode==2 && !preview) ticks+=Math.max(0,Power.get(level).remaining(level,source)+100-duration);
        actor.scene(-1);
        face();
    }

    private int random(WorldSettings.NumberRule min,WorldSettings.NumberRule max) {
        int a=min.get(level),b=max.get(level);
        return Math.min(a,b)+level.getRandom().nextInt(Math.abs(a-b)+1);
    }

    private void face() {
        float yaw=(float)Math.toDegrees(Math.atan2(actor.getZ()-player.getZ(),actor.getX()-player.getX()))+90;
        actor.setYRot(yaw);
        actor.setYHeadRot(yaw);
        actor.setYBodyRot(yaw);
    }

    private void play(SoundEvent sound) {
        player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                SoundSource.HOSTILE,player.getX(),player.getY(),player.getZ(),1,1,level.getRandom().nextLong()));
    }

    private void stopMusic() {
        player.connection.send(new ClientboundStopSoundPacket(BuiltInRegistries.SOUND_EVENT.getKey(ModSounds.FREDDY_FAZBEAR_MUSIC_BOX),SoundSource.HOSTILE));
    }

    private boolean scaring() { return phase==Phase.SCARE || phase==Phase.VOICE; }

    private void scare() {
        if (phase==Phase.MUSIC) stopMusic();
        phase=Phase.SCARE;
        lethal=!preview && (!freddy(actor)||BLACKOUT_LETHAL.enabled(level));
        if (lethal) player.addTag(PENDING);
        anchor=player.position();
        blind=!player.hasEffect(MobEffects.BLINDNESS);
        hidden=!player.hasEffect(MobEffects.INVISIBILITY);
        if (blind) player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,300,0,false,false));
        if (hidden) player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,300,0,false,false));
        face();
        actor.scene(player.getId()+1);
        play(actor instanceof WitheredBonnieEntity || actor instanceof WitheredFreddyEntity?ModSounds.WITHERED_DEATH:ModSounds.DEATH);
        ticks=33;
    }

    private void tick() {
        if (!player.isAlive() || player.level()!=level || !actor.isAlive() || actor.level()!=level) {
            finish(true);
            return;
        }
        int time=BLACKOUT_TIME.get(level);
        if (source!=null && !scaring() && (!eligible(player) || !Objects.equals(initialLink,actor.breaker)
                || (time!=1 && WorldSettings.night(level)!=(time==0)) || BLACKOUT_MODE.get(level)!=mode ||
                CANCEL_ON_RESTORE.enabled(level) && Power.get(level).outageStart(source)!=actor.lastOutage)) {
            finish(true);
            return;
        }
        if (phase==Phase.APPROACH) {
            ticks++;
            if (close() || ticks==160 && fallback()) arrive();
            else if (ticks>=600) finish(true);
            else if (ticks%10==1) actor.getNavigation().moveTo(player,1.2);
            return;
        }
        if (scaring() || (phase==Phase.MUSIC || phase==Phase.SILENCE) && !ALLOW_MOVEMENT.enabled(level)) {
            if (player.position().distanceToSqr(anchor)>.001) player.teleportTo(anchor.x,anchor.y,anchor.z);
            player.setDeltaMovement(Vec3.ZERO);
        }
        face();
        if (phase==Phase.MUSIC) actor.scene(FLASH_EYES.enabled(level) && ticks%10<5?-2:-1);
        if (--ticks>0) return;
        switch (phase) {
            case WAIT -> {
                anchor=player.position();
                play(ModSounds.FREDDY_FAZBEAR_MUSIC_BOX);
                phase=Phase.MUSIC;
                ticks=duration;
            }
            case MUSIC -> {
                stopMusic();
                actor.scene(-1);
                phase=Phase.SILENCE;
                ticks=random(SILENCE_MIN,SILENCE_MAX)*20;
            }
            case SILENCE -> { if (mode==4) finish(true); else scare(); }
            case SCARE -> {
                int group=freddy(actor)?0:actor instanceof FoxyThePirateEntity?1:actor instanceof WitheredBonnieEntity?2:-1;
                if (group<0) { finish(true); return; }
                int[] last=voices.computeIfAbsent(player.getUUID(),k->new int[]{-1,-1,-1});
                int index;
                do index=5*group+level.getRandom().nextInt(5); while (index==last[group]);
                last[group]=index;
                phase=Phase.VOICE;
                actor.scene(-player.getId()-10);
                play(ModSounds.VOICES[index]);
                ticks=ModSounds.LENGTHS[index];
            }
            case VOICE -> finish(true);
        }
    }

    private void finish(boolean connected) {
        active.remove(player.getUUID());
        if (phase==Phase.MUSIC && connected) stopMusic();
        actor.scene(0);
        if (preview) actor.discard();
        if (blind) player.removeEffect(MobEffects.BLINDNESS);
        if (hidden) player.removeEffect(MobEffects.INVISIBILITY);
        if (connected && lethal) {
            player.removeTag(PENDING);
            player.kill(player.level());
        }
    }
}
