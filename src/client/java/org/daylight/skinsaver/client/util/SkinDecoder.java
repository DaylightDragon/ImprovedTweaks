package org.daylight.skinsaver.client.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.daylight.skinsaver.SkinSaver;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SkinDecoder {
    private static final Logger log = LogManager.getLogger(SkinSaver.MOD_ID);

    public static String extractSkinUrl(String base64Skin) {
        try {
            byte[] decoded = Base64.getDecoder().decode(base64Skin);
            String json = new String(decoded, StandardCharsets.UTF_8);

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject textures = root.getAsJsonObject("textures");
            if (textures != null) {
                JsonObject skin = textures.getAsJsonObject("SKIN");
                if (skin != null) {
                    return skin.get("url").getAsString();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to decode skin for player: {}", e.getMessage());
        }
        return null;
    }

    public static SkinInfo extractSkinInfo(String base64Skin) {
        SkinInfo info = new SkinInfo();
        try {
            byte[] decoded = Base64.getDecoder().decode(base64Skin);
            String json = new String(decoded, StandardCharsets.UTF_8);

            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            // Профиль
            if (root.has("profileName")) {
                info.profileName = root.get("profileName").getAsString();
            }

            // Текстуры
            JsonObject textures = root.getAsJsonObject("textures");
            if (textures != null) {
                JsonObject skin = textures.getAsJsonObject("SKIN");
                if (skin != null) {
                    info.skinUrl = skin.get("url").getAsString();
                    if (skin.has("metadata")) {
                        JsonObject metadata = skin.getAsJsonObject("metadata");
                        if (metadata != null && metadata.has("model")) {
                            info.modelType = metadata.get("model").getAsString();
                        }
                    }
                }

                JsonObject cape = textures.getAsJsonObject("CAPE");
                if (cape != null) {
                    info.capeUrl = cape.get("url").getAsString();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to extract skin info: {}", e.getMessage());
        }
        return info;
    }

    public static class SkinInfo {
        public String profileName;
        public String skinUrl;
        public String capeUrl;
        public String modelType = "classic"; // "slim" или "classic"
    }
}
