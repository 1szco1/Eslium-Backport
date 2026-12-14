package net.solmey.eslium.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.solmey.eslium.config.ConfigManager;
import net.solmey.eslium.config.gui.ConfigGui;
import net.solmey.eslium.util.AnchorHandler;
import net.solmey.eslium.util.CrystalHandler;
import net.solmey.eslium.util.Entities;

public class EsliumClient implements ClientModInitializer {

    public static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("eslium", "main"));

    public static KeyMapping openConfigKey;

    @Override
    public void onInitializeClient() {
        if (ConfigManager.getConfig() == null) {
            ConfigManager.initializeConfig();
        }

        openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.eslium.open_config",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Entities.clear();
            CrystalHandler.tick();

            while (openConfigKey.consumeClick()) {
                client.gui.setScreen(ConfigGui.create(client.gui.screen()));
            }
        });

        LevelRenderEvents.COLLECT_SUBMITS.register(AnchorHandler::renderGhostAnchors);
    }
}
