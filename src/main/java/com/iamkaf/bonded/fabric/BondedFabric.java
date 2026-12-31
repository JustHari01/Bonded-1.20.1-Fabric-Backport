package com.iamkaf.bonded.fabric;

import com.iamkaf.bonded.Bonded;
import com.iamkaf.bonded.api.event.GameEvents;
import com.iamkaf.bonded.leveling.GameplayHooks;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.config.ModConfig;

public final class BondedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Bonded.init();
        ForgeConfigRegistry.INSTANCE.register(Bonded.MOD_ID, ModConfig.Type.COMMON, Bonded.CONFIG_SPEC);

        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, Bonded.resource("bonded"))
        ).register(entries -> {
            entries.accept(com.iamkaf.bonded.registry.Blocks.TOOL_BENCH_ITEM.get());
            entries.accept(com.iamkaf.bonded.registry.Blocks.REPAIR_BENCH_ITEM.get());
        });
    }
}
