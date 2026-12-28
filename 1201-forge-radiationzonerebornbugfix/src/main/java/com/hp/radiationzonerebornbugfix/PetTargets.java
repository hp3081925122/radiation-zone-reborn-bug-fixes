package com.hp.radiationzonerebornbugfix;

import java.util.UUID;
import net.mayoi.radiationzonereborn.configuration.RadiationZoneRebornCommonConfiguration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;

public final class PetTargets {
    private static final TagKey<EntityType<?>> PETS = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("radiation_zone_reborn", "tameable_mob"));

    public static boolean protectedTarget(Entity attacker, Entity target) {
        if (!(attacker instanceof TamableAnimal pet) || !pet.isTame() || target == null || !pet.getType().is(PETS)) return false;
        if (target instanceof Player && !RadiationZoneRebornCommonConfiguration.TAMEABLE_ATTACK_PLAYER.get()) return true;
        UUID owner = pet.getOwnerUUID();
        return owner != null && (owner.equals(target.getUUID())
                || target instanceof TamableAnimal other && owner.equals(other.getOwnerUUID()));
    }
}
