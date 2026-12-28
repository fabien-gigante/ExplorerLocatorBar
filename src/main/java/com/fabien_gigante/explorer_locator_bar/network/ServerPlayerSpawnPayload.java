package com.fabien_gigante.explorer_locator_bar.network;

import java.util.Optional;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ServerPlayerSpawnPayload(Optional<GlobalPos> playerSpawn) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerPlayerSpawnPayload> TYPE = new CustomPacketPayload.Type<>(
        Identifier.fromNamespaceAndPath("explorer_locator_bar", "player_spawn")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerPlayerSpawnPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> ByteBufCodecs.optional(GlobalPos.STREAM_CODEC).encode(buf, payload.playerSpawn()),
        buf -> new ServerPlayerSpawnPayload(ByteBufCodecs.optional(GlobalPos.STREAM_CODEC).decode(buf))
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
