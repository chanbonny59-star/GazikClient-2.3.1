package pl.gazikclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GazikHudEditorScreen extends Screen {
    private String drag = null;
    private int dx, dy;
    private static final int PANEL = 238;

    public GazikHudEditorScreen() { super(Text.literal("GazikClient - HUD")); }

    @Override
    protected void init() {
        int x = 18, y = 76, w = PANEL - 36, h = 22, gap = 27;
        addToggle("FPS", "fps", x, y, w, h);
        addToggle("Koordynaty", "coords", x, y + gap, w, h);
        addToggle("Keystrokes", "keys", x, y + gap * 2, w, h);
        addToggle("Ping", "ping", x, y + gap * 3, w, h);
        addToggle("Armor Status", "armor", x, y + gap * 4, w, h);
        addToggle("Low Fire", "fire", x, y + gap * 5 + 5, w, h);
        addToggle("Low Shield", "shield", x, y + gap * 6 + 5, w, h);

        addDrawableChild(ButtonWidget.builder(Text.literal("Resetuj pozycje"), b -> resetPositions())
            .dimensions(x, height - 68, w, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe  [ESC]"), b -> close())
            .dimensions(x, height - 39, w, 24).build());
    }

    private void addToggle(String label, String id, int x, int y, int w, int h) {
        ButtonWidget button = ButtonWidget.builder(toggleText(label, enabled(id)), b -> {
            setEnabled(id, !enabled(id));
            ClientConfig.save();
            b.setMessage(toggleText(label, enabled(id)));
        }).dimensions(x, y, w, h).build();
        addDrawableChild(button);
    }

    private boolean enabled(String id) {
        ClientConfig c = ClientConfig.get();
        return switch (id) {
            case "fps" -> c.showFps;
            case "coords" -> c.showCoords;
            case "keys" -> c.showKeystrokes;
            case "ping" -> c.showPing;
            case "armor" -> c.showArmorStatus;
            case "fire" -> c.lowFire;
            case "shield" -> c.lowShield;
            default -> false;
        };
    }

    private void setEnabled(String id, boolean value) {
        ClientConfig c = ClientConfig.get();
        switch (id) {
            case "fps" -> c.showFps = value;
            case "coords" -> c.showCoords = value;
            case "keys" -> c.showKeystrokes = value;
            case "ping" -> c.showPing = value;
            case "armor" -> c.showArmorStatus = value;
            case "fire" -> c.lowFire = value;
            case "shield" -> c.lowShield = value;
        }
    }

    private Text toggleText(String label, boolean on) {
        return Text.literal(label + "     " + (on ? "§aWŁĄCZONE" : "§7WYŁĄCZONE"));
    }

    private void resetPositions() {
        ClientConfig c = ClientConfig.get();
        c.fpsX = 8; c.fpsY = 8;
        c.coordsX = 8; c.coordsY = 28;
        c.keysX = 8; c.keysY = 55;
        c.pingX = 8; c.pingY = 124;
        c.armorX = 8; c.armorY = 148;
        ClientConfig.save();
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        // Dark, orange-accented client settings panel.
        ctx.fill(0, 0, PANEL, height, 0xF20D0D10);
        ctx.fill(0, 0, PANEL, 4, 0xFFFF7900);
        ctx.fill(PANEL, 0, PANEL + 1, height, 0xFF353238);
        ctx.drawTextWithShadow(textRenderer, Text.literal("🔥 GAZIKCLIENT"), 18, 18, 0xFFFF8A19);
        ctx.drawTextWithShadow(textRenderer, Text.literal("USTAWIENIA HUD"), 18, 43, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Włącz elementy po lewej"), 18, 62, 0xFFB7B7B7);

        ClientConfig c = ClientConfig.get();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (c.showFps) box(ctx, "FPS: " + mc.getCurrentFps(), c.fpsX, c.fpsY);
        if (c.showCoords && mc.player != null) {
            var p = mc.player.getBlockPos();
            box(ctx, "X " + p.getX() + "  Y " + p.getY() + "  Z " + p.getZ(), c.coordsX, c.coordsY);
        }
        if (c.showKeystrokes) {
            box(ctx, "W", c.keysX + 22, c.keysY);
            box(ctx, "A", c.keysX, c.keysY + 22);
            box(ctx, "S", c.keysX + 22, c.keysY + 22);
            box(ctx, "D", c.keysX + 44, c.keysY + 22);
        }
        if (c.showPing) box(ctx, "Ping", c.pingX, c.pingY);
        if (c.showArmorStatus) box(ctx, "Armor Status", c.armorX, c.armorY);
        ctx.drawTextWithShadow(textRenderer, Text.literal("PRZESUŃ ELEMENTY MYszKĄ"), PANEL + 18, 16, 0xFFFF8A19);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Chwyć element HUD i przeciągnij go w dowolne miejsce."), PANEL + 18, 31, 0xFFE0E0E0);
        super.render(ctx, mx, my, delta);
    }

    private void box(DrawContext ctx, String label, int x, int y) {
        int w = Math.max(34, textRenderer.getWidth(label) + 14);
        ctx.fill(x, y, x + w, y + 22, 0xDD151519);
        ctx.fill(x, y, x + w, y + 2, 0xFFFF7900);
        ctx.drawBorder(x, y, w, 22, 0xFFE6E6E6);
        ctx.drawTextWithShadow(textRenderer, label, x + 7, y + 7, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        if (button == 0) {
            ClientConfig c = ClientConfig.get();
            String[] ids = {"fps", "coords", "keys", "ping", "armor"};
            int[][] pos = {{c.fpsX,c.fpsY},{c.coordsX,c.coordsY},{c.keysX,c.keysY},{c.pingX,c.pingY},{c.armorX,c.armorY}};
            boolean[] on = {c.showFps,c.showCoords,c.showKeystrokes,c.showPing,c.showArmorStatus};
            for (int i = 0; i < ids.length; i++) {
                if (!on[i]) continue;
                int width = ids[i].equals("keys") ? 100 : 220;
                if (x >= pos[i][0] && x <= pos[i][0] + width && y >= pos[i][1] && y <= pos[i][1] + 70) {
                    drag = ids[i]; dx = (int)x - pos[i][0]; dy = (int)y - pos[i][1];
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (drag != null && button == 0) {
            ClientConfig c = ClientConfig.get();
            int nx = Math.max(0, Math.min(width - 80, (int)x - this.dx));
            int ny = Math.max(0, Math.min(height - 25, (int)y - this.dy));
            switch (drag) {
                case "fps" -> { c.fpsX = nx; c.fpsY = ny; }
                case "coords" -> { c.coordsX = nx; c.coordsY = ny; }
                case "keys" -> { c.keysX = nx; c.keysY = ny; }
                case "ping" -> { c.pingX = nx; c.pingY = ny; }
                case "armor" -> { c.armorX = nx; c.armorY = ny; }
            }
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 0 && drag != null) {
            drag = null;
            ClientConfig.save();
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
