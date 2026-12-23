// SPDX-License-Identifier: CC0-1.0

package com.thunderbirdkwan.itemresearch;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.IdentifierArgument;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemResearch implements ModInitializer {

    public static final String MOD_ID = "itemresearch";
    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        LOGGER.info("Item Research initialized.");

	ServerLifecycleEvents.SERVER_STARTED.register(server -> {
	    ResearchRecipes.scan(server);
	    ResearchWorldgen.scan(server);
	    ResearchData.get(server).sealCompleted();
	});

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(
                Commands.literal("research")
                    .then(Commands.literal("list")
                        .executes(context ->
                            ResearchCatalogue.list(context, 1))
                        .then(Commands.argument("page",
                                IntegerArgumentType.integer(1))
                            .executes(context ->
                                ResearchCatalogue.list(context,
                                    IntegerArgumentType.getInteger(
                                        context, "page"))))));

            dispatcher.register(
                Commands.literal("research")

                    .executes(context ->
                        research(context, 0))

                    .then(Commands.literal("sacrifice")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                            .executes(context -> research(context,
                                IntegerArgumentType.getInteger(context, "amount"))))
                        .then(Commands.literal("all")
                            .executes(context -> research(context,
                                context.getSource().getPlayerOrException()
                                    .getMainHandItem().getCount()))))

                    .then(Commands.literal("duplicate")
                        .then(Commands.argument(
                                "item", IdentifierArgument.id())
                            .suggests(ResearchCatalogue::suggestUnlocked)
                            .executes(ResearchDuplication::duplicate)
                        )
                    )
            );
        });
    }

    private static int research(
            CommandContext<CommandSourceStack> context,
            int amount) throws CommandSyntaxException {

        ServerPlayer player =
            context.getSource().getPlayerOrException();

        ItemStack stack = player.getMainHandItem();

        if (stack.isEmpty()) {
            context.getSource().sendFailure(
                Component.literal("You must be holding an item.")
            );
            return 0;
        }

        String itemId = BuiltInRegistries.ITEM
            .getKey(stack.getItem()).toString();

        ResearchData data =
            ResearchData.get(context.getSource().getServer());

        if (amount == 0) {

            long total = data.getProgress(player.getUUID(), itemId);

            context.getSource().sendSuccess(
                () -> Component.literal(
                    "Item: " + itemId
                    + " | Held: " + stack.getCount()
                    + " | Research points: " + total
                    + "/" + ResearchRules.requiredPoints(itemId)
                    + " | Unfocused remaining: "
                    + data.estimateRemaining(
                        player.getUUID(), itemId, false)
                    + " | Focused remaining: "
                    + data.estimateRemaining(
                        player.getUUID(), itemId, true)
                    + " | Unlocked: "
                    + data.isUnlocked(player.getUUID(), itemId)
                    + " | Base cost: " + ResearchRules.baseCost(itemId)
                    + " | Craftable: " + ResearchRecipes.isCraftable(itemId)
                    + " | Mapgen reference: " + ResearchWorldgen.isReferenced(itemId)
                    + " | Groups: " + ResearchRules.groups(itemId)
                ),
                false
            );

            return 1;
        }

        if (player.hasInfiniteMaterials() || player.isSpectator()) {
            context.getSource().sendFailure(
                Component.literal(
                    "Research requires normal gameplay."
                )
            );
            return 0;
        }

        if (amount > stack.getCount()) {
            context.getSource().sendFailure(
                Component.literal(
                    "You are not holding enough items."
                )
            );
            return 0;
        }

        int accepted = data.addResearch(
            player.getUUID(), itemId, amount
        );

        if (accepted == 0) {
            context.getSource().sendFailure(
                Component.literal("Research already completed.")
            );
            return 0;
        }

        stack.shrink(accepted);

        long total = data.getProgress(
            player.getUUID(), itemId
        );

        context.getSource().sendSuccess(
            () -> Component.literal(
                "Sacrificed: " + accepted
                + " | Item: " + itemId
                + " | Research points: " + total
            ),
            false
        );

        return 1;
    }
}