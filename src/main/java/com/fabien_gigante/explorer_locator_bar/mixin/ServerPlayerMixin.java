package com.fabien_gigante.explorer_locator_bar.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.fabien_gigante.explorer_locator_bar.network.ServerPlayerSpawnNetworking;

import net.minecraft.server.level.ServerPlayer;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "setRespawnPosition", at = @At("TAIL"))
    private void explorer_locator_bar$onSetPlayerSpawn(ServerPlayer.RespawnConfig respawn, boolean showMessage, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.connection != null) {
            ServerPlayerSpawnNetworking.sendPlayerSpawnData(player);
        }
    }
}
