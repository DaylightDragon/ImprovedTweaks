package org.daylight.skinsaver.client.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.resources.Identifier;
import org.daylight.skinsaver.SkinSaver;
import org.daylight.skinsaver.client.SkinSaverClient;

public class ModKeyBindings {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(SkinSaver.MOD_ID, "main_category"));

    public static KeyMapping OPEN_UI_EDITOR;
    public static KeyMapping TEST1;

    public static boolean prevOpenUiEditorDown = false;
    public static boolean prevTest1Down = false;

    public static void register() {
        OPEN_UI_EDITOR = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key." + SkinSaver.MOD_ID + ".open_ui_editor",
                        InputConstants.Type.KEYSYM,
                        InputConstants.UNKNOWN.getValue(),
                        CATEGORY
                )
        );

        TEST1 = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key." + SkinSaver.MOD_ID + ".test1",
                        InputConstants.Type.KEYSYM,
                        InputConstants.UNKNOWN.getValue(),
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client == null || client.getWindow() == null || client.screen instanceof KeyBindsScreen) return;
            Window window = client.getWindow();

            InputConstants.Key boundKey = KeyMappingHelper.getBoundKeyOf(OPEN_UI_EDITOR);
            if (boundKey.getType() == InputConstants.Type.KEYSYM) {
                if(boundKey.getValue() != -1) {
                    boolean down = InputConstants.isKeyDown(window, boundKey.getValue());
                    if (down && !prevOpenUiEditorDown) {
                        SkinSaverClient.openConfigScreen();
                    }
                    prevOpenUiEditorDown = down;
                }
            }

            boundKey = KeyMappingHelper.getBoundKeyOf(TEST1);
            if (boundKey.getType() == InputConstants.Type.KEYSYM) {
                if(boundKey.getValue() != -1) {
                    boolean down = InputConstants.isKeyDown(window, boundKey.getValue());
                    if (down && !prevTest1Down) {
                        System.out.println("Test ");

                    }
                    prevTest1Down = down;
                }
            }
        });
    }
}
