package pl.cheaty;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 200, SIDE = 90, ROW = 36;
    private static final int ACCENT = 0xFFFF1E3C, ACCENT_2 = 0xFFFF7A00;
    private static final int BG = 0xF5070708, SIDEBAR = 0xFF140508;
    private static final int CARD = 0xFF180B0E, HOVER = 0xFF3A0F18;
    private static final int TEXT = 0xFFF1F1F6, MUTED = 0xFFA0757C;
    private static final String[] TABS = {"WALKA", "RENDER", "GRACZ"};
    private static final String[] COMMANDS = {"on", "off", "kit"};
    private static final String[] COMMAND_LABELS = {"Efekty ON", "Efekty OFF", "Kit"};

    private static int tab = 0;
    private final float[] knobs = new float[6];
    private long openedAt, lastFrame;
    private int dragging = -1;

    public MenuScreen() {
        super(Text.literal("Phantom Client"));
    }

    @Override
    protected void init() {
        Config c = Cheaty.config;
        knobs[0] = c.hitbox ? 1f : 0f;
        knobs[1] = c.tracers ? 1f : 0f;
        knobs[2] = c.playersOnly ? 1f : 0f;
        knobs[3] = c.autoDripstone ? 1f : 0f;
        knobs[4] = c.nameTags ? 1f : 0f;
        knobs[5] = c.noPush ? 1f : 0f;
        openedAt = lastFrame = Util.getMeasuringTimeMs();
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int contentX() { return left() + SIDE + 10; }
    private int contentW() { return W - SIDE - 20; }
    private int rowY(int row) { return top() + 34 + row * ROW; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void rounded(DrawContext ctx, int x, int y, int w, int h, int color) {
        int cut = Math.min(6, Math.min(w, h) / 3);
        for (int i = 0; i < cut; i++) {
            ctx.fill(x, y + i, x + w - cut + i, y + i + 1, color);
            ctx.fill(x + i + 1, y + h - 1 - i, x + w, y + h - i, color);
        }
        ctx.fill(x, y + cut, x + w, y + h - cut, color);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Config c = Cheaty.config;
        long now = Util.getMeasuringTimeMs();
        float step = Config.clamp((now - lastFrame) / 120f, 0f, 1f);
        lastFrame = now;
        knobs[0] += ((c.hitbox ? 1f : 0f) - knobs[0]) * step;
        knobs[1] += ((c.tracers ? 1f : 0f) - knobs[1]) * step;
        knobs[2] += ((c.playersOnly ? 1f : 0f) - knobs[2]) * step;
        knobs[3] += ((c.autoDripstone ? 1f : 0f) - knobs[3]) * step;
        knobs[4] += ((c.nameTags ? 1f : 0f) - knobs[4]) * step;
        knobs[5] += ((c.noPush ? 1f : 0f) - knobs[5]) * step;

        float open = Config.clamp((now - openedAt) / 180f, 0f, 1f);
        int slideIn = Math.round((1f - open) * (1f - open) * 20f);
        int x = left(), y = top();

        ctx.fill(0, 0, width, height, (int) (open * 150) << 24);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0f, slideIn, 0f);

        float pulse = 0.5f + 0.5f * (float) Math.sin(now / 220.0);
        for (int g = 5; g >= 2; g--) {
            int alpha = (int) ((10 + 22 * pulse) * (6 - g) / 2);
            rounded(ctx, x - g, y - g, W + 2 * g, H + 2 * g, (alpha << 24) | 0xFF1E3C);
        }
        rounded(ctx, x - 1, y - 1, W + 2, H + 2, mix(ACCENT, ACCENT_2, pulse));
        rounded(ctx, x, y, W, H, BG);
        ctx.fill(x + 1, y + 1, x + SIDE, y + H - 1, SIDEBAR);
        int shift = (int) ((now / 40) % 12);
        for (int i = 0; i < W - 8; i++) {
            ctx.fill(x + i, y, x + i + 1, y + 4, (i + shift) % 12 < 6 ? ACCENT : 0xFF000000);
        }
        int scan = y + 6 + (int) ((now / 14) % (H - 12));
        ctx.fill(x + SIDE, scan, x + W, scan + 1, 0x30FF1E3C);

        int jitter = now % 1400 < 120 ? (int) ((now / 30) % 5) - 2 : 0;
        ctx.drawTextWithShadow(textRenderer, "PHANTOM", x + 11 + jitter, y + 12, 0xFF00E5FF);
        ctx.drawTextWithShadow(textRenderer, "PHANTOM", x + 13 - jitter, y + 12, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "PHANTOM", x + 12, y + 12, TEXT);
        ctx.drawTextWithShadow(textRenderer, "1.21.4", x + 12, y + 23, MUTED);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 46 + i * 24;
            boolean hover = inside(mouseX, mouseY, x + 6, ty, SIDE - 12, 20);
            if (i == tab || hover) rounded(ctx, x + 6, ty, SIDE - 12, 20, i == tab ? HOVER : CARD);
            if (i == tab) ctx.fill(x + 6, ty, x + 10, ty + 20, ACCENT);
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 16, ty + 6, i == tab ? TEXT : MUTED);
        }

        ctx.drawTextWithShadow(textRenderer, TABS[tab], contentX(), y + 14, TEXT);
        if (tab == 0) {
            toggle(ctx, 0, "Hitbox", "Większe cele", knobs[0], mouseX, mouseY);
            slider(ctx, 1, "Powiększenie", String.format("%.2f", c.expand), c.expand);
            toggle(ctx, 2, "Auto Dripstone", "Otwiera klapę sam", knobs[3], mouseX, mouseY);
        } else if (tab == 1) {
            toggle(ctx, 0, "Tracery", "Linie do celów", knobs[1], mouseX, mouseY);
            slider(ctx, 1, "Zasięg", Integer.toString(Math.round(c.range)), (c.range - 16f) / 240f);
            toggle(ctx, 2, "Name Tags", "Nick, życie, dystans", knobs[4], mouseX, mouseY);
        } else {
            toggle(ctx, 0, "No Push", "Nikt cię nie przepycha", knobs[5], mouseX, mouseY);
            toggle(ctx, 1, "Tylko gracze", "Pomija moby", knobs[2], mouseX, mouseY);
            for (int i = 0; i < COMMANDS.length; i++) {
                int bx = contentX() + i * 71;
                boolean hover = inside(mouseX, mouseY, bx, rowY(2), 68, 30);
                rounded(ctx, bx, rowY(2), 68, 30, hover ? ACCENT : CARD);
                ctx.drawCenteredTextWithShadow(textRenderer, COMMAND_LABELS[i], bx + 34, rowY(2) + 11, TEXT);
            }
        }

        String hint = tab == 2 ? "Wymaga włączonych cheatów" : "P lub Esc zamyka";
        ctx.drawTextWithShadow(textRenderer, hint, contentX(), y + H - 16, MUTED);
        ctx.getMatrices().pop();
    }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private void toggle(DrawContext ctx, int row, String name, String info, float knob, int mx, int my) {
        int x = contentX(), y = rowY(row), w = contentW();
        rounded(ctx, x, y, w, 30, inside(mx, my, x, y, w, 30) ? HOVER : CARD);
        ctx.fill(x, y, x + 2, y + 30, knob > 0.5f ? ACCENT : 0xFF3D2328);
        ctx.drawTextWithShadow(textRenderer, name, x + 8, y + 5, TEXT);
        ctx.drawTextWithShadow(textRenderer, info, x + 8, y + 17, MUTED);
        int sx = x + w - 36;
        rounded(ctx, sx, y + 8, 28, 14, mix(0xFF3D2328, ACCENT, Config.clamp(knob, 0f, 1f)));
        rounded(ctx, sx + 2 + Math.round(14 * knob), y + 10, 10, 10, TEXT);
    }

    private void slider(DrawContext ctx, int row, String name, String value, float amount) {
        int x = contentX(), y = rowY(row), w = contentW();
        rounded(ctx, x, y, w, 30, CARD);
        ctx.drawTextWithShadow(textRenderer, name, x + 8, y + 5, TEXT);
        ctx.drawTextWithShadow(textRenderer, value, x + w - 8 - textRenderer.getWidth(value), y + 5, ACCENT_2);
        int start = x + 8, len = w - 16;
        int pos = start + Math.round(len * Config.clamp(amount, 0f, 1f));
        ctx.fill(start, y + 20, start + len, y + 23, 0xFF3D2328);
        ctx.fill(start, y + 20, pos, y + 23, ACCENT);
        rounded(ctx, pos - 4, y + 17, 8, 9, TEXT);
    }

    private void slide(double mx) {
        float v = Config.clamp((float) ((mx - contentX() - 8) / (contentW() - 16)), 0f, 1f);
        if (dragging == 0) Cheaty.config.expand = v;
        if (dragging == 1) Cheaty.config.range = 16f + v * 240f;
    }

    private void runCommand(String name) {
        if (client == null || client.player == null) {
            Cheaty.LOG.warn("No player, command skipped");
            return;
        }
        client.player.networkHandler.sendChatCommand("function cheaty:" + name);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left() + 6, top() + 46 + i * 24, SIDE - 12, 20)) {
                tab = i;
                dragging = -1;
                return true;
            }
        }
        Config c = Cheaty.config;
        if (tab == 2) {
            for (int i = 0; i < COMMANDS.length; i++) {
                if (inside(mx, my, contentX() + i * 71, rowY(2), 68, 30)) {
                    runCommand(COMMANDS[i]);
                    return true;
                }
            }
        }
        for (int row = 0; row < 3; row++) {
            if (!inside(mx, my, contentX(), rowY(row), contentW(), 30)) continue;
            if (tab == 2) {
                if (row == 0) c.noPush = !c.noPush;
                else if (row == 1) c.playersOnly = !c.playersOnly;
                else return false;
            } else if (row == 1) {
                dragging = tab;
                slide(mx);
            } else if (tab == 0) {
                if (row == 0) c.hitbox = !c.hitbox;
                else c.autoDripstone = !c.autoDripstone;
            } else {
                if (row == 0) c.tracers = !c.tracers;
                else c.nameTags = !c.nameTags;
            }
            return true;
        }
        return false;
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
        if (keyCode == Cheaty.MENU_KEY) {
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
