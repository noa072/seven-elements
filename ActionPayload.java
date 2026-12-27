package com.example.elements;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import io.netty.buffer.ByteBuf;

/** クライアントからサーバーへ「どのキーを押したか」を送る */
public record ActionPayload(int action) implements CustomPacketPayload {
    public static final int SKILL = 0;
    public static final int BURST = 1;
    public static final int SWITCH = 2;

    public static final Type<ActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("seven_elements", "action"));
    public static final StreamCodec<ByteBuf, ActionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ActionPayload::action, ActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
