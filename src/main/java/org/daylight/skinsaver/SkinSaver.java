package org.daylight.skinsaver;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkinSaver implements ModInitializer {
	public static final String MOD_ID = "skinsaver";
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static final Logger log = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {}
}