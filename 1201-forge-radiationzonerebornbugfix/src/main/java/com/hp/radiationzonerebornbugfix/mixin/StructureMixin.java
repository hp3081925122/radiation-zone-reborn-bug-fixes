package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.FixConfig;
import net.mayoi.radiationzonereborn.world.features.StructureFeature;
import net.mayoi.radiationzonereborn.world.features.configurations.StructureFeatureConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureFeature.class)
abstract class StructureMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void rzr$place(FeaturePlaceContext<StructureFeatureConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        var world = context.level();
        var config = context.config();
        var random = context.random();
        var server = world.getServer();
        if (server == null) {
            cir.setReturnValue(false);
            return;
        }
        var template = server.getStructureManager().get(config.structure()).orElse(null);
        if (template == null) {
            cir.setReturnValue(false);
            return;
        }
        var rotation = config.randomRotation() ? Rotation.getRandom(random) : Rotation.NONE;
        int choices = FixConfig.SPEC.isLoaded() && FixConfig.MIRROR.get() ? Mirror.values().length : 2;
        var mirror = config.randomMirror() ? Mirror.values()[random.nextInt(choices)] : Mirror.NONE;
        var settings = new StructurePlaceSettings().setRotation(rotation).setMirror(mirror).setRandom(random)
                .setIgnoreEntities(false).addProcessor(new BlockIgnoreProcessor(config.ignoredBlocks().stream().map(Holder::get).toList()));
        if (world instanceof WorldGenRegion region) {
            var center = region.getCenter();
            settings.setBoundingBox(new BoundingBox(center.getMinBlockX() - 16, world.getMinBuildHeight(),
                    center.getMinBlockZ() - 16, center.getMaxBlockX() + 16, world.getMaxBuildHeight() - 1, center.getMaxBlockZ() + 16));
        }
        var origin = context.origin().offset(StructureTemplate.calculateRelativePosition(settings, new BlockPos(config.offset())));
        cir.setReturnValue(template.placeInWorld(world, origin, origin, settings, random, 2));
    }
}
