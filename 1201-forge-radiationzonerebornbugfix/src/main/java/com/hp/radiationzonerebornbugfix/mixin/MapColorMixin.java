package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.MapTint;
import net.mayoi.radiationzonereborn.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeBlock;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
        BlueDoorBlock.class,
        BoneCharcoalBlockBlock.class,
        CrimsonGlassPaneBlock.class,
        DustormHeadBlock.class,
        FluorescentGelBlockStage1Block.class,
        FluorescentGelBlockStage2Block.class,
        FramedCrimsonGlassPaneBlock.class,
        FramedStainedCrimsonGlassPaneBlock.class,
        FrostbittenStoneConeBlock.class,
        RadienMucusBlock.class,
        RedDoorBlock.class,
        SewageCheeseWheelBlockStage0Block.class,
        SewageCheeseWheelBlockStage1Block.class,
        SewageCheeseWheelBlockStage2Block.class,
        SewageCheeseWheelBlockStage3Block.class,
        SkeletonBlockBlock.class,
        StainedCrimsonGlassPaneBlock.class
})
abstract class MapColorMixin implements IForgeBlock, MapTint {
    @Override
    public MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, MapColor original) {
        return rzr$tint(original);
    }
}
