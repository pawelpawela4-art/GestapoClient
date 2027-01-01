package pl.cheaty;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Cheaty implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("cheaty");
    public static Config config = new Config();
    public static final int MENU_KEY = GLFW.GLFW_KEY_P;
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        // Vanilla uses P for Social Interactions, so free the key.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (client.options.socialInteractionsKey.matchesKey(MENU_KEY, 0)) {
                client.options.socialInteractionsKey.setBoundKey(InputUtil.UNKNOWN_KEY);
                KeyBinding.updateKeysByCode();
                client.options.write();
            }
        });

        // P is read straight from the window, so key binding conflicts cannot block it.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = InputUtil.isKeyPressed(client.getWindow().getHandle(), MENU_KEY);
            if (down && !wasDown && client.player != null && client.currentScreen == null) {
                client.setScreen(new MenuScreen());
            }
            wasDown = down;
            AutoDripstone.tick(client);
            fastPlace(client);
            handleBinds(client);
            AntyWlotka.tick(client);
            airStuck(client);
            crystalOptimizer(client);
            AntyKostka.tick(client);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(Tracers::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(NameTags::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Esp::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(HitboxOverlay::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(BlockEsp::render);
        AntyWlotka.registerHud();
        ArrayList.registerHud();
        ChatFilter.register();
        LOG.info("Phantom Client loaded");
    }

    private final java.util.Set<Module> held = java.util.EnumSet.noneOf(Module.class);

    private static void fastPlace(MinecraftClient client) {
        if (config.fastPlace && client.player != null && client.currentScreen == null
                && client.player.getMainHandStack().getItem() instanceof net.minecraft.item.BlockItem) {
            ((pl.cheaty.mixin.MinecraftClientAccessor) client).cheaty$setItemUseCooldown(0);
        }
    }

    private void handleBinds(MinecraftClient client) {
        boolean changed = false;
        for (Module module : Module.values()) {
            Integer key = config.binds.get(module.name());
            boolean down = key != null && key > 0
                    && InputUtil.isKeyPressed(client.getWindow().getHandle(), key);
            if (!down) {
                held.remove(module);
            } else if (held.add(module) && client.player != null && client.currentScreen == null) {
                if (module == Module.ANTY_KOSTKA) {
                    AntyKostka.restore(client);
                } else {
                    module.toggle();
                    changed = true;
                    client.player.sendMessage(net.minecraft.text.Text.literal(
                            module.label + (module.isOn() ? " ON" : " OFF")), true);
                }
            }
        }
        if (changed) config.save();
    }

    private static void airStuck(MinecraftClient client) {
        if (config.airStuck && client.player != null && !client.player.isOnGround()
                && !client.player.isTouchingWater() && !client.player.isClimbing()
                && !client.player.getAbilities().flying) {
            client.player.setVelocity(client.player.getVelocity().x * 0.8, 0, client.player.getVelocity().z * 0.8);
            client.player.fallDistance = 0f;
        }
    }

    private static void crystalOptimizer(MinecraftClient client) {
        if (config.crystalOptimizer && client.player != null
                && client.player.getMainHandStack().isOf(net.minecraft.item.Items.END_CRYSTAL)) {
            ((pl.cheaty.mixin.MinecraftClientAccessor) client).cheaty$setItemUseCooldown(0);
        }
    }

    public static boolean isTarget(Entity e) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (e == client.player || !(e instanceof LivingEntity living)) return false;
        if (e instanceof ArmorStandEntity || !living.isAlive() || e.isSpectator()) return false;
        return !config.playersOnly || e instanceof PlayerEntity;
    }
}
