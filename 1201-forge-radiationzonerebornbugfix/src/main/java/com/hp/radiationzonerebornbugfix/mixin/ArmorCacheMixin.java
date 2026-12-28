package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ArmorGeneration;
import com.hp.radiationzonerebornbugfix.FixConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "net.mayoi.radiationzonereborn.item.GiantrockProtectiveItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.ProtectiveItem$Boots$1",
        "net.mayoi.radiationzonereborn.item.ProtectiveItem$Chestplate$1",
        "net.mayoi.radiationzonereborn.item.ProtectiveItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.ProtectiveItem$Leggings$1",
        "net.mayoi.radiationzonereborn.item.SedisilverProtectiveItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.TyrantSkinArmorItem$Boots$1",
        "net.mayoi.radiationzonereborn.item.TyrantSkinArmorItem$Chestplate$1",
        "net.mayoi.radiationzonereborn.item.TyrantSkinArmorItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.TyrantSkinArmorItem$Leggings$1",
        "net.mayoi.radiationzonereborn.item.WastefurArmorItem$Boots$1",
        "net.mayoi.radiationzonereborn.item.WastefurArmorItem$Chestplate$1",
        "net.mayoi.radiationzonereborn.item.WastefurArmorItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.WastefurArmorItem$Leggings$1"
}, remap = false)
abstract class ArmorCacheMixin {

    @Unique private HumanoidModel<?> rzr$model;
    @Unique private int rzr$generation;

    @Inject(method = "getHumanoidArmorModel", at = @At("HEAD"), cancellable = true)
    private void rzr$reuse(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original,
                           CallbackInfoReturnable<HumanoidModel<?>> cir) {
        if (rzr$model == null || rzr$generation != ArmorGeneration.current
                || !FixConfig.SPEC.isLoaded() || !FixConfig.ARMOR_CACHE.get()) return;
        // 与原方法逐帧设置相同的姿态，其他骨骼参数随后由加载器复制。
        rzr$model.crouching = entity.isShiftKeyDown();
        rzr$model.riding = original.riding;
        rzr$model.young = entity.isBaby();
        cir.setReturnValue(rzr$model);
    }

    @Inject(method = "getHumanoidArmorModel", at = @At("RETURN"))
    private void rzr$cache(CallbackInfoReturnable<HumanoidModel<?>> cir) {
        if (FixConfig.SPEC.isLoaded() && FixConfig.ARMOR_CACHE.get()) {
            rzr$model = cir.getReturnValue();
            rzr$generation = ArmorGeneration.current;
        }
    }
}
