package com.hp.radiationzonerebornbugfix;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;


@Mod(Radiationzonerebornbugfix.MOD_ID)
public final class Radiationzonerebornbugfix {
    public static final String MOD_ID = "radiationzonerebornbugfix";
    public static final Logger LOG = LogUtils.getLogger();

    public Radiationzonerebornbugfix(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, FixConfig.SPEC, MOD_ID + "-common.toml");
        context.getModEventBus().addListener(this::registerPack);
        MinecraftForge.EVENT_BUS.addListener(this::serverStopped);
        MinecraftForge.EVENT_BUS.addListener(SpawnLimits::naturalSpawn);
    }

    private void serverStopped(ServerStoppedEvent event) {
        QueueLifecycle.clear();
    }

    private void registerPack(AddPackFindersEvent event) {
        boolean client = event.getPackType() == PackType.CLIENT_RESOURCES;
        event.addRepositorySource(consumer -> {
            if (!client && (!FixConfig.SPEC.isLoaded() || !FixConfig.LOCAL_ORES.get())) return;
            String folder = client ? "rzr_override" : "rzr_ores";
            var root = ModList.get().getModFileById(MOD_ID).getFile().findResource(folder);
            Pack pack = Pack.readMetaAndCreate(client ? MOD_ID : MOD_ID + "_ores", Component.literal("Radiation Zone: Reborn Bug Fixes"), true,
                    id -> new PathPackResources(id, root, true), event.getPackType(), Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) consumer.accept(pack);
            else LOG.error("Failed to load the Radiation Zone resource override");
        });
    }
}
