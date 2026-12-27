package com.example.elements;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElementsMod implements ModInitializer {
    private static final int SKILL_COOLDOWN = 20 * 6;
    private static final int BURST_COOLDOWN = 20 * 30;

    private static class State {
        Element element = Element.FLAME;
        int skillReady;
        int burstReady;
    }

    private final Map<UUID, State> states = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE,
                (payload, context) -> handle(context.player(), payload.action()));
        ServerTickEvents.END_SERVER_TICK.register(server -> Tasks.tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            states.clear();
            Tasks.clear();
        });
    }

    private void handle(ServerPlayer player, int action) {
        if (!player.isAlive() || player.isSpectator()) return;
        State state = states.computeIfAbsent(player.getUUID(), id -> new State());
        int now = player.level().getServer().getTickCount();

        if (action == ActionPayload.SWITCH) {
            state.element = state.element.next();
            show(player, "元素: " + state.element.label);
        } else if (action == ActionPayload.SKILL) {
            if (now < state.skillReady) {
                show(player, "技はあと " + seconds(state.skillReady - now) + " 秒");
                return;
            }
            state.skillReady = now + SKILL_COOLDOWN;
            show(player, state.element.skillName);
            Abilities.skill(player, state.element);
        } else if (action == ActionPayload.BURST) {
            if (now < state.burstReady) {
                show(player, "奥義はあと " + seconds(state.burstReady - now) + " 秒");
                return;
            }
            state.burstReady = now + BURST_COOLDOWN;
            show(player, "奥義「" + state.element.burstName + "」");
            Abilities.burst(player, state.element);
        }
    }

    private static int seconds(int ticks) {
        return (ticks + 19) / 20;
    }

    private static void show(ServerPlayer player, String text) {
        player.sendOverlayMessage(Component.literal(text));
    }
}
