package com.cobwebalert;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;

import java.util.HashSet;
import java.util.Set;

public final class CobwebTracker {

    private static volatile Set<BlockPos> activePosSet = new HashSet<>();

    private CobwebTracker() {}

    public static boolean isActive(BlockPos pos) {
        return activePosSet.contains(pos);
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null) {
            activePosSet = new HashSet<>();
            return;
        }

        Set<BlockPos> newActive = new HashSet<>();

        for (Entity entity : client.world.getEntities()) {
            // Only players and mobs - skip arrows, items, etc.
            if (!(entity instanceof LivingEntity)) continue;

            Box box = entity.getBoundingBox();
            BlockPos min = BlockPos.ofFloored(box.minX, box.minY, box.minZ);
            BlockPos max = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);

            // Check every block position the entity overlaps
            for (int x = min.getX(); x <= max.getX(); x++) {
                for (int y = min.getY(); y <= max.getY(); y++) {
                    for (int z = min.getZ(); z <= max.getZ(); z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (client.world.getBlockState(pos).isOf(Blocks.COBWEB)) {
                            newActive.add(pos);
                        }
                    }
                }
            }
        }

        Set<BlockPos> previous = activePosSet;
        activePosSet = newActive;

        // Only redraw chunks where cobweb state actually changed
        for (BlockPos pos : newActive) {
            if (!previous.contains(pos)) scheduleRerender(client, pos);
        }
        for (BlockPos pos : previous) {
            if (!newActive.contains(pos)) scheduleRerender(client, pos);
        }
    }

    private static void scheduleRerender(MinecraftClient client, BlockPos pos) {
        if (client.worldRenderer == null) return;
        client.worldRenderer.scheduleBlockRenders(
                ChunkSectionPos.getSectionCoord(pos.getX()),
                ChunkSectionPos.getSectionCoord(pos.getY()),
                ChunkSectionPos.getSectionCoord(pos.getZ())
        );
    }
}
