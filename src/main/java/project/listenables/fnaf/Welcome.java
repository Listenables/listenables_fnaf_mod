package project.listenables.fnaf;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Welcome extends SavedData {
    private static final SavedDataType<Welcome> TYPE = new SavedDataType<>(
            ListenableSFiveNightsAtFreddyS.id("welcomed_players"), Welcome::new,
            Codec.STRING.listOf().fieldOf("players").codec().xmap(ids -> {
                var data = new Welcome();
                data.seen.addAll(ids);
                return data;
            }, data -> List.copyOf(data.seen)), null);

    private final Set<String> seen = new HashSet<>();

    static void show(ServerPlayer player, boolean replay) {
        var data = player.level().getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
        String id = player.getUUID().toString();
        if (!replay && data.seen.contains(id)) return;
        player.sendSystemMessage(Component.translatable("message.listenables_fnaf.join"));
        if (data.seen.add(id)) data.setDirty();
    }
}
