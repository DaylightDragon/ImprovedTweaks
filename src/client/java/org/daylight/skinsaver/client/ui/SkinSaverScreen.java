package org.daylight.skinsaver.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.daylight.skinsaver.client.SkinSaverClient;
import org.daylight.skinsaver.client.data.CachedPlayer;
import org.daylight.skinsaver.client.util.SkinSaverUtils;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class SkinSaverScreen extends Screen {
    private static final int GRADIENT_TOP = 0xC0102030;
    private static final int GRADIENT_BOTTOM = 0xD0304050;

    // Размеры сетки
    private static final int CARD_SIZE = 60; // Немного увеличим карточки, чтобы влезли длинные имена
    private static final int PADDING = 6;
    private static final int HEAD_SIZE = 24;

    private EditBox searchBox;
    private Button tabOnlineButton;
    private Button tabOfflineButton;
    private Button saveButton;

    private boolean showOnlineTab = true; // Текущая вкладка
    private int scrollOffset = 0; // Скролл

    // Храним выбранного игрока для кнопки сохранения
    private CachedPlayer selectedPlayer = null;

    public SkinSaverScreen() {
        super(Component.literal("Skin Saver"));
    }

    public static void openPlayerList() {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(new SkinSaverScreen()));
    }

    @Override
    protected void init() {
        // Поиск
        this.searchBox = new EditBox(this.font, this.width / 2 - 100, 22, 200, 16, Component.literal("Search..."));
        this.searchBox.setResponder(s -> {});
        this.addRenderableWidget(this.searchBox);

        // Вкладки
        int tabWidth = 80;
        this.tabOnlineButton = Button.builder(Component.literal("Online"), btn -> {
            showOnlineTab = true;
            btn.active = false;
            tabOfflineButton.active = true;
            selectedPlayer = null; // Сбрасываем выбор при смене вкладки
        }).bounds(this.width / 2 - 10 - tabWidth, 42, tabWidth, 20).build();

        this.tabOfflineButton = Button.builder(Component.literal("Offline"), btn -> {
            showOnlineTab = false;
            btn.active = false;
            tabOnlineButton.active = true;
            selectedPlayer = null;
        }).bounds(this.width / 2 + 10, 42, tabWidth, 20).build();

        this.tabOnlineButton.active = false; // По умолчанию выбрана онлайн
        this.addRenderableWidget(tabOnlineButton);
        this.addRenderableWidget(tabOfflineButton);

        // Кнопка "Сохранить" (снизу)
        this.saveButton = Button.builder(
                Component.literal("Save Selected"),
                btn -> {
                    if (selectedPlayer != null) {
                        SkinSaverUtils.grabSkin(selectedPlayer.getName());
                    }
                }
        ).bounds(this.width / 2 - 100, this.height - 25, 98, 20).build();

        this.addRenderableWidget(Button.builder(
                Component.literal("Close"),
                btn -> this.onClose()
        ).bounds(this.width / 2 + 2, this.height - 25, 98, 20).build());

        this.addRenderableWidget(saveButton);
    }

    // Метод для обновления списка из вашего тика (вызывать его из ClientTickEvents)
    public void refreshList() {
        // Поскольку мы рисуем всё в цикле "на лету", физически перестраивать список не нужно.
        // Но мы вызываем перерисовку экрана, чтобы подхватить новых игроков.
        // В 26.2 это делается простой установкой флага.
        Minecraft.getInstance().setScreen(this); // Вызывает перерисовку
    }

    // Получаем игрока по координатам мыши
    private CachedPlayer getPlayerAt(int mx, int my) {
        List<CachedPlayer> list = getFilteredPlayers();
        int startY = 70 + scrollOffset;
        int cols = Math.max(1, (this.width - 20) / CARD_SIZE);

        for (int i = 0; i < list.size(); i++) {
            int row = i / cols;
            int col = i % cols;
            int x = 10 + col * CARD_SIZE;
            int y = startY + row * CARD_SIZE;

            if (mx >= x && mx <= x + CARD_SIZE - PADDING &&
                    my >= y && my <= y + CARD_SIZE - PADDING) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) { // ЛКМ
            CachedPlayer hovered = getPlayerAt((int) event.x(), (int) event.y());
            if (hovered != null) {
                selectedPlayer = hovered;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private List<CachedPlayer> getFilteredPlayers() {
        List<CachedPlayer> all = SkinSaverClient.getPlayerCache().getAllPlayers();
        Predicate<CachedPlayer> filter = p -> p.getName().toLowerCase().contains(searchBox.getValue().toLowerCase());
        List<CachedPlayer> result = new ArrayList<>();
        for (CachedPlayer p : all) {
            if (!filter.test(p)) continue;
            if (showOnlineTab && p.isOnline()) result.add(p);
            if (!showOnlineTab && !p.isOnline()) result.add(p);
        }
        return result;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        this.scrollOffset += (int) (scrollY * -15);
        int maxScroll = Math.max(0, (getFilteredPlayers().size() / Math.max(1, (this.width - 20) / CARD_SIZE) + 1) * CARD_SIZE - (this.height - 100));
        this.scrollOffset = Math.max(-maxScroll, Math.min(0, this.scrollOffset));
        return true;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fillGradient(0, 0, this.width, this.height, GRADIENT_TOP, GRADIENT_BOTTOM);
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 5, -1);

        List<CachedPlayer> displayList = getFilteredPlayers();
        int startY = 70 + scrollOffset;
        int cols = Math.max(1, (this.width - 20) / CARD_SIZE);

        for (int i = 0; i < displayList.size(); i++) {
            int row = i / cols;
            int col = i % cols;

            int x = 10 + col * CARD_SIZE;
            int y = startY + row * CARD_SIZE;

            // Если элемент вышел за пределы видимости, не рисуем
            if (y + CARD_SIZE < 60 || y > this.height - 30) continue;

            CachedPlayer player = displayList.get(i);
            boolean isHovered = (mouseX >= x && mouseX <= x + CARD_SIZE - PADDING &&
                    mouseY >= y && mouseY <= y + CARD_SIZE - PADDING);
            boolean isSelected = (player == selectedPlayer);

            // Фон карточки
            int bgColor;
            if (isSelected) {
                bgColor = 0x4466BBBB; // Синеватый, если выбран
            } else if (isHovered) {
                bgColor = 0x33446677; // Светло-серый при наведении
            } else {
                bgColor = 0x22112233; // Темный по умолчанию
            }
            graphics.fill(x, y, x + CARD_SIZE - PADDING, y + CARD_SIZE - PADDING, bgColor);

            // ЗАГЛУШКА: Квадрат под голову (позже замените на SkinRenderer)
            int headX = x + (CARD_SIZE - PADDING - HEAD_SIZE)/2;
            graphics.fill(headX, y + 4, headX + HEAD_SIZE, y + 4 + HEAD_SIZE, 0xFF555555);

            // Если есть игрок и он выбран, можно подсветить голову
            if (isSelected) {
                graphics.fill(headX, y + 4, headX + HEAD_SIZE, y + 4 + HEAD_SIZE, 0x88FFFFFF);
            }

            // Имя (обрезаем, если слишком длинное)
            String name = player.getName();
            int maxNameWidth = CARD_SIZE - PADDING - 6;
            if (this.font.width(name) > maxNameWidth) {
                name = this.font.plainSubstrByWidth(name, maxNameWidth - this.font.width("...")) + "...";
            }

            // Рисуем имя. Если выбран - чуть ярче.
            int color = isSelected ? -1 : 0xFFAAAAAA;
            graphics.text(this.font, name, x + 4, y + CARD_SIZE - PADDING - 10, color);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}