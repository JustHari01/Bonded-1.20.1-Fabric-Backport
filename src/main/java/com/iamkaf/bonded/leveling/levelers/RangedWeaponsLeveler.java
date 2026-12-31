package com.iamkaf.bonded.leveling.levelers;

import com.iamkaf.bonded.registry.Tags;
import com.iamkaf.bonded.registry.TierMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Objects;

public class RangedWeaponsLeveler implements GearTypeLeveler {
    @Override
    public String name() {
        return "Ranged Weapons";
    }

    @Override
    public TagKey<Item> tag() {
        return Tags.RANGED_WEAPONS;
    }

    @Override
    public Ingredient getRepairIngredient(ItemStack gear) {
        Ingredient registeredRepairMaterial = TierMap.getRepairMaterial(gear.getItem());

        return Objects.requireNonNullElseGet(registeredRepairMaterial, () -> {
            if (gear.getItem() instanceof TieredItem tieredItem) return tieredItem.getTier().getRepairIngredient();
            if (gear.getItem() instanceof ArmorItem armorItem) return armorItem.getMaterial().getRepairIngredient();
            if (gear.getItem() instanceof BowItem bowItem) return Ingredient.of(Items.STRING);
            if (gear.getItem() instanceof CrossbowItem crossbowItem) return Ingredient.of(Items.STRING);
            return Ingredient.of(Items.NETHER_STAR);
        });
    }
}
