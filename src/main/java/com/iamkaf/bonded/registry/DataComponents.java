package com.iamkaf.bonded.registry;

import com.iamkaf.bonded.component.*;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

public final class DataComponents {
    private DataComponents() {}
    public static final Field<ItemLevelContainer> ITEM_LEVEL_CONTAINER =
            new Field<>("bonded:level", ItemLevelContainer.CODEC);
    public static final Field<AppliedBonusesContainer> APPLIED_BONUSES_CONTAINER =
            new Field<>("bonded:bonuses", AppliedBonusesContainer.CODEC);

    public record Field<T>(String key, Codec<T> codec) {
        public T read(ItemStack stack) {
            var root = stack.getTag();
            if (root == null || !root.contains(key)) return null;
            return codec.parse(NbtOps.INSTANCE, root.get(key)).result().orElse(null);
        }
        public void write(ItemStack stack, T value) {
            if (stack.isEmpty()) throw new IllegalArgumentException("Cannot level an empty stack");
            var encoded = codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow();
            stack.getOrCreateTag().put(key, encoded);
        }
    }
}
