package com.playtimeevents;

import com.playtimeevents.command.ModCommands;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlaytimeEvents implements DedicatedServerModInitializer {

    public static final String MOD_ID = "playtimeevents";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void onIncreasePlaytime(ServerPlayerEntity player, int playTime) {
        List<PlaytimeEvent> triggers = Config.getPlaytimeEvents().get(playTime);
        if(triggers == null){
            return;
        }
        for (PlaytimeEvent trigger : triggers) {
            trigger.apply(player);
        }
    }

    private static final Map<Character,Integer> POSTFIX_TO_TICKS = Map.of('d',20 * 60 * 60 * 24,'h',20 * 60 * 60,'m',20 * 60,'s',20);
    private static final char[] POSTFIXES_IN_ORDER = "dhms".toCharArray();

    public static String ticksToFormattedTime(int ticks){
        StringBuilder ret = new StringBuilder();
       for (Character postfix : POSTFIXES_IN_ORDER){
           int value = POSTFIX_TO_TICKS.get(postfix);
           int count = 0;
           while(ticks >= value){
               ticks -= value;
               count++;
           }
           if(count > 0){
               ret.append(count).append(postfix.toString());
           }
       }
       if(ticks > 0){
           ret.append(ticks);
       }
       return ret.toString();
    }

    public static int formattedTimeToTicks(String time) {

        String intDelimiter = "[%s]".formatted(POSTFIX_TO_TICKS.keySet().stream()
                .map(Object::toString)
                .reduce("", (a, b) -> a + b));

        String sepDelimiter = "\\d+";

        String delimiter = sepDelimiter + intDelimiter;

        String[] tokens = time.trim().toLowerCase(Locale.ROOT).splitWithDelimiters(delimiter,0);
        int ticks = 0;
        Pattern pattern = Pattern.compile(intDelimiter);
        for(String token : tokens){
            token = token.trim();
            if(token.isEmpty()){
                continue;
            }
            Matcher matcher = pattern.matcher(token);
            int multiplier = 1;
            int value;
            if(matcher.find()){
                int start = matcher.start();
                value = Integer.parseInt(token.substring(0,start).trim());
                multiplier = POSTFIX_TO_TICKS.getOrDefault(token.charAt(start),1);
            }else {
                try{
                    value = Integer.parseInt(token);
                }catch (NumberFormatException e){
                    throw new IllegalArgumentException("Invalid time: \""+token+"\"");
                }
            }
            ticks += value * multiplier;
        }

        LOGGER.info("{} -> {}",time,ticks);
        return ticks;
    }

    public static Identifier id(String id) {
        return Identifier.of(MOD_ID,id);
    }

    @Override
    public void onInitializeServer() {
        ModCommands.init();
        Config.loadConfig().ifPresent(LOGGER::error);
    }
}
