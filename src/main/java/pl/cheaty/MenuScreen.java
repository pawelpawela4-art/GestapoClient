package pl.cheaty;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 340, H = 266, SIDE = 84, ROW = 31, ROW_H = 27;
    private static final int RED = 0xFFFF1E3C, TEXT = 0xFFF1F1F6, MUTED = 0xFFA0757C;
    private static final String[] TABS = {"WALKA", "RENDER", "GRACZ", "GUI"};
    private static final String[] COLOR_NAMES = {"Tęcza", "Czerwony", "Fioletowy", "Cyjan", "Zielony"};
    private static final int[] COLORS = {0, RED, 0xFFA855F7, 0xFF22D3EE, 0xFF4ADE80};
    private static final Module[][] MODULES = {
            {Module.HITBOX, Module.AUTO_DRIPSTONE, Module.FAST_PLACE, Module.AIR_STUCK},
            {Module.TRACERS, Module.NAME_TAGS, Module.ESP, Module.BLOCK_ESP},
            {Module.NO_PUSH, Module.PLAYERS_ONLY, Module.ANTY_WLOTKA, Module.COBWEB_PLACER, Module.CRYSTAL_OPTIMIZER, Module.ANTY_KOSTKA},
            {Module.TRANSPARENT, Module.ARRAY_LIST, Module.CHAT_FILTER}
    };
    private static final String[] COMMANDS = {"on", "off", "kit"};
    private static final String[] COMMAND_LABELS = {"Efekty ON", "Efekty OFF", "Kit"};

    private static int tab = 0;
    private Module binding;
    private boolean dragging;

    public MenuScreen() {
        super(Text.literal("Phantom Client"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int contentX() { return left() + SIDE + 8; }
    private int contentW() { return W - SIDE - 16; }
    private int rowY(int row) { return top() + 30 + row * ROW; }
    private int extraRow() { return MODULES[tab].length; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int color(int index) {
        int choice = Cheaty.config.color;
        if (choice != 0) return COLORS[choice];
        float hue = ((Util.getMeasuringTimeMs() % 4000) / 4000f + index * 0.12f) % 1f;
        return 0xFF000000 | MathHelper.hsvToRgb(hue, 0.85f, 1f);
    }

    private static void border(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y + 1, x + 1, y + h - 1, color);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private void card(DrawContext ctx, int x, int y, int w, int h, int index, boolean hover) {
        if (Cheaty.config.transparent) {
            ctx.fill(x, y, x + w, y + h, hover ? 0x50FFFFFF : 0x30000000);
            border(ctx, x, y, w, h, color(index));
        } else {
            ctx.fill(x, y, x + w, y + h, hover ? 0xFF3A0F18 : 0xFF180B0E);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Config c = Cheaty.config;
        int x = left(), y = top();
        if (c.transparent) {
            ctx.fill(x, y, x + W, y + H, 0x40000000);
        } else {
            ctx.fill(0, 0, width, height, 0x99000000);
            ctx.fill(x, y, x + W, y + H, 0xF5070708);
        }
        border(ctx, x - 1, y - 1, W + 2, H + 2, c.transparent ? color(0) : RED);

        ctx.drawTextWithShadow(textRenderer, "PHANTOM", x + 10, y + 10, color(1));
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 30 + i * 24;
            card(ctx, x + 6, ty, SIDE - 12, 20, i, i == tab || inside(mouseX, mouseY, x + 6, ty, SIDE - 12, 20));
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 14, ty + 6, i == tab ? TEXT : MUTED);
        }
        ctx.drawTextWithShadow(textRenderer, TABS[tab], contentX(), y + 12, TEXT);

        for (int row = 0; row < MODULES[tab].length; row++) {
            Module module = MODULES[tab][row];
            int rx = contentX(), ry = rowY(row), w = contentW();
            card(ctx, rx, ry, w, ROW_H, row, inside(mouseX, mouseY, rx, ry, w, ROW_H));
            ctx.drawTextWithShadow(textRenderer, module.label, rx + 8, ry + 10, TEXT);

            int sx = rx + w - 32;
            ctx.fill(sx, ry + 7, sx + 26, ry + 20, module.isOn() ? color(row) : 0xFF3D2328);
            int knob = module.isOn() ? sx + 15 : sx + 2;
            ctx.fill(knob, ry + 9, knob + 9, ry + 18, TEXT);

            border(ctx, rx + w - 96, ry + 5, 58, 17, binding == module ? color(row) : 0xFF5A4448);
            ctx.drawCenteredTextWithShadow(textRenderer, bindName(module), rx + w - 67, ry + 10, MUTED);
        }

        int ey = rowY(extraRow()), ex = contentX(), ew = contentW();
        if (tab == 0) {
            slider(ctx, ey, "Powiększenie: " + String.format("%.2f", c.expand), c.expand);
        } else if (tab == 1) {
            slider(ctx, ey, "Zasięg: " + Math.round(c.range), (c.range - 16f) / 240f);
        } else if (tab == 2) {
            int bw = (ew - 8) / 3;
            for (int i = 0; i < COMMANDS.length; i++) {
                int bx = ex + i * (bw + 4);
                card(ctx, bx, ey, bw, ROW_H, i + 2, inside(mouseX, mouseY, bx, ey, bw, ROW_H));
                ctx.drawCenteredTextWithShadow(textRenderer, COMMAND_LABELS[i], bx + bw / 2, ey + 10, TEXT);
            }
        } else {
            card(ctx, ex, ey, ew, ROW_H, 1, inside(mouseX, mouseY, ex, ey, ew, ROW_H));
            ctx.drawTextWithShadow(textRenderer, "Kolor ramek: " + COLOR_NAMES[c.color], ex + 8, ey + 10, color(1));
        }

        String hint = binding != null ? "Naciśnij klawisz (Delete usuwa)" : "Kliknij BIND, aby przypisać klawisz";
        ctx.drawTextWithShadow(textRenderer, hint, contentX(), y + H - 14, MUTED);
    }

    private String bindName(Module module) {
        if (binding == module) return "...";
        Integer key = Cheaty.config.binds.get(module.name());
        if (key == null) return "BIND";
        String name = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        return textRenderer.trimToWidth(name, 54);
    }

    private void slider(DrawContext ctx, int y, String label, float amount) {
        int x = contentX(), w = contentW();
        card(ctx, x, y, w, ROW_H, 4, false);
        ctx.drawTextWithShadow(textRenderer, label, x + 8, y + 5, TEXT);
        int start = x + 8, len = w - 16;
        int pos = start + Math.round(len * Config.clamp(amount, 0f, 1f));
        ctx.fill(start, y + 18, start + len, y + 21, 0xFF3D2328);
        ctx.fill(start, y + 18, pos, y + 21, color(4));
        ctx.fill(pos - 3, y + 15, pos + 3, y + 24, TEXT);
    }

    private void slide(double mx) {
        float v = Config.clamp((float) ((mx - contentX() - 8) / (contentW() - 16)), 0f, 1f);
        if (tab == 0) Cheaty.config.expand = v;
        if (tab == 1) Cheaty.config.range = 16f + v * 240f;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left() + 6, top() + 30 + i * 24, SIDE - 12, 20)) {
                tab = i;
                binding = null;
                dragging = false;
                return true;
            }
        }
        for (int row = 0; row < MODULES[tab].length; row++) {
            int rx = contentX(), ry = rowY(row), w = contentW();
            if (!inside(mx, my, rx, ry, w, ROW_H)) continue;
            if (inside(mx, my, rx + w - 96, ry + 5, 58, 17)) {
                binding = MODULES[tab][row];
            } else {
                binding = null;
                MODULES[tab][row].toggle();
            }
            return true;
        }
        int ey = rowY(extraRow()), ex = contentX(), ew = contentW();
        if (tab == 0 && inside(mx, my, ex, rowY(extraRow() + 1), ew, ROW_H)) {
            Cheaty.config.hitboxColor = (Cheaty.config.hitboxColor + 1) % COLOR_NAMES.length;
            return true;
        }
        if (!inside(mx, my, ex, ey, ew, ROW_H)) return false;
        if (tab == 0 || tab == 1) {
            dragging = true;
            slide(mx);
        } else if (tab == 2) {
            int bw = (ew - 8) / 3;
            for (int i = 0; i < COMMANDS.length; i++) {
                if (inside(mx, my, ex + i * (bw + 4), ey, bw, ROW_H) && client != null && client.player != null) {
                    client.player.networkHandler.sendChatCommand("function cheaty:" + COMMANDS[i]);
                }
            }
        } else {
            Cheaty.config.color = (Cheaty.config.color + 1) % COLOR_NAMES.length;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return false;
        slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                Cheaty.config.binds.remove(binding.name());
            } else if (keyCode != GLFW.GLFW_KEY_ESCAPE && keyCode != Cheaty.MENU_KEY && keyCode > 0) {
                Cheaty.config.binds.put(binding.name(), keyCode);
            }
            binding = null;
            return true;
        }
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
