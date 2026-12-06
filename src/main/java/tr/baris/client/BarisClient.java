package tr.baris.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public class BarisClient implements ClientModInitializer {

    private static final int SIZE = 22;
    private static final int GAP = 2;
    private static final int X0 = 6;
    private static final int Y0 = 6;

    private static final int BG_IDLE = 0x80000000;
    private static final int BG_DOWN = 0xC0FFFFFF;
    private static final int TX_IDLE = 0xFFFFFFFF;
    private static final int TX_DOWN = 0xFF000000;

    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.barisclient.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.barisclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new BarisMenu());
                }
            }
        });

        HudRenderCallback.EVENT.register(BarisClient::renderHud);

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            try {
                Path marker = FabricLoader.getInstance().getConfigDir().resolve("barisclient.applied");
                if (Files.exists(marker)) return;
                applyFpsSettings(client);
                Files.writeString(marker, "1");
            } catch (Exception ignored) {
            }
        });
    }

    public static void applyFpsSettings(MinecraftClient client) {
        if (client == null) return;
        GameOptions o = client.options;
        o.getMaxFps().setValue(260);
        o.getEnableVsync().setValue(false);
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getBiomeBlendRadius().setValue(1);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEntityShadows().setValue(false);
        o.getMipmapLevels().setValue(2);
        o.write();
    }

    private static boolean key(long w, int k) {
        return GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS;
    }

    private static boolean mouse(long w, int b) {
        return GLFW.glfwGetMouseButton(w, b) == GLFW.GLFW_PRESS;
    }

    private static void box(DrawContext ctx, String label, int x, int y, int w, int h, boolean down) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ctx.fill(x, y, x + w, y + h, down ? BG_DOWN : BG_IDLE);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + (h - 8) / 2, down ? TX_DOWN : TX_IDLE);
    }

    private static void renderHud(DrawContext ctx, net.minecraft.client.render.RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.player == null) return;

        int step = SIZE + GAP;
        int full = SIZE * 3 + GAP * 2;
        int half = (full - GAP) / 2;
        int x = X0;
        int y = Y0;

        if (Config.showKeys) {
            long w = mc.getWindow().getHandle();
            boolean free = mc.currentScreen == null;

            boolean q = free && key(w, GLFW.GLFW_KEY_Q);
            boolean wk = free && key(w, GLFW.GLFW_KEY_W);
            boolean e = free && key(w, GLFW.GLFW_KEY_E);
            boolean a = free && key(w, GLFW.GLFW_KEY_A);
            boolean s = free && key(w, GLFW.GLFW_KEY_S);
            boolean d = free && key(w, GLFW.GLFW_KEY_D);
            boolean shift = free && (key(w, GLFW.GLFW_KEY_LEFT_SHIFT) || key(w, GLFW.GLFW_KEY_RIGHT_SHIFT));
            boolean space = free && key(w, GLFW.GLFW_KEY_SPACE);
            boolean lmb = free && mouse(w, GLFW.GLFW_MOUSE_BUTTON_LEFT);
            boolean rmb = free && mouse(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT);

            box(ctx, "Q", x, y, SIZE, SIZE, q);
            box(ctx, "W", x + step, y, SIZE, SIZE, wk);
            box(ctx, "E", x + step * 2, y, SIZE, SIZE, e);

            y += step;
            box(ctx, "A", x, y, SIZE, SIZE, a);
            box(ctx, "S", x + step, y, SIZE, SIZE, s);
            box(ctx, "D", x + step * 2, y, SIZE, SIZE, d);

            y += step;
            box(ctx, "LMB", x, y, half, SIZE, lmb);
            box(ctx, "RMB", x + half + GAP, y, half, SIZE, rmb);

            y += step;
            box(ctx, "SHIFT", x, y, full, SIZE, shift);

            y += step;
            box(ctx, "SPACE", x, y, full, SIZE, space);

            y += step;
        }

        if (Config.showFps) {
            ctx.drawTextWithShadow(mc.textRenderer, mc.getCurrentFps() + " FPS", x, y + 2, 0xFFFFFFFF);
        }
    }
}
