package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.EventBusVariableHandlers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EventBusVariableHandlers.class)
abstract class PlayerEventsMixin {
    @Inject(method = "clonePlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$copy(PlayerEvent.Clone event, CallbackInfo ci) {
        ci.cancel();
        if (event.isWasDeath()) return;
        Player old = event.getOriginal();
        var key = RadiationZoneRebornModVariables.PLAYER_VARIABLES;
        boolean revive = old.isRemoved() && !old.getCapability(key).isPresent();
        if (revive) old.reviveCaps();
        try {
            old.getCapability(key).ifPresent(source -> event.getEntity().getCapability(key).ifPresent(target -> {
                target.Mana = source.Mana;
                target.ManaOverlay = source.ManaOverlay;
            }));
        } finally {
            if (revive) old.invalidateCaps();
        }
    }

    @Unique
    private static boolean rzr$offline(Player player) {
        return player instanceof FakePlayer || player instanceof ServerPlayer server
                && (server.connection == null || !server.connection.connection.isConnected());
    }

    @Inject(method = {"onPlayerLoggedInSyncPlayerVariables", "onPlayerRespawnedSyncPlayerVariables",
            "onPlayerChangedDimensionSyncPlayerVariables", "onPlayerLoggedIn", "onPlayerChangedDimension"},
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$skipFake(@Coerce PlayerEvent event, CallbackInfo ci) {
        if (rzr$offline(event.getEntity())) ci.cancel();
    }

    @Inject(method = "onPlayerTickUpdateSyncPlayerVariables", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rzr$skipFakeTick(PlayerTickEvent event, CallbackInfo ci) {
        if (rzr$offline(event.player)) ci.cancel();
    }
}
