package com.jenrex.dreamworld.events;

import com.jenrex.dreamworld.DreamWorldMod;
import com.jenrex.dreamworld.dimension.ModDimensions;
import com.jenrex.dreamworld.data.PlayerDreamData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = DreamWorldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DreamDeathEvent {

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.level().dimension().equals(ModDimensions.DREAM_WORLD_KEY)) {
            return;
        }

        DreamWorldMod.LOGGER.info("Player " + player.getName().getString() +
                " died in Dream World! Saving death position and waking them up!");

        event.setCanceled(true);

        // Save where the player died in the Dream World
        // so next time they enter they spawn here
        PlayerDreamData.saveDreamDeathPosition(player);

        // Collect all items from inventory
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                items.add(stack.copy());
            }
        }

        // Clear dream world inventory
        player.getInventory().clearContent();

        // Get the overworld
        ServerLevel overworld = player.getServer().getLevel(Level.OVERWORLD);

        if (overworld == null) {
            DreamWorldMod.LOGGER.error("Could not find overworld!");
            return;
        }

        // Get the saved overworld position
        PlayerDreamData.OverworldPosition savedPos = PlayerDreamData.getOverworldPosition(player);

        // Teleport back to saved position or world spawn if no saved position
        if (savedPos != null) {
            player.teleportTo(
                    overworld,
                    savedPos.x,
                    savedPos.y,
                    savedPos.z,
                    savedPos.yRot,
                    savedPos.xRot
            );
            DreamWorldMod.LOGGER.info("Teleported player back to their saved overworld position!");
        } else {
            player.teleportTo(
                    overworld,
                    overworld.getSharedSpawnPos().getX() + 0.5,
                    overworld.getSharedSpawnPos().getY(),
                    overworld.getSharedSpawnPos().getZ() + 0.5,
                    player.getYRot(),
                    player.getXRot()
            );
            DreamWorldMod.LOGGER.info("No saved position found, teleported to world spawn!");
        }

        // Clear the saved overworld position
        PlayerDreamData.clearOverworldPosition(player);

        // Give back all items
        for (ItemStack stack : items) {
            player.getInventory().add(stack);
        }

        // Deal 1 heart of damage
        player.setHealth(Math.max(player.getHealth(), 2.0f));
        DamageSource damageSource = player.damageSources().generic();
        player.hurt(damageSource, 2.0f);
        player.hurtMarked = true;

        DreamWorldMod.LOGGER.info("Player woke up at their original overworld position!");
    }
}