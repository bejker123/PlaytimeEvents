package com.playtimeevents.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.playtimeevents.PlaytimeEvents;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.command.argument.serialize.ConstantArgumentSerializer;

import java.util.concurrent.CompletableFuture;

public class TriggerTimeArgumentType implements ArgumentType<Integer> {
    public static void init() {
        ArgumentTypeRegistry.registerArgumentType(
                PlaytimeEvents.id("trigger-time"),
                TriggerTimeArgumentType.class, ConstantArgumentSerializer.of(TriggerTimeArgumentType::new));
    }

    @Override
    public Integer parse(StringReader reader) throws CommandSyntaxException {
        StringBuilder time = new StringBuilder();
        while (reader.canRead()){
            time.append(reader.read());
        }
        PlaytimeEvents.LOGGER.info("\"{}\"", time);
        return PlaytimeEvents.formattedTimeToTicks(time.toString());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {

        return ArgumentType.super.listSuggestions(context, builder);
    }
}
