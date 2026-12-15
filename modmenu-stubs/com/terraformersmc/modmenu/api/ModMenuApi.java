package com.terraformersmc.modmenu.api;

/** Compile-time copy of Mod Menu 2+ (Minecraft 1.17+) API (not packaged; the real one comes with Mod Menu). */
public interface ModMenuApi {
	default ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> null;
	}
}
