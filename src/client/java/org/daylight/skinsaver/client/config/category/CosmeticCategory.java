package org.daylight.skinsaver.client.config.category;

import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorSlider;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;

public class CosmeticCategory {
    @Expose
    @ConfigOption(name = "Dynamic Color Saturation", desc = "Saturation for dynamic colors in ui")
    @ConfigEditorSlider(minValue = 0, maxValue = 100, minStep = 5)
    public int saturation = 65;

    @Expose
    @ConfigOption(name = "Dynamic Color Brightness", desc = "Brightness for dynamic colors in ui")
    @ConfigEditorSlider(minValue = 0, maxValue = 100, minStep = 5)
    public int brightness = 100;
}
