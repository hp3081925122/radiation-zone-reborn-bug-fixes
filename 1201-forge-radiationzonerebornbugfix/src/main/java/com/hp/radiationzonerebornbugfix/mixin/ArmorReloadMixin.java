package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.ArmorGeneration;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "net.mayoi.radiationzonereborn.item.CopperFilterMaskItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.DustormChestplateItem$Chestplate$1",
        "net.mayoi.radiationzonereborn.item.GoldenFilterMaskItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.SimpleRobeItem$Boots$1",
        "net.mayoi.radiationzonereborn.item.SimpleRobeItem$Chestplate$1",
        "net.mayoi.radiationzonereborn.item.SimpleRobeItem$Helmet$1",
        "net.mayoi.radiationzonereborn.item.SimpleRobeItem$Leggings$1"
}, remap = false)
abstract class ArmorReloadMixin {

    @Unique private HumanoidModel<?> rzr$last;
    @Unique private int rzr$generation;

    // 仅接管首次判空。资源重载后让原方法自行重建模型并写入原字段。
    @Redirect(method = "getHumanoidArmorModel", at = @At(value = "FIELD", ordinal = 0,
            target = "armorModel:Lnet/minecraft/client/model/HumanoidModel;", remap = false))
    private HumanoidModel<?> rzr$previous(@Coerce Object extension) {
        return rzr$generation == ArmorGeneration.current ? rzr$last : null;
    }

    @Inject(method = "getHumanoidArmorModel", at = @At("RETURN"))
    private void rzr$remember(CallbackInfoReturnable<HumanoidModel<?>> cir) {
        rzr$last = cir.getReturnValue();
        rzr$generation = ArmorGeneration.current;
    }
}
