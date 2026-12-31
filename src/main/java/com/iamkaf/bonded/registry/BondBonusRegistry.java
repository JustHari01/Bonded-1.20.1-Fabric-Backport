package com.iamkaf.bonded.registry;

import com.iamkaf.amber.api.inventory.ItemHelper;
import com.iamkaf.amber.api.util.LiteralSetHolder;
import com.iamkaf.bonded.Bonded;
import com.iamkaf.bonded.bonuses.AttributeModifierHolder;
import com.iamkaf.bonded.bonuses.BondBonus;
import com.iamkaf.bonded.component.AppliedBonusesContainer;
import com.iamkaf.bonded.component.ItemLevelContainer;
import com.iamkaf.bonded.leveling.levelers.GearTypeLeveler;
import com.iamkaf.bonded.util.ItemUtils;
import com.iamkaf.bonded.util.CombinedModifier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;


import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BondBonusRegistry {
    private final LiteralSetHolder<BondBonus> bonuses = new LiteralSetHolder<>();

    public BondBonus register(BondBonus bonus) {
        bonuses.add(bonus);
        return bonus;
    }

    @SuppressWarnings("deprecation")
    public void applyBonuses(ItemStack gear, GearTypeLeveler gearType, ItemLevelContainer container) {
        List<BondBonus> bonusToApply = this.bonuses.getSet()
                .stream()
                .filter(bondBonus -> bondBonus.shouldApply(gear, gearType, container))
                .toList();

        var attributeModifierHolders = bonusToApply.stream()
                .map(bondBonus -> bondBonus.getAttributeModifiers(gear, gearType, container))
                .toList();


        ItemUtils.reapplyDefaultAttributeModifiers(gear);

        for (var combinedModifier : combineAttributeModifiers(attributeModifierHolders)) {
            var root = gear.getOrCreateTagElement("bonded:modifiers");
            var slot = combinedModifier.equipmentSlotGroup().getName();
            var list = root.getList(slot, 10);
            var tag = combinedModifier.modifier().save();
            tag.putString("attribute", net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.getKey(combinedModifier.attribute()).toString());
            list.add(tag);
            root.put(slot, list);
        }

        // TODO: i have to come up with something else if i add some other bonus other than the durability
        //  one, that uses .modifyItem()
        ItemUtils.resetMaxDamage(gear);
        bonusToApply.forEach(bondBonus -> bondBonus.modifyItem(gear, gearType, container));

        List<ResourceLocation> appliedBonuses = bonusToApply.stream().map(BondBonus::id).toList();
        DataComponents.APPLIED_BONUSES_CONTAINER.write(gear,
                AppliedBonusesContainer.make(appliedBonuses)
        );
    }

    public boolean hasLegacyManagedAttributeModifiers(ItemStack gear) {
        var tag = gear.getTagElement("bonded:modifiers");
        if (tag == null) return false;
        for (var slot : tag.getAllKeys()) {
            var seen = new HashSet<String>();
            for (var entry : tag.getList(slot,10)) {
                var mod = (net.minecraft.nbt.CompoundTag) entry;
                if (!mod.getString("Name").startsWith("bonded:combined/") ||
                    !seen.add(mod.getString("attribute") + "/" + mod.getInt("Operation"))) return true;
            }
        }
        return false;
    }

    private List<CombinedModifier> combineAttributeModifiers(List<AttributeModifierHolder> attributeModifierHolders) {
        Map<ModifierAggregationKey, CombinedModifier> combinedModifiers = new LinkedHashMap<>();

        for (var bonus : attributeModifierHolders) {
            if (bonus == null) {
                continue;
            }

            ModifierAggregationKey key = new ModifierAggregationKey(
                    bonus.attribute(),
                    bonus.equipmentSlotGroup(),
                    bonus.modifier().getOperation()
            );

            combinedModifiers.compute(key, (ignored, existing) -> {
                if (existing == null) {
                    return new CombinedModifier(bonus);
                }

                existing.combine(bonus.modifier());
                return existing;
            });
        }

        return List.copyOf(combinedModifiers.values());
    }

    private record ModifierAggregationKey(
            Attribute attribute,
            EquipmentSlot slotGroup,
            AttributeModifier.Operation operation
    ) {
    }
}
