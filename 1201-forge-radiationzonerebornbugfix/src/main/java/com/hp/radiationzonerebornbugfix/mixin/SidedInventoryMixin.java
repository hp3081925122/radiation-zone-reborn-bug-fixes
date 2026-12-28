package com.hp.radiationzonerebornbugfix.mixin;

import net.mayoi.radiationzonereborn.block.*;
import net.mayoi.radiationzonereborn.block.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        BigOldCrateBlockEntity.class,
        CrimsonCrystalLanternBlockEntity.class,
        DustormHeadBlockEntity.class,
        FishTrapBlockEntity.class,
        OldCrateBlockEntity.class,
        SnowyOldCrateBlockEntity.class
})
abstract class SidedInventoryMixin extends RandomizableContainerBlockEntity {
    @Shadow(remap = false) @Final private LazyOptional<? extends IItemHandler>[] handlers;

    protected SidedInventoryMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (var handler : handlers) handler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        var renewed = SidedInvWrapper.create((WorldlyContainer)this, Direction.values());
        System.arraycopy(renewed, 0, handlers, 0, handlers.length);
    }
}
