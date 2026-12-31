package com.iamkaf.bonded.block;

import com.iamkaf.amber.api.inventory.InventoryHelper;
import com.iamkaf.amber.api.inventory.ItemHelper;
import com.iamkaf.amber.api.player.FeedbackHelper;
import com.iamkaf.bonded.Bonded;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class RepairBenchBlock extends Block {
    public RepairBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult use(BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!shouldHandle(level, player, hand)) {
            return InteractionResult.PASS;
        }

        ItemStack handItem = Bonded.GEAR.initComponent(player.getMainHandItem());

        var leveler = Bonded.GEAR.getLeveler(handItem);
        assert leveler != null;

        var ingredient = leveler.getRepairIngredient(handItem);

        if (ingredient == null || ingredient.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (!InventoryHelper.has(player.getInventory(), ingredient)) {
            errorFeedback(
                    level,
                    player,
                    Component.translatable(
                            "bonded.repair_bench.missing_ingredient",
                            ItemHelper.getIngredientDisplayName(ingredient)
                    ).withStyle(ChatFormatting.RED)
            );
            return InteractionResult.FAIL;
        }

        ItemHelper.repairBy(handItem, Bonded.CONFIG.durabilityGainedOnRepairBench.get().floatValue());
        InventoryHelper.consumeIfAvailable(player.getInventory(), ingredient, 1);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ANVIL_PLACE,
                SoundSource.BLOCKS, 1f, 1f
        );
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5d,
                    pos.getY() + 1,
                    pos.getZ() + 0.5d,
                    10,
                    0.01d,
                    0.5d,
                    0.01d,
                    0.05d
            );
        }
        return InteractionResult.SUCCESS;
    }

    private boolean shouldHandle(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide || !hand.equals(InteractionHand.MAIN_HAND)) {
            return false;
        }

        if (!Bonded.CONFIG.enableRepairing.get()) {
            return false;
        }

        var handItem = player.getMainHandItem();

        if (!handItem.isDamaged()) {
            return false;
        }

        return Bonded.GEAR.isGear(handItem);
    }

    private void errorFeedback(Level level, Player player, Component message) {
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.DISPENSER_FAIL,
                SoundSource.PLAYERS, 1f, 1f
        );
        FeedbackHelper.actionBarMessage(player, message);
    }

}
