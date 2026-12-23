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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class ResearchData extends SavedData {

    private record PlayerState(
        Map<String, Long> points,
        String focus,
        int bonus,
        List<String> unlocked
    ) {}

    private static final Codec<PlayerState> PLAYER_CODEC =
        RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.LONG)
                .fieldOf("points")
                .forGetter(PlayerState::points),
            Codec.STRING.fieldOf("focus")
                .forGetter(PlayerState::focus),
            Codec.INT.fieldOf("bonus")
                .forGetter(PlayerState::bonus),
            Codec.STRING.listOf()
                .optionalFieldOf("unlocked", List.of())
                .forGetter(PlayerState::unlocked)
        ).apply(instance, PlayerState::new));

    private final Map<String, PlayerState> players =
        new HashMap<>();

    public ResearchData() {
    }

    private ResearchData(Map<String, PlayerState> saved) {
        saved.forEach((id, state) ->
            players.put(id, new PlayerState(
                new HashMap<>(state.points()),
                state.focus(),
                state.bonus(),
                new ArrayList<>(state.unlocked())
            ))
        );
    }

    private static final Codec<ResearchData> CODEC =
        Codec.unboundedMap(Codec.STRING, PLAYER_CODEC)
            .xmap(ResearchData::new, data -> data.players);

    private static final SavedDataType<ResearchData> TYPE =
        new SavedDataType<>(
            Identifier.fromNamespaceAndPath(
                "itemresearch", "points"
            ),
            ResearchData::new,
            CODEC,
            null
        );

    public static ResearchData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public long getProgress(UUID playerId, String itemId) {

        PlayerState state = players.get(playerId.toString());

        if (state == null) {
            return 0;
        }

        return state.points().getOrDefault(itemId, 0L);
    }

    public boolean isUnlocked(UUID playerId, String itemId) {

        PlayerState state = players.get(playerId.toString());

        return state != null
            && state.unlocked().contains(itemId);
    }

    public void sealCompleted() {

        int added = 0;

        for (PlayerState state : players.values()) {

            for (var entry : state.points().entrySet()) {

                String itemId = entry.getKey();

                if (!state.unlocked().contains(itemId)
                        && entry.getValue() >=
                            ResearchRules.requiredPoints(itemId)) {

                    state.unlocked().add(itemId);
                    added++;
                }
            }
        }

        if (added > 0) {
            setDirty();
        }

        ItemResearch.LOGGER.info(
            "Preserved {} previously completed research records.",
            added
        );
    }

    public int estimateRemaining(
            UUID playerId, String itemId, boolean focused) {

        String id = playerId.toString();

        PlayerState state = players.get(id);

        ResearchData simulation = state == null
            ? new ResearchData()
            : new ResearchData(Map.of(id, state));

        return simulation.addResearch(
            playerId, itemId, Integer.MAX_VALUE, focused
        );
    }

    public int addResearch(
            UUID playerId, String itemId, int amount) {

        return addResearch(
            playerId, itemId, amount, true
        );
    }

    private int addResearch(
            UUID playerId, String itemId,
            int amount, boolean focused) {

        String id = playerId.toString();

        PlayerState state = players.computeIfAbsent(
            id, key -> new PlayerState(
                new HashMap<>(), "", 0,
                new ArrayList<>()
            )
        );

        if (state.unlocked().contains(itemId)) {
            return 0;
        }

        long required = ResearchRules.requiredPoints(itemId);
        long total = state.points().getOrDefault(itemId, 0L);

        String focus = state.focus();
        int bonus = state.bonus();
        int accepted = 0;

        while (accepted < amount && total < required) {

            if (!focused) {
                bonus = 0;
            } else if (itemId.equals(focus)) {
                bonus = Math.min(bonus + 5, 150);
            } else if (ResearchRules.sharesGroup(itemId, focus)) {
                bonus = Math.min(bonus + 1, 150);
            } else {
                bonus = 0;
            }

            focus = itemId;

            int groupBonus = 0;

            for (var entry : state.points().entrySet()) {

                if (ResearchRules.sharesGroup(
                        itemId, entry.getKey())) {

                    if (state.unlocked().contains(entry.getKey())) {

                        groupBonus += ResearchRules.MAX_LEVEL;

                    } else {

                        groupBonus += ResearchRules.completedLevels(
                            entry.getKey(), entry.getValue()
                        );
                    }
                }
            }

            groupBonus = Math.min(groupBonus, 100);

            total = Math.min(
                required,
                total + ResearchRules.POINTS_PER_ITEM
                      + bonus + groupBonus
            );

            state.points().put(itemId, total);

            accepted++;
        }

        if (accepted > 0) {

            state.points().put(itemId, total);

            if (total >= required) {
                state.unlocked().add(itemId);
            }

            players.put(id, new PlayerState(
                state.points(), focus, bonus,
                state.unlocked()
            ));

            setDirty();
        }

        return accepted;
    }
}