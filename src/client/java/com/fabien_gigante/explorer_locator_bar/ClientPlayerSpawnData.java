package com.fabien_gigante.explorer_locator_bar;

import java.util.Optional;
import net.minecraft.core.GlobalPos;

public final class ClientPlayerSpawnData {
    private static Optional<GlobalPos> playerSpawn = Optional.empty();
    private ClientPlayerSpawnData() {}
    public static Optional<GlobalPos> getPlayerSpawn() { return playerSpawn; }
    public static void setPlayerSpawn(Optional<GlobalPos> pos) { playerSpawn = pos; }
    public static void clear() { playerSpawn = Optional.empty(); }
}
