package org.daylight.skinsaver.client.config;

import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.Config;
import io.github.notenoughupdates.moulconfig.annotations.Category;
import io.github.notenoughupdates.moulconfig.common.text.StructuredText;
import org.daylight.skinsaver.client.config.category.CosmeticCategory;
import org.daylight.skinsaver.client.config.category.MiningCategory;
import org.daylight.skinsaver.client.config.category.UiCategory;

public class SkinSaverConfig extends Config {
    @Override
    public StructuredText getTitle() {
        return StructuredText.of("Skin Saver");
    }

    @Override
    public boolean isValidRunnable(int runnableId) {
        return true;
    }

    @Expose
    @Category(name = "UI Settings", desc = "UI related settings")
    public UiCategory uiCategory = new UiCategory();

    @Expose
    @Category(name = "Cosmetic", desc = "Cosmetic settings")
    public CosmeticCategory cosmeticCategory = new CosmeticCategory();

    @Expose
    @Category(name = "Mining", desc = "Mining settings")
    public MiningCategory miningCategory = new MiningCategory();
}

