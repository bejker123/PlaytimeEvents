package com.playtimeevents.mixin;

import com.playtimeevents.PlaytimeEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.ServerStatHandler;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatHandler;
import net.minecraft.stat.Stats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Objects;

@Mixin(StatHandler.class)
public class ServerStatHandlerMixin {
    @Redirect(method = "increaseStat",at = @At(value = "INVOKE", target = "Lnet/minecraft/stat/StatHandler;setStat(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/stat/Stat;I)V"))
    void onIncreaseStat(StatHandler instance, PlayerEntity playerEntity, Stat<?> stat, int value){
        if((Object) this instanceof ServerStatHandler) {
            if(playerEntity instanceof ServerPlayerEntity player) {
                if(Objects.equals(stat.getValue(), Stats.PLAY_TIME)){
                    PlaytimeEvents.onIncreasePlaytime(player,value);
                }
            }
        }
        instance.setStat(playerEntity,stat,value);
    }
}
