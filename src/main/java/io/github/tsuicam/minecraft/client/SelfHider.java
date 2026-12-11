package io.github.tsuicam.minecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.render.VRRenderPass;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Decides when our own player body is hidden, and remembers which render states were hidden. */
public final class SelfHider {
    // Render states don't override equals/hashCode, so this is identity-based; weak so nothing leaks.
    private static final Set MARKED = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap()));

    private SelfHider() {
    }

    public static boolean shouldHide(Entity entity) {
        var config = TsuicamAddon.config();
        if (config == null || config.showAvatar) return false;
        if (entity == null || entity != Minecraft.getInstance().player) return false;
        return VisorAPI.clientState().renderPass() == VRRenderPass.THIRD_PERSON;
    }

    public static void mark(Object state) { MARKED.add(state); }

    public static void unmark(Object state) { MARKED.remove(state); }

    public static boolean isMarked(Object state) { return MARKED.contains(state); }
}
