package com.iamkaf.bonded.util;

import com.iamkaf.bonded.Bonded;
import com.iamkaf.bonded.bonuses.AttributeModifierHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Locale;

public final class CombinedModifier {
    private final Attribute attribute;
    private final EquipmentSlot equipmentSlotGroup;
    private final AttributeModifier.Operation operation;
    private final ResourceLocation id;
    private double amount;

    public CombinedModifier(AttributeModifierHolder holder) {
        this.attribute = holder.attribute();
        this.equipmentSlotGroup = holder.equipmentSlotGroup();
        this.operation = holder.modifier().getOperation();
        this.id = buildId(holder.attribute(), holder.equipmentSlotGroup(), holder.modifier().getOperation());
        this.amount = holder.modifier().getAmount();
    }

    public Attribute attribute() {
        return attribute;
    }

    public EquipmentSlot equipmentSlotGroup() {
        return equipmentSlotGroup;
    }

    public void combine(AttributeModifier modifier) {
        if (modifier.getOperation() != operation) {
            throw new IllegalArgumentException("Cannot combine modifiers with different operations");
        }
        amount += modifier.getAmount();
    }

    public AttributeModifier modifier() {
        return new AttributeModifier(java.util.UUID.nameUUIDFromBytes(id.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)), id.toString(), amount, operation);
    }

    private static ResourceLocation buildId(
            Attribute attribute,
            EquipmentSlot slotGroup,
            AttributeModifier.Operation operation
    ) {
        ResourceLocation attributeId = BuiltInRegistries.ATTRIBUTE.getKey(attribute);
        return Bonded.resource(
                "combined/"
                        + attributeId.getNamespace()
                        + "/"
                        + attributeId.getPath()
                        + "/"
                        + slotGroupName(slotGroup)
                        + "/"
                        + operation.name().toLowerCase(Locale.ROOT)
        );
    }

    private static String slotGroupName(EquipmentSlot slot) { return slot.getName(); }
}
