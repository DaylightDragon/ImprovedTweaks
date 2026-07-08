package org.daylight.skinsaver.client.config.category;

import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;

public class MiningCategory {
    @Expose
    @ConfigOption(name = "Commissions Overlay", desc = "Enable commissions overlay")
    @ConfigEditorBoolean
    public boolean commissionsOverlayEnabled = true;
}
