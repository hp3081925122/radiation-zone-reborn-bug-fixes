package com.hp.radiationzonerebornbugfix.mixin;

import com.hp.radiationzonerebornbugfix.*;
import net.mayoi.radiationzonereborn.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.common.ToolActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin({
        DecayedGiantEntity.class,
        DecayedStoneCreeperEntity.class,
        DecayedTotemEntity.class,
        FluorescenceEntity.class,
        GentleDecayedGiantEntity.class,
        GentleFluorescenceEntity.class,
        GentleIrradiantEntity.class,
        GentleRimeEntity.class,
        GiantrockGolemEntity.class,
        GiantrockMonstrosityEntity.class,
        HardrockBeastEntity.class,
        IceBergEntity.class,
        IceSpikeEntity.class,
        IceSpikeShieldEntity.class,
        IrradiantEntity.class,
        LittleFluorescenceEntity.class,
        RimeEntity.class,
        SandstoneGolemEntity.class,
        SandstoneWitherEntity.class,
        SedisilverGolemEntity.class,
        SilverCalamityEntity.class,
        StonecrawCrabEntity.class,
        WastelandsTyrantEntity.class
})
abstract class PickaxeDamageMixin {
    // 这些受击方法的取物品调用只接镐类型判断，不替换装备或传递给其他过程。
    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"))
    private Item rzr$pickaxe(ItemStack weapon) {
        Item item = weapon.getItem();
        if (FixConfig.PICKAXE_HITS.get() && !(item instanceof PickaxeItem)
                && (weapon.is(ItemTags.PICKAXES) || weapon.canPerformAction(ToolActions.PICKAXE_DIG))) {
            return Items.IRON_PICKAXE;
        }
        return item;
    }
}
