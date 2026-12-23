/*
 * SPDX-License-Identifier: MIT AND CC0-1.0
 *
 * Research methodology adapted from Researcher.
 * Copyright © 2024 EmptyStar <https://github.com/EmptyStar>
 *
 * Original contributions are dedicated under CC0 1.0 Universal.
 * Adapted material retains the MIT License.
 *
 * See LICENSES/MIT.txt and LICENSES/CC0-1.0.txt.
 */

package com.thunderbirdkwan.itemresearch;

import java.util.Set;
import java.util.Collections;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ResearchRules {

    public static final int MAX_LEVEL = 10;
    public static final int POINTS_PER_ITEM = 100;
    public static final double LEVEL_SCALE = 1.25;

    private static final Set<String> RESEARCH_TAGS = Set.of(
        "minecraft:planks",
        "minecraft:logs",
        "minecraft:leaves",
        "minecraft:saplings",
        "minecraft:dirt",
        "minecraft:sand",
        "minecraft:wool",
        "minecraft:stone_crafting_materials",
        "minecraft:stone_tool_materials",
        "c:stones",
        "c:cobblestones",
        "c:ingots",
        "c:gems",
        "c:ores",
        "c:raw_materials",
        "c:foods",
        "c:seeds"
    );

    public static int baseCost(String itemId) {

        int base = 600;

        Identifier id = Identifier.parse(itemId);

        boolean mapgen =
            ResearchWorldgen.isReferenced(itemId);

        boolean craftable =
            ResearchRecipes.isCraftable(itemId);

        if (!mapgen) {
            base -= 400;
        }

        if (BuiltInRegistries.ITEM.containsKey(id)) {

            ItemStack stack = new ItemStack(
                BuiltInRegistries.ITEM.getValue(id)
            );

            if (stack.getMaxStackSize() < 64) {
                base -= 250;
            }
        }

        if (!mapgen && !craftable) {
            base -= 250;
        }

        return Math.max(base, POINTS_PER_ITEM);
    }

    public static long levelCost(int base, int level) {

        return 100L * Math.round(
            base * Math.pow(level, LEVEL_SCALE) / 100.0
        );
    }

    public static long requiredPoints(String itemId) {

        int base = baseCost(itemId);
        long total = 0;

        for (int level = 1; level <= MAX_LEVEL; level++) {
            total += levelCost(base, level);
        }

        return total;
    }

    public static Set<String> groups(String itemId) {

        if (itemId.isEmpty()) {
            return Set.of();
        }

        Identifier id = Identifier.parse(itemId);

        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            return Set.of();
        }

        return BuiltInRegistries.ITEM.getValue(id)
            .builtInRegistryHolder()
            .tags()
            .map(tag -> tag.location().toString())
            .filter(RESEARCH_TAGS::contains)
            .collect(Collectors.toSet());
    }

    public static boolean sharesGroup(
            String first, String second) {

        return !Collections.disjoint(
            groups(first), groups(second)
        );
    }

    public static int completedLevels(
            String itemId, long points) {

        int base = baseCost(itemId);
        int completed = 0;

        for (int level = 1; level <= MAX_LEVEL; level++) {

            long cost = levelCost(base, level);

            if (points < cost) {
                break;
            }

            points -= cost;
            completed++;
        }

        return completed;
    }
}