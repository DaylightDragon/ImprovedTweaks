package org.daylight.skinsaver.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.daylight.skinsaver.client.SkinSaverClient;
import org.daylight.skinsaver.client.data.CachedPlayer;
import org.daylight.skinsaver.client.data.PlayerCache;
import org.daylight.skinsaver.client.ui.SkinSaverScreen;
import org.daylight.skinsaver.client.util.SkinSaverUtils;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class SkinSaverCommands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            registerCommands(dispatcher);
        });
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(
                literal("skinsave")
                        .then(
                                literal("list")
                                        .executes(context -> {
                                            SkinSaverScreen.openPlayerList();
                                            return 0;
                                        })
                        )
                        .then(
                                literal("save")
                                        .then(
                                                argument("player", StringArgumentType.word())
                                                        .suggests((context, builder) -> {
                                                            PlayerCache cache = SkinSaverClient.getPlayerCache();
                                                            cache.getAllPlayers().stream()
                                                                    .map(CachedPlayer::getName)
                                                                    .forEach(builder::suggest);
                                                            return builder.buildFuture();
                                                        })
                                                        .executes(context -> {
                                                            String playerName = StringArgumentType.getString(context, "player");
                                                            SkinSaverUtils.grabSkin(playerName);
                                                            return 0;
                                                        })
                                        )
                        )
                        .then(
                                literal("reload")
                                        .executes(context -> {
                                            SkinSaverClient.getPlayerCache().clear();
                                            return 0;
                                        })
                        )
        );
    }
}
