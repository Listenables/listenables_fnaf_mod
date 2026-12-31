package project.listenables.fnaf.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

public final class ScareView {
    public static AnimatronicEntity actor;
    private static boolean black;

    static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            actor=null;
            black=false;
            if (client.level==null || client.player==null) return;
            int id=client.player.getId();
            for (var entity:client.level.entitiesForRendering()) {
                if (!(entity instanceof AnimatronicEntity a)) continue;
                if (a.scene()==id+1) actor=a;
                if (a.scene()==-id-10) black=true;
            }
        });
        HudElementRegistry.addLast(ListenableSFiveNightsAtFreddyS.id("scare"),(graphics, delta) -> {
            if (black) graphics.fill(0,0,graphics.guiWidth(),graphics.guiHeight(),0xff000000);
        });
    }
}
