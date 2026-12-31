package com.iamkaf.bonded.mixin;

import com.google.common.collect.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class StackBonusMixin {
    @Inject(method="getMaxDamage", at=@At("RETURN"), cancellable=true)
    private void bondedDurability(CallbackInfoReturnable<Integer> cir) {
        var tag=((ItemStack)(Object)this).getTag();
        if (tag!=null && tag.contains("bonded:durability")) cir.setReturnValue(cir.getReturnValueI()+tag.getInt("bonded:durability"));
    }

    @Inject(method="getDestroySpeed", at=@At("RETURN"), cancellable=true)
    private void bondedMining(BlockState state, CallbackInfoReturnable<Float> cir) {
        var tag=((ItemStack)(Object)this).getTag();
        if(tag!=null && cir.getReturnValueF()>1 && tag.contains("bonded:mining")) cir.setReturnValue(cir.getReturnValueF()+tag.getFloat("bonded:mining"));
    }

    @Inject(method="getAttributeModifiers", at=@At("RETURN"), cancellable=true)
    private void bondedAttributes(EquipmentSlot slot, CallbackInfoReturnable<Multimap<Attribute,AttributeModifier>> cir) {
        var tag=((ItemStack)(Object)this).getTagElement("bonded:modifiers");
        if(tag==null || !tag.contains(slot.getName()))return;
        var mods=HashMultimap.create(cir.getReturnValue());
        var list=tag.getList(slot.getName(),10);
        for(int i=0;i<list.size();i++){
            var entry=list.getCompound(i);
            var id=ResourceLocation.tryParse(entry.getString("attribute"));
            if(id==null)continue;
            var attr=BuiltInRegistries.ATTRIBUTE.get(id);
            var mod=AttributeModifier.load(entry);
            if(attr!=null && mod!=null)mods.put(attr,mod);
        }
        cir.setReturnValue(mods);
    }
}
