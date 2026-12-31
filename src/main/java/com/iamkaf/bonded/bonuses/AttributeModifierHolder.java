package com.iamkaf.bonded.bonuses;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record AttributeModifierHolder(Attribute attribute, AttributeModifier modifier,
                                      EquipmentSlot equipmentSlotGroup) {
}
