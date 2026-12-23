package net.yezon.theabyss.possession.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.yezon.theabyss.platform.Dist;
import net.yezon.theabyss.platform.event.EventPriority;
import net.yezon.theabyss.platform.event.SubscribeEvent;
import net.yezon.theabyss.platform.event.EventBusSubscriber;
import net.yezon.theabyss.platform.client.event.RenderFrameEvent;
import net.yezon.theabyss.platform.client.event.RenderGuiEvent;
import net.yezon.theabyss.TheabyssMod;

@EventBusSubscriber(modid = TheabyssMod.MODID, value = Dist.CLIENT)
public final class PossessionHud {
    private static Entity swappedOut;

    private PossessionHud() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiPre(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCameraEntity();
        if (mc.player == null || camera == null || camera == mc.player) {
            return;
        }
        if (PossessionClient.ownsCamera(camera)) {
            swappedOut = camera;
            mc.gameRenderer.mainCamera().setEntity(mc.player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGuiPost(RenderGuiEvent.Post event) {
        restore();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        restore();
    }

    private static void restore() {
        if (swappedOut != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getCameraEntity() == mc.player && PossessionClient.ownsCamera(swappedOut) && swappedOut.level() == mc.level) {
                mc.gameRenderer.mainCamera().setEntity(swappedOut);
            }
            swappedOut = null;
        }
    }
}
