package com.hp.radiationzonerebornbugfix;

import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModMenus.MenuAccessor;
import net.mayoi.radiationzonereborn.init.RadiationZoneRebornModScreens.ScreenAccessor;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables;
import net.mayoi.radiationzonereborn.network.RadiationZoneRebornModVariables.PlayerVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraftforge.network.NetworkEvent.Context;


public final class ClientPackets {
    private ClientPackets() {}

    private static boolean active(Connection connection) {
        var client = Minecraft.getInstance();
        return client.player != null && client.getConnection() != null && client.getConnection().getConnection() == connection;
    }

    public static void menu(Context context, int kind, String key, Object value) {
        Minecraft client = Minecraft.getInstance();
        if (active(context.getNetworkManager()) && client.player.containerMenu instanceof MenuAccessor menu) {
            menu.getMenuState().put(kind + ":" + key, value);
            if (client.screen instanceof ScreenAccessor screen) screen.updateMenuState(kind, key, value);
        }
    }

    public static void sync(Context context, PlayerVariables data) {
        if (!active(context.getNetworkManager())) return;
        Minecraft.getInstance().player.getCapability(RadiationZoneRebornModVariables.PLAYER_VARIABLES).ifPresent(cap -> {
            cap.Mana = data.Mana;
            cap.ManaOverlay = data.ManaOverlay;
        });
    }

    public static GameType mode(Player player) {
        var connection = Minecraft.getInstance().getConnection();
        var info = connection == null ? null : connection.getPlayerInfo(player.getUUID());
        return info == null ? null : info.getGameMode();
    }
}
