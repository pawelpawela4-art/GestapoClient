package pl.cheaty;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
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
    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu Cheaty", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "Cheaty"));

        // Vanilla uses P for Social Interactions, so free the key.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            KeyBinding social = client.options.socialInteractionsKey;
            if (social.equals(menuKey)) {
                social.setBoundKey(InputUtil.UNKNOWN_KEY);
                KeyBinding.updateKeysByCode();
                client.options.write();
                LOG.info("Unbound Social Interactions from the menu key");
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(Tracers::render);
        LOG.info("Cheaty loaded");
    }

    public static boolean isTarget(Entity e) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (e == client.player || !(e instanceof LivingEntity living)) return false;
        if (e instanceof ArmorStandEntity || !living.isAlive() || e.isSpectator()) return false;
        return !config.playersOnly || e instanceof PlayerEntity;
    }
}
