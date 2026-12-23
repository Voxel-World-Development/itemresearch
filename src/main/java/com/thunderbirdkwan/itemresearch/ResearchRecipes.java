// SPDX-License-Identifier: CC0-1.0

package com.thunderbirdkwan.itemresearch;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class ResearchRecipes {

    private static final Set<String> CRAFTABLE =
        new HashSet<>();

    public static void scan(MinecraftServer server) {

        CRAFTABLE.clear();

        var context = SlotDisplayContext.fromLevel(
            server.overworld()
        );

        for (var holder : server.getRecipeManager().getRecipes()) {

            var recipe = holder.value();
            RecipeType<?> type = recipe.getType();

            if (type != RecipeType.CRAFTING
                    && type != RecipeType.SMELTING
                    && type != RecipeType.BLASTING
                    && type != RecipeType.SMOKING
                    && type != RecipeType.CAMPFIRE_COOKING) {
                continue;
            }

            for (var display : recipe.display()) {

                for (var stack :
                        display.result().resolveForStacks(context)) {

                    if (!stack.isEmpty()) {

                        String itemId = BuiltInRegistries.ITEM
                            .getKey(stack.getItem()).toString();

                        CRAFTABLE.add(itemId);
                    }
                }
            }
        }

        ItemResearch.LOGGER.info(
            "Found {} craftable items.", CRAFTABLE.size()
        );
    }

    public static boolean isCraftable(String itemId) {
        return CRAFTABLE.contains(itemId);
    }
}