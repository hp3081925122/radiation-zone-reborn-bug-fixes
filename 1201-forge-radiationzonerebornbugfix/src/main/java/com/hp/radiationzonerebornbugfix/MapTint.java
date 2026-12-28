package com.hp.radiationzonerebornbugfix;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.ForgeRegistries;


public interface MapTint {
    default MapColor rzr$tint(MapColor original) {
        if (original != MapColor.NONE || !FixConfig.SPEC.isLoaded() || !FixConfig.MAP_COLORS.get()) return original;
        var id = ForgeRegistries.BLOCKS.getKey((Block)this);
        if (id == null || !"radiation_zone_reborn".equals(id.getNamespace())) return original;
        return switch (id.getPath()) {
            case "blue_door" -> MapColor.COLOR_BLUE;
            case "red_door", "crimson_glass_pane", "framed_crimson_glass_pane",
                    "stained_crimson_glass_pane", "framed_stained_crimson_glass_pane" -> MapColor.COLOR_RED;
            case "bone_charcoal_block" -> MapColor.COLOR_BLACK;
            case "skeleton_block", "dustorm_head" -> MapColor.SAND;
            case "frostbitten_stone_cone" -> MapColor.ICE;
            case "fluorescent_gel_block_stage_0", "fluorescent_gel_block_stage_1", "radien_mucus" -> MapColor.COLOR_LIGHT_GREEN;
            case "sewage_cheese_wheel_block_stage_0", "sewage_cheese_wheel_block_stage_1",
                    "sewage_cheese_wheel_block_stage_2", "sewage_cheese_wheel_block_stage_3" -> MapColor.COLOR_YELLOW;
            default -> original;
        };
    }
}
