package project.listenables.fnaf.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.*;
import project.listenables.fnaf.*;
import project.listenables.fnaf.item.ModItems;
import project.listenables.fnaf.sound.ModSounds;
import java.util.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import static project.listenables.fnaf.WorldSettings.Option.*;
import static project.listenables.fnaf.WorldSettings.NumberRule.*;
import static project.listenables.fnaf.block.PowerBlock.Breaker.MODE;

public final class Power extends SavedData {
    enum Mode { NORMAL, DAY, NIGHT, EMERGENCY, BUTTON }
    record Wire(BlockPos source, BlockPos target, Mode mode) {
        static final Codec<Wire> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("source").forGetter(Wire::source),
                BlockPos.CODEC.fieldOf("target").forGetter(Wire::target),
                Codec.STRING.xmap(Mode::valueOf,Mode::name).fieldOf("mode").forGetter(Wire::mode)
        ).apply(i, Wire::new));
    }
    record Delay(BlockPos source, long until, boolean starting) {
        static final Codec<Delay> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("source").forGetter(Delay::source),
                Codec.LONG.fieldOf("until").forGetter(Delay::until),
                Codec.BOOL.fieldOf("starting").forGetter(Delay::starting)
        ).apply(i, Delay::new));
    }

    record Outage(BlockPos source, long start, boolean trip) {
        static final Codec<Outage> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("source").forGetter(Outage::source),
                Codec.LONG.fieldOf("start").forGetter(Outage::start),
                Codec.BOOL.fieldOf("trip").forGetter(Outage::trip)
        ).apply(i, Outage::new));
    }
    private final Map<BlockPos,Outage> outages=new HashMap<>();
    public long outageStart(BlockPos p) { return outages.containsKey(p)?outages.get(p).start:0; }
    public int remaining(ServerLevel l,BlockPos p) {
        var d=delays.get(p);
        return d==null?0:(int)Math.max(0,d.until-l.getGameTime())+(d.starting?0:BREAKER_RESTORE_SYNC.enabled(l)?51:20*BREAKER_RESTORE.get(l));
    }
    public BlockPos outage(ServerLevel l,project.listenables.fnaf.entity.animatronic.AnimatronicEntity actor) {
        int time=BLACKOUT_TIME.get(l);
        if (time!=1 && WorldSettings.night(l)!=(time==0)) return null;
        if (actor.breaker==null && BLACKOUT_LINKED.enabled(l)) return null;
        for (var o:outages.values()) {
            if (!o.trip && BLACKOUT_TRIGGER.get(l)==0) continue;
            if (!BLACKOUT_REPEAT.enabled(l) && actor.lastOutage==o.start) continue;
            if (actor.breaker!=null ? actor.breaker.equals(o.source) :
                    actor.blockPosition().closerThan(o.source,CONNECTOR_RANGE.get(l))) return o.source;
        }
        return null;
    }

    private static final SavedDataType<Power> TYPE = new SavedDataType<>(ListenableSFiveNightsAtFreddyS.id("power"),
            () -> new Power(List.of(), List.of(), List.of()), RecordCodecBuilder.create(i -> i.group(
            Wire.CODEC.listOf().fieldOf("wires").forGetter(Power::wires),
            Delay.CODEC.listOf().fieldOf("delays").forGetter(p -> List.copyOf(p.delays.values())),
            Outage.CODEC.listOf().fieldOf("outages").forGetter(p -> List.copyOf(p.outages.values()))
    ).apply(i,Power::new)), null);

    private final Map<BlockPos,Wire> grid=new LinkedHashMap<>(), buttons=new HashMap<>();
    private final Map<BlockPos,Delay> delays=new HashMap<>();
    private final Map<BlockPos,Long> overload=new HashMap<>();
    private final Set<BlockPos> supplied=new HashSet<>(), warned=new HashSet<>(), auto=new HashSet<>();
    private final Map<UUID,BlockPos> breakers=new HashMap<>(), panels=new HashMap<>();

    private Power(List<Wire> wires,List<Delay> timers,List<Outage> events) {
        for (var o:events) outages.put(o.source,o);
        for (var w:wires) (w.mode==Mode.BUTTON ? buttons : grid).put(w.target,w);
        for (var d:timers) delays.put(d.source,d);
    }

    private List<Wire> wires() {
        var list=new ArrayList<>(grid.values());
        list.addAll(buttons.values());
        return list;
    }

    public static Power get(ServerLevel l) { return l.getDataStorage().computeIfAbsent(TYPE); }
    public BlockPos selected(Player player) { return breakers.get(player.getUUID()); }

    static void initialize() {
        ServerTickEvents.END_LEVEL_TICK.register(l -> {
            if (l.getGameTime()%5==0) get(l).tick(l);
        });
        UseBlockCallback.EVENT.register((player,level,hand,hit) -> {
            var stack=player.getItemInHand(hand);
            int index=ModItems.CONNECTORS.indexOf(stack.getItem());
            if (index<0 || player.isSpectator() || !player.mayBuild()) return InteractionResult.PASS;
            if (level instanceof ServerLevel l && player instanceof ServerPlayer sp) {
                var power=get(l);
                if (!power.connect(l,sp,hit.getBlockPos(),Mode.values()[index]) && player.isShiftKeyDown()) {
                    var next=new ItemStack(ModItems.CONNECTORS.get((index+1)%ModItems.CONNECTORS.size()),stack.getCount());
                    player.setItemInHand(hand,next);
                    sp.sendOverlayMessage(next.getHoverName());
                }
            }
            return InteractionResult.SUCCESS;
        });
    }

    boolean supplied(ServerLevel l,BlockPos p,boolean door) {
        return grid.containsKey(p) ? supplied.contains(p) : !(door ? DOORS_REQUIRE_POWER : LIGHTS_REQUIRE_POWER).enabled(l);
    }

    private static void mark(ServerLevel l,ServerPlayer player,BlockPos p,boolean green) {
        l.sendParticles(player,new DustParticleOptions(green?0x19ff39:0xff2222,1.4f),true,true,
                p.getX()+.5,p.getY()+.65,p.getZ()+.5,24,.36,.36,.36,0);
    }

    private boolean connect(ServerLevel l,ServerPlayer player,BlockPos p,Mode mode) {
        var state=l.getBlockState(p);
        boolean button=mode==Mode.BUTTON, door=state.is(ModBlocks.SECURITY_DOOR);
        var selection=button?panels:breakers;
        var links=button?buttons:grid;
        var uid=player.getUUID();
        if (button?state.is(ModBlocks.PANEL):state.getBlock() instanceof PowerBlock.Breaker) {
            selection.put(uid,p);
            int count=0, load=0;
            for (var w:links.values()) if (w.source.equals(p) && l.hasChunkAt(w.target)) {
                boolean active=supplied(l,w.target,l.getBlockState(w.target).is(ModBlocks.SECURITY_DOOR));
                mark(l,player,w.target,active);
                count++;
                if (active) load+=cost(l,w.target);
            }
            player.sendOverlayMessage(Component.literal(count+" linked"+(button?"":String.format(Locale.ROOT,"  •  %.2f/%s",load/40.0,
                    state.is(ModBlocks.CREATIVE_BREAKER)?"Unlimited":state.getValue(MODE)==1 ? String.valueOf(BREAKER_LIMIT.get(l)) : String.valueOf(BREAKER_LIMIT.get(l)*EMERGENCY_CAPACITY.get(l)/100.0)))));
            return true;
        }
        if (!(door || state.getBlock() instanceof PowerBlock.Lamp || (!button && state.is(ModBlocks.PANEL)))) return false;
        if (door) p=ShowDoorBlock.base(p,state);
        var old=links.get(p);
        var source=selection.get(uid);
        boolean disconnect=player.isShiftKeyDown();
        if (old!=null && !disconnect) {
            mark(l,player,old.source,supplied(l,p,door));
            player.sendOverlayMessage(Component.literal(old.mode+" → "+old.source.toShortString()));
            if (old.mode==mode) return true;
            source=old.source;
        }
        if (!disconnect && (source==null || !l.hasChunkAt(source) ||
                !(button?l.getBlockState(source).is(ModBlocks.PANEL):l.getBlockState(source).getBlock() instanceof PowerBlock.Breaker))) {
            player.sendOverlayMessage(Component.literal(button?"Select a button panel first":"Select a breaker first"));
            return true;
        }
        var targets=door?((ShowDoorBlock)ModBlocks.SECURITY_DOOR).group(l,p,l.getBlockState(p)):List.of(p);
        for (var target:targets) if (!disconnect && !source.closerThan(target,CONNECTOR_RANGE.get(l)+.001)) {
            player.sendOverlayMessage(Component.literal("Outside connector range"));
            return true;
        }
        for (var target:targets) {
            if (disconnect) links.remove(target);
            else links.put(target,new Wire(source,target,mode));
            if (!button) supplied.remove(target);
            if (disconnect && !button) apply(l,target,supplied(l,target,door));
            if (button && old!=null) syncPanel(l,old.source);
        }
        if (button && !disconnect) syncPanel(l,source);
        setDirty();
        tick(l);
        player.sendOverlayMessage(Component.literal(disconnect?"Disconnected":mode+" → "+source.toShortString()));
        return true;
    }

    private boolean hasLights(ServerLevel l,BlockPos panel) {
        for (var w:buttons.values()) if (panel.equals(w.source) && l.hasChunkAt(w.target)
                && l.getBlockState(w.target).getBlock() instanceof PowerBlock.Lamp) return true;
        return false;
    }

    void syncPanel(ServerLevel l,BlockPos panel) {
        if (!l.hasChunkAt(panel)) return;
        var s=l.getBlockState(panel);
        if (!s.is(ModBlocks.PANEL)) return;
        boolean dim=hasLights(l,panel);
        if (s.getValue(PanelBlock.DIM)!=dim) l.setBlock(panel,s.setValue(PanelBlock.DIM,dim),Block.UPDATE_CLIENTS);
        for (var w:buttons.values()) if (panel.equals(w.source) && l.hasChunkAt(w.target)
                && l.getBlockState(w.target).getBlock() instanceof PowerBlock.Lamp)
            apply(l,w.target,supplied(l,w.target,false));
    }

    Set<BlockPos> doors(ServerLevel l,BlockPos panel) {
        var result=new HashSet<BlockPos>();
        for (var w:buttons.values()) if (panel.equals(w.source) && l.hasChunkAt(w.target)
                && l.getBlockState(w.target).is(ModBlocks.SECURITY_DOOR)) result.add(w.target);
        return result;
    }

    BlockPos panel(BlockPos target) {
        var w=buttons.get(target);
        return w==null?null:w.source;
    }

    void remove(ServerLevel l,BlockPos p) {
        var panel=panel(p);
        var removed=new ArrayList<BlockPos>();
        for (var w:wires()) if (w.source.equals(p) || w.target.equals(p)) {
            (w.mode==Mode.BUTTON?buttons:grid).remove(w.target);
            if (w.mode!=Mode.BUTTON) supplied.remove(w.target);
            if (!w.target.equals(p)) removed.add(w.target);
        }
        outages.remove(p);
        delays.remove(p);
        overload.remove(p);
        auto.remove(p);
        warned.remove(p);
        setDirty();
        if (panel!=null) syncPanel(l,panel);
        for (var target:removed) if (l.hasChunkAt(target))
            apply(l,target,supplied(l,target,l.getBlockState(target).is(ModBlocks.SECURITY_DOOR)));
    }

    private void apply(ServerLevel l,BlockPos p,boolean on) {
        var s=l.getBlockState(p);
        if (s.getBlock() instanceof PowerBlock.Lamp) {
            var panel=panel(p);
            if (panel!=null) on &= l.hasChunkAt(panel) && l.getBlockState(panel).is(ModBlocks.PANEL) && l.getBlockState(panel).getValue(LIT);
            if (s.getValue(LIT)!=on) l.setBlock(p,s.setValue(LIT,on),Block.UPDATE_CLIENTS);
        } else if (s.is(ModBlocks.PANEL) && !on && s.getValue(LIT)) {
            l.setBlock(p,s.setValue(LIT,false),Block.UPDATE_CLIENTS);
            syncPanel(l,p);
        } else if (s.is(ModBlocks.SECURITY_DOOR))
            ((ShowDoorBlock)s.getBlock()).update(l,p,ShowDoorBlock.Action.SYNC);
    }

    // Forty units per full device keep quarter costs and time multipliers exact.
    private int cost(ServerLevel l,BlockPos p) {
        var s=l.getBlockState(p);
        int factor=(WorldSettings.night(l)?BREAKER_NIGHT:BREAKER_DAY).get(l);
        if (s.is(ModBlocks.SECURITY_DOOR)) return factor*(s.getValue(OPEN)?DOOR_OPEN_COST:DOOR_CLOSED_COST).get(l);
        if (s.is(ModBlocks.PANEL)) return s.getValue(LIT)&&!hasLights(l,p)?factor*4:0;
        return s.getBlock() instanceof PowerBlock.Lamp && !s.getValue(DOWN) && s.getValue(LIT)?factor*4:0;
    }

    void toggle(ServerLevel l,BlockPos p,Player player) {
        var s=l.getBlockState(p);
        if (s.getBlock() instanceof PowerBlock.Lamp) {
            if (supplied(l,p,false)) l.setBlock(p,s.cycle(LIT),Block.UPDATE_CLIENTS);
            return;
        }
        if (s.getValue(MODE)==1) shutdown(l,p,false);
        else if (!delays.containsKey(p)) start(l,p);
        else player.sendSystemMessage(Component.literal("Breaker resetting"));
    }

    private void sound(ServerLevel l,BlockPos p,boolean start) {
        var sound=start?ModSounds.BREAKER_POWER_ON:ModSounds.BREAKER_POWER_OFF;
        l.playSound(null,p,sound,SoundSource.BLOCKS,1,1);
        int range=BREAKER_RELAY.get(l);
        for (var player:l.players()) {
            if (player.blockPosition().closerThan(p,16)) continue;
            for (var w:grid.values()) if (w.source.equals(p) && player.blockPosition().closerThan(w.target,range)) {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
                        net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                        SoundSource.BLOCKS,player.getX(),player.getY(),player.getZ(),1,1,l.getRandom().nextLong()));
                break;
            }
        }
    }

    private void start(ServerLevel l,BlockPos p) {
        sound(l,p,true);
        long ticks=BREAKER_RESTORE_SYNC.enabled(l)?51:20L*BREAKER_RESTORE.get(l);
        delays.put(p,new Delay(p,l.getGameTime()+ticks,true));
        setDirty();
    }

    private void shutdown(ServerLevel l,BlockPos p,boolean trip) {
        l.setBlock(p,l.getBlockState(p).setValue(MODE,trip?2:0),Block.UPDATE_CLIENTS);
        sound(l,p,false);
        outages.put(p,new Outage(p,Math.max(1,l.getGameTime()),trip));
        l.sendParticles(ParticleTypes.ELECTRIC_SPARK,p.getX()+.5,p.getY()+.5,p.getZ()+.5,22,.22,.22,.22,.08);
        long ticks=BREAKER_SYNC.enabled(l)?375:20L*BREAKER_COOLDOWN.get(l);
        delays.put(p,new Delay(p,l.getGameTime()+ticks,false));
        overload.remove(p);
        warned.remove(p);
        setDirty();
        for (var w:grid.values()) if (w.source.equals(p) && supplied.remove(w.target) && l.hasChunkAt(w.target))
            apply(l,w.target,false);
    }

    private void tick(ServerLevel l) {
        long now=l.getGameTime();
        for (var d:List.copyOf(delays.values())) if (now>=d.until && l.hasChunkAt(d.source)) {
            delays.remove(d.source);
            if (d.starting) outages.remove(d.source);
            var state=l.getBlockState(d.source);
            if (d.starting && state.getBlock() instanceof PowerBlock.Breaker)
                l.setBlock(d.source,state.setValue(MODE,1),Block.UPDATE_CLIENTS);
            setDirty();
        }
        boolean night=WorldSettings.night(l);
        if (night) auto.clear();
        var groups=new HashMap<BlockPos,List<Wire>>();
        for (var w:grid.values()) if (l.hasChunkAt(w.source) && l.hasChunkAt(w.target))
            groups.computeIfAbsent(w.source,k -> new ArrayList<>()).add(w);
        groups.forEach((source,links) -> {
            var breaker=l.getBlockState(source);
            if (!(breaker.getBlock() instanceof PowerBlock.Breaker)) return;
            int mode=breaker.getValue(MODE);
            boolean on=mode==1, creative=breaker.is(ModBlocks.CREATIVE_BREAKER);
            if (!night && mode==2 && BREAKER_AUTO_RESTORE.enabled(l) && !delays.containsKey(source) && auto.add(source))
                start(l,source);
            int limit=BREAKER_LIMIT.get(l)*40;
            if (!on) limit=limit*EMERGENCY_CAPACITY.get(l)/100;
            int load=0;
            // Give existing emergency consumers priority over newly connected devices.
            if (!on) links.sort(Comparator.comparing(w -> !supplied.contains(w.target)));
            for (var w:links) {
                var p=w.target;
                boolean active=switch (w.mode) {
                    case DAY -> on&&!night;
                    case NIGHT -> on&&night;
                    case EMERGENCY -> !on;
                    default -> on;
                };
                if (active && !on && !creative) {
                    int draw=cost(l,p);
                    var state=l.getBlockState(p);
                    if (state.getBlock() instanceof PowerBlock.Lamp && !state.getValue(DOWN) && !supplied.contains(p))
                        draw=4*(night?BREAKER_NIGHT:BREAKER_DAY).get(l);
                    active=load+draw<=limit;
                }
                boolean changed=active?supplied.add(p):supplied.remove(p);
                if (changed || (!active && (l.getBlockState(p).is(ModBlocks.SECURITY_DOOR)
                        ? !l.getBlockState(p).getValue(OPEN) : l.getBlockState(p).getValueOrElse(LIT,false)))) apply(l,p,active);
                if (active) load+=cost(l,p);
            }
            if (!on || creative) return;
            if (load*100>=limit*BREAKER_WARNING.get(l)) {
                if (warned.add(source)) {
                    if (BREAKER_BUZZ.enabled(l)) l.blockEvent(source,breaker.getBlock(),PowerBlock.Breaker.WARN,0);
                    for (var player:l.players()) if (player.blockPosition().closerThan(source,16))
                        player.sendOverlayMessage(Component.literal("Breaker load "+load*100/limit+"%"));
                    if (BREAKER_FLICKER.enabled(l)) for (var w:links) {
                        var s=l.getBlockState(w.target);
                        if (s.getBlock() instanceof PowerBlock.Lamp && s.getValue(LIT)) {
                            l.setBlock(w.target,s.setValue(LIT,false),Block.UPDATE_CLIENTS);
                            supplied.remove(w.target);
                        }
                    }
                }
            } else warned.remove(source);
            if (load<=limit) overload.remove(source);
            else if (now-overload.computeIfAbsent(source,k->now)>=20L*BREAKER_GRACE.get(l)) shutdown(l,source,true);
        });
    }
}
