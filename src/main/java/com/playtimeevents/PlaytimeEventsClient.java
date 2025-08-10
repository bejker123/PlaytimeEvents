package com.playtimeevents;

import com.playtimeevents.command.ModCommands;
import com.playtimeevents.command.TriggerTimeArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlaytimeEventsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TriggerTimeArgumentType.init();
    }
}
