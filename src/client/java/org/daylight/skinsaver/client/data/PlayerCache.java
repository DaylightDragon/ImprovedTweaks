package org.daylight.skinsaver.client.data;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerCache {
    private final Map<UUID, CachedPlayer> playerMap = new ConcurrentHashMap<>();
    private long lastUpdateTime = 0;
    private static final long UPDATE_INTERVAL = 5000; // 5 секунд

    public void update(List<AbstractClientPlayer> players) {
        long now = System.currentTimeMillis();
        if (now - lastUpdateTime < UPDATE_INTERVAL) return;

        lastUpdateTime = now;

        for (CachedPlayer cached : playerMap.values()) {
            cached.setOnline(false);
        }

        for (Player player : players) {
            if (player == null) continue;

            UUID uuid = player.getUUID();
            GameProfile profile = player.getGameProfile();

            // Проверяем, что это реальный игрок (не NPC, не фейковый)
            if (isValidPlayer(player)) {
                CachedPlayer cached = playerMap.computeIfAbsent(uuid,
                        k -> new CachedPlayer(uuid, profile.name()));

                cached.setOnline(true);
                cached.updateSkinData(player);
            }
        }

        // Очищаем игроков, которые вышли
        cleanup(players);
    }

    private boolean isValidPlayer(Player player) {
        // Проверки на NPC, фейковых игроков и т.д.
        if (player instanceof net.minecraft.world.entity.npc.Npc) return false;
        if(Minecraft.getInstance().getConnection() == null) return false;

        // Проверка через PlayerInfo (если доступен)
        PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(player.getUUID());
        if (info == null) return false;

        // Проверка на наличие текстур
        return !info.getProfile().properties().get("textures").isEmpty();
    }

    private void cleanup(List<AbstractClientPlayer> currentPlayers) {
        Set<UUID> currentUuids = new HashSet<>();
        for (Player player : currentPlayers) {
            currentUuids.add(player.getUUID());
        }

        playerMap.entrySet().removeIf(entry -> !currentUuids.contains(entry.getKey()));
    }

    public List<CachedPlayer> getAllPlayers() {
        return new ArrayList<>(playerMap.values());
    }

    public CachedPlayer getPlayer(UUID uuid) {
        return playerMap.get(uuid);
    }

    public void clear() {
        playerMap.clear();
    }
}
