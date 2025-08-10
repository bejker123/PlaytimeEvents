package com.playtimeevents.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.playtimeevents.Config;
import com.playtimeevents.PlaytimeEvent;
import com.playtimeevents.PlaytimeEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ModCommands {
    private static final String EXAMPLE_CONFIG = """
{
  "1": [
    "say hello"
  ],
  "20": [
    "give ${player} minecraft:diamond"
  ]
}
                """;
    private static final String SHORT_PREFIX = "pte";

    public static void init(){
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated,registrationEnvironment) -> {

            LiteralCommandNode<ServerCommandSource> node =
                    literal(SHORT_PREFIX)
                            .requires(serverCommandSource -> serverCommandSource.hasPermissionLevel(2))
                            .build();

            node.addChild(literal("reset").executes(ModCommands::reset).build());
            node.addChild(literal("reload").executes(ModCommands::reload).build());
            node.addChild(literal("example_config").executes(ModCommands::showExampleConfig).build());
            node.addChild(literal("config_path").executes(ModCommands::showConfigPath).build());
            node.addChild(literal("play_time_ticks").executes((ctx) -> ModCommands.showPlayTime(ctx,true)).build());
            node.addChild(literal("play_time").executes((ctx) -> ModCommands.showPlayTime(ctx,false)).build());

            LiteralCommandNode<ServerCommandSource> showNode = literal("show")
                            .requires(serverCommandSource -> serverCommandSource.hasPermissionLevel(2))
                                    .build();
            showNode.addChild(literal("triggers").executes(ModCommands::showTriggers).build());
            showNode.addChild(literal("events")
                    .then(argument("trigger",IntegerArgumentType.integer(1)).executes(ModCommands::showEvents))
                    .build());

            node.addChild(showNode);

            dispatcher.getRoot().addChild(node);
            dispatcher.register(literal(PlaytimeEvents.MOD_ID)
                    .requires(serverCommandSource -> serverCommandSource.hasPermissionLevel(2)).redirect(node));
        });
    }

    private static int showPlayTime(CommandContext<ServerCommandSource> ctx,boolean inTicks) {
        if(!ctx.getSource().isExecutedByPlayer()){
            ctx.getSource().sendFeedback(()->Text.literal("Please execute as a player"),false);
            return 1;
        }
        int playTime = ctx.getSource().getPlayer().getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.PLAY_TIME));
        String playTimeString;
        if(inTicks){
             playTimeString = String.valueOf(playTime);
        }else{
            playTimeString = PlaytimeEvents.ticksToFormattedTime(playTime);
        }
        ctx.getSource()
                .sendFeedback(()->Text.literal("Playtime: "+ playTimeString),false);
        return 0;
    }

    private static int showEvents(CommandContext<ServerCommandSource> ctx) {
        int trigger = IntegerArgumentType.getInteger(ctx,"trigger");
        List<PlaytimeEvent> playtimeEvents = Config.getPlaytimeEvents().get(trigger);

        String triggerName = PlaytimeEvents.ticksToFormattedTime(trigger);
        if(playtimeEvents == null){
            ctx.getSource().sendFeedback(()->Text.literal("Trigger ").formatted(Formatting.RED)
                    .append(Text.literal(triggerName).formatted(Formatting.YELLOW))
                    .append(Text.literal(" doesn't exist").formatted(Formatting.RED)),false);
            return 1;
        }
        StringBuilder builder;
        MutableText msg = Text.empty();
        if(playtimeEvents.isEmpty()){
           msg = Text.literal("Trigger ").formatted(Formatting.RED)
                   .append(Text.literal(triggerName).formatted(Formatting.YELLOW))
                   .append(Text.literal(" doesn't have any events").formatted(Formatting.RED));
        }else{
            msg = Text.literal("Trigger ")
                    .append(Text.literal(triggerName).formatted(Formatting.YELLOW))
                    .append(Text.literal(":\n"));
            for (int i = 0; i < playtimeEvents.size(); i++) {
                PlaytimeEvent event = playtimeEvents.get(i);
                msg.append(Text.literal("/"));
                String command = event.getCommand();
                if(i < playtimeEvents.size() - 1){
                    command += "\n";
                }
                msg.append(Text.literal(command).formatted(Formatting.GREEN));
            }
        }
        Text finalMsg = msg;
        ctx.getSource().sendFeedback(()-> finalMsg,false);
       return 0;
    }

    private static int showTriggers(CommandContext<ServerCommandSource> ctx) {
        int i = 0;
        MutableText text = Text.empty();
        for (Map.Entry<Integer, List<PlaytimeEvent>> entry : Config.getPlaytimeEvents().entrySet()){
           MutableText msg = Text.literal(PlaytimeEvents.ticksToFormattedTime(entry.getKey())).formatted(Formatting.YELLOW);
           String nrOfEvents = ": "+entry.getValue().size() + " event";
           if(entry.getValue().size() != 1){
               nrOfEvents += "s";
           }
           if(i < Config.getPlaytimeEvents().size() - 1){
               nrOfEvents += "\n";
           }
           msg.append(Text.literal(nrOfEvents).formatted(Formatting.WHITE));
           text.append(msg
                   .styled(style -> style.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to show events"))))
                   .styled(style -> style.withClickEvent(new ClickEvent.RunCommand(SHORT_PREFIX + " show events "+entry.getKey()))));
           i++;
        }
        ctx.getSource().sendFeedback(()->text,
                false);
        return 0;
    }

    private static int showConfigPath(CommandContext<ServerCommandSource> ctx) {
        String configPath = Config.getConfigPath();
        ctx.getSource().sendMessage(
                Text.literal(configPath)
                        .styled(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(configPath)))
                        .styled(style -> style.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to copy"))))
        );
        return 0;
    }

    private static int showExampleConfig(CommandContext<ServerCommandSource> ctx) {
        ctx.getSource().sendMessage(
                Text.literal(EXAMPLE_CONFIG)
                .styled(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(EXAMPLE_CONFIG)))
                .styled(style -> style.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to copy"))))
        );
        return 0;
    }

    private static int reload(CommandContext<ServerCommandSource> ctx) {
        Optional<String> ret = Config.loadConfig();
        if(ret.isEmpty()){
            MutableText msg = Text.literal("Config has been reloaded!\n").formatted(Formatting.GREEN);
            msg.append(Text.literal("Triggers: "+Config.getPlaytimeEvents().size()+"\n").formatted(Formatting.WHITE)
                    .styled(style -> style.withClickEvent(new ClickEvent.RunCommand(SHORT_PREFIX + " show triggers")))
                    .styled(style -> style.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to show triggers"))))
            );
            msg.append(Text.literal("Events: "+Config.getNrOfEvents()).formatted(Formatting.WHITE));
            ctx.getSource().sendFeedback(()-> msg,true);
            return 0;
        }
        ctx.getSource().sendFeedback(()-> Text.literal("Config couldn't have been reloaded: "+ret.get()).formatted(Formatting.RED),true);
        return 1;
    }

    private static int reset(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        if (player == null) {
           return 1;
        }
        player.resetStat(Stats.CUSTOM.getOrCreateStat(Stats.PLAY_TIME));
        return 0;
    }
}
