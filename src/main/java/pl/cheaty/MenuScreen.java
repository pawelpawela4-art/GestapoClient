package pl.cheaty;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 220, H = 206, ROW = 28;
    private static final int ACCENT = 0xFF8B5CF6;
    private int dragging = -1;

    public MenuScreen() {
        super(Text.literal("Cheaty"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int rowY(int row) { return top() + 30 + row * ROW; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Config c = Cheaty.config;
        int x = left(), y = top();
        ctx.fill(0, 0, width, height, 0x88000000);
        ctx.fill(x - 1, y - 1, x + W + 1, y + H + 1, ACCENT);
        ctx.fill(x, y, x + W, y + H, 0xF0141420);
        ctx.fillGradient(x, y, x + W, y + 22, ACCENT, 0xFF4C1D95);
        ctx.drawCenteredTextWithShadow(textRenderer, "CHEATY 1.21.4", width / 2, y + 7, 0xFFFFFFFF);

        toggle(ctx, 0, "Hitbox", c.hitbox, mouseX, mouseY);
        slider(ctx, 1, String.format("Powiększenie: %.2f", c.expand), c.expand);
        toggle(ctx, 2, "Tracery", c.tracers, mouseX, mouseY);
        slider(ctx, 3, "Zasięg tracerów: " + Math.round(c.range), (c.range - 16f) / 240f);
        toggle(ctx, 4, "Tylko gracze", c.playersOnly, mouseX, mouseY);
        command(ctx, 0, "Efekty ON", mouseX, mouseY);
        command(ctx, 1, "Efekty OFF", mouseX, mouseY);
        command(ctx, 2, "Kit", mouseX, mouseY);
    }

    private int commandAt(double mx, double my) {
        int y = rowY(5);
        if (my < y || my >= y + 22) return -1;
        for (int i = 0; i < 3; i++) {
            int x = left() + 10 + i * 68;
            if (mx >= x && mx < x + 64) return i;
        }
        return -1;
    }

    private void command(DrawContext ctx, int i, String label, int mx, int my) {
        int x = left() + 10 + i * 68, y = rowY(5);
        ctx.fill(x, y, x + 64, y + 22, commandAt(mx, my) == i ? ACCENT : 0xFF2A2A40);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + 32, y + 7, 0xFFFFFFFF);
    }

    private void toggle(DrawContext ctx, int row, String label, boolean on, int mx, int my) {
        int x = left() + 10, y = rowY(row);
        ctx.fill(x, y, x + W - 20, y + 22, rowAt(mx, my) == row ? 0xFF2A2A40 : 0xFF1E1E2E);
        ctx.drawTextWithShadow(textRenderer, label, x + 8, y + 7, 0xFFFFFFFF);
        int sx = x + W - 56;
        ctx.fill(sx, y + 5, sx + 28, y + 17, on ? ACCENT : 0xFF555566);
        int knob = on ? sx + 18 : sx + 2;
        ctx.fill(knob, y + 7, knob + 8, y + 15, 0xFFFFFFFF);
    }

    private void slider(DrawContext ctx, int row, String label, float value) {
        int x = left() + 10, y = rowY(row);
        ctx.fill(x, y, x + W - 20, y + 22, 0xFF1E1E2E);
        ctx.drawTextWithShadow(textRenderer, label, x + 8, y + 4, 0xFFCCCCDD);
        int start = x + 8, len = W - 36;
        int pos = start + Math.round(len * Config.clamp(value, 0f, 1f));
        ctx.fill(start, y + 16, start + len, y + 18, 0xFF555566);
        ctx.fill(start, y + 16, pos, y + 18, ACCENT);
        ctx.fill(pos - 2, y + 13, pos + 2, y + 21, 0xFFFFFFFF);
    }

    private int rowAt(double mx, double my) {
        if (mx < left() + 10 || mx > left() + W - 10) return -1;
        for (int i = 0; i < 5; i++) {
            if (my >= rowY(i) && my < rowY(i) + 22) return i;
        }
        return -1;
    }

    private void slide(double mx) {
        float v = Config.clamp((float) ((mx - left() - 18) / (W - 36)), 0f, 1f);
        if (dragging == 1) Cheaty.config.expand = v;
        if (dragging == 3) Cheaty.config.range = 16f + v * 240f;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int cmd = commandAt(mx, my);
        if (cmd >= 0) {
            if (client != null && client.player != null) {
                String[] names = {"on", "off", "kit"};
                client.player.networkHandler.sendChatCommand("function cheaty:" + names[cmd]);
            } else {
                Cheaty.LOG.warn("No player, command skipped");
            }
            return true;
        }
        Config c = Cheaty.config;
        switch (rowAt(mx, my)) {
            case 0 -> c.hitbox = !c.hitbox;
            case 1 -> { dragging = 1; slide(mx); }
            case 2 -> c.tracers = !c.tracers;
            case 3 -> { dragging = 3; slide(mx); }
            case 4 -> c.playersOnly = !c.playersOnly;
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging < 0) return false;
        slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -1;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Cheaty.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        Cheaty.config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
