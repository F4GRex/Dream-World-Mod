package com.jenrex.dreamworld.events;

import com.jenrex.dreamworld.DreamWorldMod;
import com.jenrex.dreamworld.screen.DreamScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DreamWorldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SleepEvent {

    @SubscribeEvent
    public static void onPlayerRightClickBed(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = player.level();

        // Only run on client side
        if (!level.isClientSide()) {
            return;
        }

        // Check if the block they right clicked is a bed
        BlockPos pos = event.getPos();
        BlockState blockState = level.getBlockState(pos);

        if (!(blockState.getBlock() instanceof BedBlock)) {
            return;
        }

        // Get the time of day
        long worldTime = level.getDayTime() % 24000;
        boolean isDaytime = worldTime >= 0 && worldTime < 12000;

        DreamWorldMod.LOGGER.info("Player right clicked a bed! World time: " + worldTime + " | Is daytime: " + isDaytime);

        if (isDaytime) {
            // Cancel the normal bed interaction completely
            event.setCanceled(true);

            // Open our dream screen
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.tell(() -> minecraft.setScreen(new DreamScreen()));

            DreamWorldMod.LOGGER.info("Opening Dream Screen!");
        }
    }
}