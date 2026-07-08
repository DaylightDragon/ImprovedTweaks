package org.daylight.skinsaver.client.config.category;

import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorButton;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;
import org.daylight.skinsaver.client.SkinSaverClient;

public class UiCategory {
    @Expose
    @ConfigOption(name = "Edit UI", desc = "Enter GUI editor")
    @ConfigEditorButton(buttonText = "Edit UI")
    public Runnable editUiButton = SkinSaverClient::openEditUiScreen;
}
