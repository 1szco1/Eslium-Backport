package fr.solmey.clienthings;

import fr.solmey.clienthings.config.JsonConfig;
import fr.solmey.clienthings.config.gui.ConfigGui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class ClienThings implements ClientModInitializer {
    public static final String MOD_ID = "clienthings";
    public static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        JsonConfig.loadConfig();

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clienthings.open_config", InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEYCODE.getKeyCode(), "category.clienthings"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                client.openScreen(ConfigGui.create(client.currentScreen));
            }
        });

        if (JsonConfig.config != null && Boolean.TRUE.equals(JsonConfig.config.debug)
                && Boolean.TRUE.equals(JsonConfig.config.enabled)) {
            System.out.println("[Eslium 1.16.5] Debug mode enabled");
        }
    }

    public static boolean shouldWork() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null || mc.player == null || mc.isInSingleplayer() || mc.getNetworkHandler() == null) {
            return false;
        }
        // The handler holds its own world reference. During a disconnect or dimension
        // change it can be cleared while mc.world is still set; applying packets then NPEs.
        if (mc.getNetworkHandler().getWorld() != mc.world) return false;

        return JsonConfig.config != null && Boolean.TRUE.equals(JsonConfig.config.enabled);
    }
}
