package org.daylight.skinsaver.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.daylight.skinsaver.client.SkinSaverClient;
import org.daylight.skinsaver.client.data.CachedPlayer;
import org.daylight.skinsaver.client.util.SkinSaverUtils;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Predicate;

public class SkinSaverScreen extends Screen {
    private static final int GRADIENT_TOP = 0xC0102030;
    private static final int GRADIENT_BOTTOM = 0xD0304050;

    private final SkinList list;
    private EditBox searchBox;

    protected SkinSaverScreen() {
        super(Component.literal("Skin Saver"));
        this.list = new SkinList(this);
    }

    public static void openPlayerList() {
        Minecraft.getInstance().execute(() -> {
            Minecraft.getInstance().setScreen(new SkinSaverScreen());
        });
    }

    @Override
    protected void init() {
        this.searchBox = new EditBox(this.font, this.width / 2 - 100, 22, 200, 16, Component.literal("Search..."));
        this.searchBox.setResponder(this::onSearchChanged);
        this.addRenderableWidget(this.searchBox);

        this.list.setSize(this.width, this.height - 70);
        this.list.setY(45);
        this.addRenderableWidget(this.list);

        this.addRenderableWidget(Button.builder(
                Component.literal("Save Skin"),
                btn -> {
                    SkinList.Entry selected = list.getSelected();
                    if (selected != null) {
                        SkinSaverUtils.grabSkin(selected.getPlayer().getName());
                    }
                }
        ).bounds(this.width / 2 - 100, this.height - 25, 98, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Close"),
                btn -> this.onClose()
        ).bounds(this.width / 2 + 2, this.height - 25, 98, 20).build());
    }

    private void onSearchChanged(String query) {
        this.list.updateFilter(query);
    }

    public void refreshList() {
        this.list.refreshEntries();
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fillGradient(0, 0, this.width, this.height, GRADIENT_TOP, GRADIENT_BOTTOM);
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 5, 0xFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(null); }

    // --- Вложенный класс списка ---
    // ВАЖНО: В 26.2 НЕ переопределяем extractWidgetRenderState.
    // Родительский класс сам вызовет extractContent у Entry.
    public class SkinList extends ObjectSelectionList<SkinList.Entry> {
        private final List<CachedPlayer> allPlayers;
        private String currentFilter = "";

        public SkinList(SkinSaverScreen parent) {
            super(parent.minecraft, parent.width, parent.height - 70, 45, 22);
            this.allPlayers = SkinSaverClient.getPlayerCache().getAllPlayers();
            rebuildList();
        }

        public void updateFilter(String query) {
            this.currentFilter = query.toLowerCase();
            rebuildList();
        }

        public void refreshEntries() {
            this.allPlayers.clear();
            this.allPlayers.addAll(SkinSaverClient.getPlayerCache().getAllPlayers());
            rebuildList();
        }

        private void rebuildList() {
            this.clearEntries();
            Predicate<CachedPlayer> filter = p -> p.getName().toLowerCase().contains(currentFilter);

            boolean anyAdded = false;

            // Секция: Онлайн
            for (CachedPlayer player : allPlayers) {
                if (filter.test(player) && player.isOnline()) {
                    this.addEntry(new SkinList.PlayerEntry(player));
                    anyAdded = true;
                }
            }

            // Секция: Оффлайн
            for (CachedPlayer player : allPlayers) {
                if (filter.test(player) && !player.isOnline()) {
                    this.addEntry(new SkinList.PlayerEntry(player));
                    anyAdded = true;
                }
            }

            // Если список пуст (кэш пуст, или никто не прошел фильтр)
            if (!anyAdded) {
                this.addEntry(new SkinList.HeaderEntry(Component.literal("§7No players found...")));
            }
        }

        // --- Вложенный класс Entry ---
        public abstract class Entry extends ObjectSelectionList.Entry<Entry> {
            public abstract CachedPlayer getPlayer();
        }

        // Элемент с игроком
        public class PlayerEntry extends Entry {
            private final CachedPlayer player;
            private final Component displayName;

            public PlayerEntry(CachedPlayer player) {
                this.player = player;
                this.displayName = Component.literal(player.getName())
                        .withStyle(player.isOnline() ? net.minecraft.ChatFormatting.WHITE : net.minecraft.ChatFormatting.GRAY);
            }

            @Override
            public CachedPlayer getPlayer() { return player; }

            // В 26.2 сигнатура: extractContent(GuiGraphicsExtractor, int mouseX, int mouseY, boolean hovered, float partialTick)
            // Используем getContentX() и getContentY(), как в ванильном коде!
            @Override
            public void extractContent(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
                int left = this.getContentX();
                int top = this.getContentY();
                int width = this.getContentWidth();
                int height = this.getContentHeight();

                if (hovered) {
                    graphics.fill(left, top, left + width, top + height, 0x33FFFFFF);
                }

                // ВАЖНО: Используем -1, а не 0xFFFFFF. И используем this.minecraft.font
                graphics.text(font, displayName, left + 5, top + (height - 8) / 2, 0xAAAAAAAA);
            }

            @Override
            public @NonNull Component getNarration() {
                return Component.literal(player.getName());
            }
        }

        // Заголовок секции
        public class HeaderEntry extends Entry {
            private final Component text;

            public HeaderEntry(Component text) { this.text = text; }

            @Override
            public CachedPlayer getPlayer() { return null; }

            @Override
            public void extractContent(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
                int left = this.getContentX();
                int top = this.getContentY();
                int height = this.getContentHeight();

                graphics.text(font, text, left + 5, top + (height - 8) / 2, 0xAAAAAAAA);
            }

            @Override
            public @NonNull Component getNarration() {
                return text;
            }
        }
    }
}
