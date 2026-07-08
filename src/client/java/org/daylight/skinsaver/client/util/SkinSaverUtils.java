package org.daylight.skinsaver.client.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.daylight.skinsaver.SkinSaver;
import org.daylight.skinsaver.client.SkinSaverClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;

public class SkinSaverUtils {
    private static final Logger log = LogManager.getLogger(SkinSaver.MOD_ID);
    private static final Minecraft mc = Minecraft.getInstance();

    private static final Path SKINS_DIR = FabricLoader.getInstance().getGameDir().resolve("saved_skins");

    static {
        SKINS_DIR.toFile().mkdirs();
    }

    public static void grabSkin(String playerName) {
        var cache = SkinSaverClient.getPlayerCache();
        var player = cache.getAllPlayers().stream()
                .filter(p -> p.getName().equals(playerName))
                .findFirst()
                .orElse(null);

        if (player == null && mc.player != null) {
            mc.player.sendSystemMessage(
                    Component.literal("Player not found: " + playerName)
                            .withStyle(ChatFormatting.RED)
            );
            return;
        }

        if (player != null) {
            String skinUrl = player.getSkinUrl();
            if (skinUrl == null && mc.player != null) {
                mc.player.sendSystemMessage(
                        Component.literal("No skin found for player: " + playerName)
                                .withStyle(ChatFormatting.RED)
                );
                return;
            }

            downloadSkin(skinUrl, playerName);
        }
    }

    private static void downloadSkin(String url, String playerName) {
        try {
            URI uri = new URI(url);
            try (InputStream in = uri.toURL().openStream()) {
                File file = SKINS_DIR.resolve(playerName + ".png").toFile();
                try (FileOutputStream out = new FileOutputStream(file)) {
                    in.transferTo(out);
                }

                if(mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("Skin saved: " + file.getPath())
                                    .withStyle(ChatFormatting.GREEN)
                    );
                }
            }
        } catch (Exception e) {
            log.error("Failed to download skin: {}", e.getMessage());
        }
    }
}
