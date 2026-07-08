package org.daylight.skinsaver.client.data;

import com.mojang.authlib.properties.Property;
import net.minecraft.world.entity.player.Player;
import org.daylight.skinsaver.client.util.SkinDecoder;

import java.util.UUID;

public class CachedPlayer {
    private final UUID uuid;
    private final String name;
    private String skinData; // Base64 encoded skin
    private String skinUrl;
    private long lastUpdateTime;
    private boolean online;

    public CachedPlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public void updateSkinData(Player player) {
        // Получаем скин через GameProfile
        var properties = player.getGameProfile().properties();
        var textures = properties.get("textures");

        if (!textures.isEmpty()) {
            Property texture = textures.iterator().next();
            this.skinData = texture.value();

            // Декодируем URL скина
            this.skinUrl = SkinDecoder.extractSkinUrl(skinData);
            this.lastUpdateTime = System.currentTimeMillis();
            this.online = true;
        }
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public String getSkinData() { return skinData; }
    public String getSkinUrl() { return skinUrl; }
    public long getLastUpdateTime() { return lastUpdateTime; }
    public void setOnline(boolean online) { this.online = online; }
    public boolean isOnline() { return online; }
}
