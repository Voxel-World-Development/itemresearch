// SPDX-License-Identifier: CC0-1.0

package com.thunderbirdkwan.itemresearch;

import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Items;

public class ResearchWorldgen {

    private static final Set<String> NATURAL_ITEMS =
        new HashSet<>();

    private static final Set<Identifier> NATURAL_BLOCKS =
        new HashSet<>();

    public static void scan(MinecraftServer server) {

        NATURAL_ITEMS.clear();
        NATURAL_BLOCKS.clear();

        var resources = server.getResourceManager()
            .listResources(
                "worldgen",
                id -> id.getPath().endsWith(".json")
            );

        for (var entry : resources.entrySet()) {

            try (var reader = entry.getValue().openAsReader()) {

                JsonElement json = JsonParser.parseReader(reader);

                inspect(json);

            } catch (Exception e) {

                ItemResearch.LOGGER.warn(
                    "Could not inspect worldgen resource {}",
                    entry.getKey(), e
                );
            }
        }

        int directItems = NATURAL_ITEMS.size();

        ItemResearch.LOGGER.info(
            "Inspected {} worldgen resources; found {} item references.",
            resources.size(), directItems
        );

        for (Identifier blockId : NATURAL_BLOCKS) {

            var block = BuiltInRegistries.BLOCK.getValue(blockId);

            block.getLootTable().ifPresent(key ->
                inspectLootTable(server, key.identifier())
            );
        }

        ItemResearch.LOGGER.info(
            "Found {} additional items from block drops.",
            NATURAL_ITEMS.size() - directItems
        );

        ItemResearch.LOGGER.info(
            "Total mapgen-related items: {}",
            NATURAL_ITEMS.size()
        );
    }

    private static void inspect(JsonElement element) {

        if (element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isString()) {

            inspectBlockId(element.getAsString());

        } else if (element.isJsonObject()) {

            for (var entry :
                    element.getAsJsonObject().entrySet()) {

                inspect(entry.getValue());
            }

        } else if (element.isJsonArray()) {

            for (var child : element.getAsJsonArray()) {
                inspect(child);
            }
        }
    }

    private static void inspectBlockId(String value) {

        Identifier id = Identifier.tryParse(value);

        if (id == null) {
            return;
        }

        if (!BuiltInRegistries.BLOCK.containsKey(id)) {
            return;
        }

        NATURAL_BLOCKS.add(id);

        var block = BuiltInRegistries.BLOCK.getValue(id);
        var item = block.asItem();

        if (item != Items.AIR) {

            NATURAL_ITEMS.add(
                BuiltInRegistries.ITEM
                    .getKey(item).toString()
            );
        }
    }

    private static void inspectLootTable(
            MinecraftServer server, Identifier tableId) {

        Identifier resourceId =
            Identifier.fromNamespaceAndPath(
                tableId.getNamespace(),
                "loot_table/" + tableId.getPath() + ".json"
            );

        var resource = server.getResourceManager()
            .getResource(resourceId);

        if (resource.isEmpty()) {
            return;
        }

        try (var reader = resource.get().openAsReader()) {

            inspectLoot(JsonParser.parseReader(reader));

        } catch (Exception e) {

            ItemResearch.LOGGER.warn(
                "Could not inspect loot table {}",
                tableId, e
            );
        }
    }

    private static void inspectLoot(JsonElement element) {

        if (element.isJsonObject()) {

            var object = element.getAsJsonObject();

            if (object.has("type")
                    && object.get("type").isJsonPrimitive()
                    && object.get("type").getAsString()
                        .equals("minecraft:item")
                    && object.has("name")
                    && object.get("name").isJsonPrimitive()) {

                Identifier id = Identifier.tryParse(
                    object.get("name").getAsString()
                );

                if (id != null
                        && BuiltInRegistries.ITEM.containsKey(id)) {

                    NATURAL_ITEMS.add(id.toString());
                }
            }

            for (var entry : object.entrySet()) {
                inspectLoot(entry.getValue());
            }

        } else if (element.isJsonArray()) {

            for (var child : element.getAsJsonArray()) {
                inspectLoot(child);
            }
        }
    }

    public static boolean isReferenced(String itemId) {
        return NATURAL_ITEMS.contains(itemId);
    }
}