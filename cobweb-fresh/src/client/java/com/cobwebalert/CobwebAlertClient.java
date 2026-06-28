package com.cobwebalert;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;

public class CobwebAlertClient implements ClientModInitializer {

    // Red color for occupied cobwebs. Change this hex to any color you want.
    static final int ALERT_COLOR  = 0xFF2222;
    // White = no tint = vanilla look for unoccupied cobwebs.
    static final int NORMAL_COLOR = 0xFFFFFF;

    @Override
    public void onInitializeClient() {

        // Register block color provider - called every time a cobweb is rendered.
        // Returns red if someone is inside it, white (no tint) otherwise.
        ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) ->
                        (pos != null && CobwebTracker.isActive(pos))
                                ? ALERT_COLOR
                                : NORMAL_COLOR,
                Blocks.COBWEB
        );

        // Keep the cobweb item in inventory looking normal (untinted).
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> NORMAL_COLOR,
                Items.COBWEB
        );

        // Scan entity positions every tick to update which cobwebs are occupied.
        ClientTickEvents.END_CLIENT_TICK.register(CobwebTracker::tick);
    }
}
