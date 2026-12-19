package dev.nexus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class NexusClient implements ClientModInitializer {
    private static final MinecraftClient MC = MinecraftClient.getInstance();
    private static final Properties CONFIG = new Properties();
    private static final Path CONFIG_PATH = MC.runDirectory.toPath().resolve("config/nexus.properties");

    private static KeyBinding toggleHud;
    private static boolean hudEnabled = true;
    private static int cps = 0;
    private static long cpsWindowStart = System.currentTimeMillis();
    private static int cpsCurrent = 0;

    private static boolean showFps, showPing, showCoords, showKeystrokes, showCps;
    private static int accent, background, textColor, x, y;
    private static float scale;
    private static int alpha;

    @Override
    public void onInitializeClient() {
        loadConfig();
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.nexus.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
            "category.nexus"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.wasPressed()) hudEnabled = !hudEnabled;
            if (client.player != null && client.options.attackKey.wasPressed()) {
                cpsCurrent++;
                cps++;
            }
            long now = System.currentTimeMillis();
            if (now - cpsWindowStart >= 1000) {
                cps = cpsCurrent;
                cpsCurrent = 0;
                cpsWindowStart = now;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!hudEnabled || MC.player == null || MC.options.hudHidden) return;
            renderHud(drawContext);
        });
    }

    private static void loadConfig() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.notExists(CONFIG_PATH)) {
                CONFIG.setProperty("hud.fps", "true");
                CONFIG.setProperty("hud.ping", "true");
                CONFIG.setProperty("hud.coords", "true");
                CONFIG.setProperty("hud.keystrokes", "true");
                CONFIG.setProperty("hud.cps", "true");
                CONFIG.setProperty("hud.x", "8");
                CONFIG.setProperty("hud.y", "8");
                CONFIG.setProperty("hud.scale", "1.0");
                CONFIG.setProperty("hud.alpha", "175");
                CONFIG.setProperty("color.accent", "65B8FF");
                CONFIG.setProperty("color.background", "10131B");
                CONFIG.setProperty("color.text", "F2F5FA");
                saveConfig();
            } else {
                try (var in = Files.newInputStream(CONFIG_PATH)) { CONFIG.load(in); }
            }
        } catch (IOException ignored) {}

        showFps = bool("hud.fps", true);
        showPing = bool("hud.ping", true);
        showCoords = bool("hud.coords", true);
        showKeystrokes = bool("hud.keystrokes", true);
        showCps = bool("hud.cps", true);
        x = integer("hud.x", 8);
        y = integer("hud.y", 8);
        scale = Math.max(0.6f, Math.min(2.0f, decimal("hud.scale", 1.0f)));
        alpha = Math.max(40, Math.min(255, integer("hud.alpha", 175)));
        accent = color("color.accent", 0x65B8FF);
        background = color("color.background", 0x10131B);
        textColor = color("color.text", 0xF2F5FA);
    }

    private static void saveConfig() {
        try (var out = Files.newOutputStream(CONFIG_PATH)) {
            CONFIG.store(out, "NEXUS Client settings. Restart Minecraft after editing.");
        } catch (IOException ignored) {}
    }

    private static boolean bool(String k, boolean d) { return Boolean.parseBoolean(CONFIG.getProperty(k, String.valueOf(d))); }
    private static int integer(String k, int d) { try { return Integer.parseInt(CONFIG.getProperty(k)); } catch (Exception e) { return d; } }
    private static float decimal(String k, float d) { try { return Float.parseFloat(CONFIG.getProperty(k)); } catch (Exception e) { return d; } }
    private static int color(String k, int d) { try { return Integer.parseInt(CONFIG.getProperty(k, ""), 16); } catch (Exception e) { return d; } }

    private static void renderHud(DrawContext ctx) {
        int sx = x, sy = y;
        int line = (int)(13 * scale);
        int pad = (int)(7 * scale);
        int width = (int)(118 * scale);
        int rows = (showFps ? 1 : 0) + (showPing ? 1 : 0) + (showCps ? 1 : 0) + (showCoords ? 1 : 0);
        int height = pad * 2 + rows * line + (showKeystrokes ? (int)(60 * scale) : 0) + (int)(17 * scale);
        int bg = (alpha << 24) | (background & 0xFFFFFF);
        int ac = 0xFF000000 | accent;
        int tc = 0xFF000000 | textColor;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(sx, sy, 0);
        ctx.getMatrices().scale(scale, scale, 1.0f);
        ctx.fill(0, 0, 118, Math.max(35, height), bg);
        ctx.fill(0, 0, 118, 2, ac);
        ctx.drawText(MC.textRenderer, Text.literal("N E X U S"), 7, 6, ac, false);

        int rowY = 21;
        if (showFps) rowY = row(ctx, "FPS", String.valueOf(MC.getCurrentFps()), rowY, tc, ac);
        if (showPing) {
            int ping = -1;
            if (MC.getNetworkHandler() != null && MC.player != null) {
                var entry = MC.getNetworkHandler().getPlayerListEntry(MC.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            rowY = row(ctx, "PING", ping < 0 ? "--" : ping + " ms", rowY, tc, ac);
        }
        if (showCps) rowY = row(ctx, "CPS", String.valueOf(cps), rowY, tc, ac);
        if (showCoords && MC.player != null) {
            var p = MC.player.getBlockPos();
            rowY = row(ctx, "XYZ", p.getX() + " " + p.getY() + " " + p.getZ(), rowY, tc, ac);
        }
        if (showKeystrokes) {
            rowY += 2;
            int baseX = 7, keyY = rowY;
            key(ctx, "W", baseX + 28, keyY, MC.options.forwardKey.isPressed(), ac, tc);
            key(ctx, "A", baseX, keyY + 20, MC.options.leftKey.isPressed(), ac, tc);
            key(ctx, "S", baseX + 28, keyY + 20, MC.options.backKey.isPressed(), ac, tc);
            key(ctx, "D", baseX + 56, keyY + 20, MC.options.rightKey.isPressed(), ac, tc);
            key(ctx, "JUMP", baseX, keyY + 40, MC.options.jumpKey.isPressed(), ac, tc, 84, 15);
        }
        ctx.getMatrices().pop();
    }

    private static int row(DrawContext ctx, String label, String value, int y, int tc, int ac) {
        ctx.drawText(MC.textRenderer, Text.literal(label), 7, y, 0xFF9AA5B5, false);
        int w = MC.textRenderer.getWidth(value);
        ctx.drawText(MC.textRenderer, Text.literal(value), 111 - w, y, tc, false);
        return y + 13;
    }

    private static void key(DrawContext ctx, String label, int x, int y, boolean down, int ac, int tc) {
        key(ctx, label, x, y, down, ac, tc, 24, 17);
    }

    private static void key(DrawContext ctx, String label, int x, int y, boolean down, int ac, int tc, int w, int h) {
        ctx.fill(x, y, x + w, y + h, down ? ac : 0xFF252B38);
        int tw = MC.textRenderer.getWidth(label);
        ctx.drawText(MC.textRenderer, Text.literal(label), x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF10131B : tc, false);
    }
}
