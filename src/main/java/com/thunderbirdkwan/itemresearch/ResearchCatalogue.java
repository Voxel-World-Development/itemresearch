// SPDX-License-Identifier: CC0-1.0

package com.thunderbirdkwan.itemresearch;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

public class ResearchCatalogue {

    private static final int PAGE_SIZE = 10;

    public static CompletableFuture<Suggestions> suggestUnlocked(
            CommandContext<CommandSourceStack> context,
            SuggestionsBuilder builder)
            throws CommandSyntaxException {

        ServerPlayer player =
            context.getSource().getPlayerOrException();

        ResearchData data =
            ResearchData.get(context.getSource().getServer());

        String input =
            builder.getRemaining().toLowerCase(Locale.ROOT);

        for (var item : BuiltInRegistries.ITEM) {

            String itemId =
                BuiltInRegistries.ITEM.getKey(item).toString();

            if (!data.isUnlocked(player.getUUID(), itemId)) {
                continue;
            }

            String path =
                itemId.substring(itemId.indexOf(':') + 1);

            if (itemId.startsWith(input)
                    || path.startsWith(input)) {

                builder.suggest(itemId);
            }
        }

        return builder.buildFuture();
    }

    public static int list(
            CommandContext<CommandSourceStack> context,
            int page) throws CommandSyntaxException {

        ServerPlayer player =
            context.getSource().getPlayerOrException();

        ResearchData data =
            ResearchData.get(context.getSource().getServer());

        List<String> unlocked = new ArrayList<>();

        for (var item : BuiltInRegistries.ITEM) {

            String itemId =
                BuiltInRegistries.ITEM.getKey(item).toString();

            if (data.isUnlocked(player.getUUID(), itemId)) {
                unlocked.add(itemId);
            }
        }

        Collections.sort(unlocked);

        if (unlocked.isEmpty()) {

            context.getSource().sendSuccess(
                () -> Component.literal(
                    "You have not completed research on any items."),
                false);

            return 1;
        }

        int totalPages =
            (unlocked.size() + PAGE_SIZE - 1) / PAGE_SIZE;

        if (page < 1 || page > totalPages) {

            context.getSource().sendFailure(
                Component.literal(
                    "Page must be between 1 and " + totalPages));

            return 0;
        }

        int start = (page - 1) * PAGE_SIZE;

        int end = Math.min(
            start + PAGE_SIZE, unlocked.size());

        String header =
            "Research catalogue | "
            + unlocked.size() + " unlocked items"
            + " | Page " + page + "/" + totalPages;

        context.getSource().sendSuccess(
            () -> Component.literal(header),
            false);

        for (int i = start; i < end; i++) {

            String itemId = unlocked.get(i);

            context.getSource().sendSuccess(
                () -> Component.literal("- " + itemId),
                false);
        }

        return 1;
    }
}