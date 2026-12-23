// SPDX-License-Identifier: CC0-1.0

package com.thunderbirdkwan.itemresearch;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ResearchDuplication {

    public static int duplicate(
            CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {

        ServerPlayer player =
            context.getSource().getPlayerOrException();

        if (player.hasInfiniteMaterials() || player.isSpectator()) {
            return 0;
        }

        Identifier id =
            IdentifierArgument.getId(context, "item");

        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            context.getSource().sendFailure(
                Component.literal("Unknown item: " + id)
            );
            return 0;
        }

        Item item = BuiltInRegistries.ITEM.getValue(id);

        ResearchData data =
            ResearchData.get(context.getSource().getServer());

        long progress = data.getProgress(
            player.getUUID(), id.toString()
        );

        long required =
            ResearchRules.requiredPoints(id.toString());

        if (!data.isUnlocked(player.getUUID(), id.toString())) {
            context.getSource().sendFailure(
                Component.literal(
                    "Research incomplete: "
                    + progress + "/" + required
                )
            );
            return 0;
        }

        ItemStack stack = new ItemStack(item);

        if (stack.isEmpty()) {
            return 0;
        }

        int quantity = stack.getMaxStackSize();
        stack.setCount(quantity);

        player.getInventory().add(stack);

        int delivered = quantity - stack.getCount();

        if (delivered == 0) {
            context.getSource().sendFailure(
                Component.literal("Inventory is full.")
            );
            return 0;
        }

        context.getSource().sendSuccess(
            () -> Component.literal(
                "Duplicated: " + delivered + " " + id
            ),
            false
        );

        return 1;
    }
}