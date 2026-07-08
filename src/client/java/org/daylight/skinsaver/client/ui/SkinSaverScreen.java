package org.daylight.skinsaver.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.daylight.skinsaver.SkinSaver;
import org.daylight.skinsaver.client.SkinSaverClient;
import org.daylight.skinsaver.client.data.CachedPlayer;
import org.daylight.skinsaver.client.util.SkinSaverUtils;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class SkinSaverScreen extends Screen {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(SkinSaver.MOD_ID, "textures/gui/background.png");
    private final List<CachedPlayer> players;

    protected SkinSaverScreen(List<CachedPlayer> players) {
        super(Component.literal("Skin Saver - Player List"));
        this.players = players;
    }

    public static void openPlayerList() {
        // Важно: оборачиваем в execute, чтобы избежать конфликтов при вызове из команды
        Minecraft.getInstance().execute(() -> {
            var cache = SkinSaverClient.getPlayerCache();
            var players = cache.getAllPlayers();
            Minecraft.getInstance().setScreen(new SkinSaverScreen(players));
        });
    }

    @Override
    protected void init() {
        int y = 20;
        for (CachedPlayer player : players) {
            if (y > height - 60) break;

            int finalY = y;
            this.addRenderableWidget(Button.builder(
                    Component.literal(player.getName()),
                    button -> {
                        SkinSaverUtils.grabSkin(player.getName());
                        // Можно закрыть экран после нажатия
                        // this.onClose();
                    }
            ).bounds(width / 2 - 100, finalY, 200, 20).build());

            y += 25;
        }

        // Кнопка закрытия
        this.addRenderableWidget(Button.builder(
                Component.literal("Close"),
                button -> this.onClose()
        ).bounds(width / 2 - 100, height - 30, 200, 20).build());
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Рисуем заголовок
        graphics.centeredText(
                font,
                title,
                width / 2,
                5,
                0xFFFFFF
        );

        // ВАЖНО: вызываем super, чтобы отрисовались все кнопки (виджеты)
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(final @NonNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        // ОБЯЗАТЕЛЬНО: сначала вызываем родительский, чтобы очистить буфер и наложить стандартный слой
        super.extractBackground(graphics, mouseX, mouseY, a);

        // Добавляем полупрозрачный затемненный фон (как в DeathScreen)
        // 1615855616 = 0x60404040 (темно-серый с прозрачностью)
        // -1602211792 = 0x9F404040 (еще более темный)
        graphics.fillGradient(0, 0, this.width, this.height, 1615855616, -1602211792);

        // Если у вас есть своя текстура фона, рисуйте её здесь, но super.fillGradient уже сделал базовый слой
        // graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }
}
