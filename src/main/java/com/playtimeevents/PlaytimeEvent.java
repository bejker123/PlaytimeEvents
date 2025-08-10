package com.playtimeevents;

import net.minecraft.server.network.ServerPlayerEntity;

public class PlaytimeEvent {
    private static final String PLAYER_SUBSTITUTION = "\\$\\{"+ "player}";

    private final String command;
    public PlaytimeEvent(String command){
        this.command = command;
    }

    public void apply(ServerPlayerEntity player) {
        if(player.getServer() == null){
            return;
        }
        String substitutedCommand = command.replaceAll(PLAYER_SUBSTITUTION, player.getNameForScoreboard());
        player.getServer()
                .getCommandManager()
                .executeWithPrefix(player
                        .getServer()
                        .getCommandSource(),substitutedCommand);
    }

    public String getCommand() {
        return this.command;
    }
}
