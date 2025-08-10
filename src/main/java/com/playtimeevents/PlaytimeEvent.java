package com.playtimeevents;

import net.minecraft.server.network.ServerPlayerEntity;

public record PlaytimeEvent(String command) {
    private static final String PLAYER_SUBSTITUTION = "\\$\\{" + "player}";

    public void apply(ServerPlayerEntity player) {
        if (player.getServer() == null) {
            return;
        }
        String substitutedCommand = command.replaceAll(PLAYER_SUBSTITUTION, player.getNameForScoreboard());
        player.getServer()
                .getCommandManager()
                .executeWithPrefix(player
                        .getServer()
                        .getCommandSource(), substitutedCommand);
    }
}
