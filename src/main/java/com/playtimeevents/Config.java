package com.playtimeevents;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.util.*;

public class Config {
    private static File CONFIG_FILE;

    private static final HashMap<Integer, List<PlaytimeEvent>> playtimeEvents = new HashMap<>();
    private static int nrOfEvents = 0;

    public static HashMap<Integer, List<PlaytimeEvent>> getPlaytimeEvents() {
        return playtimeEvents;
    }
    public static int getNrOfEvents() {
        return nrOfEvents;
    }

    public static String getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(PlaytimeEvents.MOD_ID+".json").toString();
    }

    private static void setupFile() throws IOException {
        if(CONFIG_FILE != null&&CONFIG_FILE.exists()){
            return;
        }
        CONFIG_FILE = new File(getConfigPath());
        //noinspection ResultOfMethodCallIgnored
        CONFIG_FILE.createNewFile();
    }

    public static Optional<String> loadConfig() {
        playtimeEvents.clear();
        nrOfEvents = 0;
        try{
            setupFile();
        }catch(IOException e){
            return Optional.of("Failed to open config file: "+e.getMessage());
        }
        BufferedReader reader;
        try {
           reader = new BufferedReader(new FileReader(CONFIG_FILE));
        } catch (FileNotFoundException e) {
            return Optional.of("Failed to open config file: "+e.getMessage());
        }
        JsonObject jsonObject;
        try{
            jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (JsonIOException e) {
            return Optional.of("Failed to read config file: "+e.getMessage());
        }catch (IllegalStateException e){
            PlaytimeEvents.LOGGER.info("Config empty");
            return Optional.empty();
        }
        HashMap<Integer, List<PlaytimeEvent>> tmpPlaytimeEvents = new HashMap<>();

        for(Map.Entry<String, JsonElement> entry : jsonObject.entrySet()){
            try{
                int time;
                try {
                    time = PlaytimeEvents.formattedTimeToTicks(entry.getKey());
                } catch (Exception e) {
                    return Optional.of(e.getMessage());
                }
                if(time < 1){
                    return Optional.of("Trigger time \""+time+"\" must be greater than zero");
                }
                JsonArray array = entry.getValue().getAsJsonArray();
                List<PlaytimeEvent> events = tmpPlaytimeEvents.getOrDefault(time, new ArrayList<>());

                for(JsonElement i : array){
                    String command = i.getAsString().trim();
                    if(command.startsWith("/")){
                        command = command.substring(1);
                    }
                    events.add(new PlaytimeEvent(command));
                    nrOfEvents++;
                }
                tmpPlaytimeEvents.put(time,events);
            }catch (NumberFormatException e){
                return Optional.of("Trigger time \""+entry.getKey()+"\" must be an integer greater than zero");
            }
        }
        playtimeEvents.putAll(tmpPlaytimeEvents);
        PlaytimeEvents.LOGGER.info("Config loaded");
        return Optional.empty();
    }
}
