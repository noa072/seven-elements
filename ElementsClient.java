package com.example.elements;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class ElementsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("seven_elements", "main"));
        KeyMapping skill = register("skill", InputConstants.KEY_R, category);
        KeyMapping burst = register("burst", InputConstants.KEY_V, category);
        KeyMapping change = register("switch", InputConstants.KEY_B, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (skill.consumeClick()) send(ActionPayload.SKILL);
            while (burst.consumeClick()) send(ActionPayload.BURST);
            while (change.consumeClick()) send(ActionPayload.SWITCH);
        });
    }

    private static KeyMapping register(String name, int key, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.seven_elements." + name, InputConstants.Type.KEYSYM, key, category));
    }

    private static void send(int action) {
        ClientPlayNetworking.send(new ActionPayload(action));
    }
}
