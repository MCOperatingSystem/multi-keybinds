package io.github.prospector.modmenu.api;

import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;

/** Compile-time copy of Mod Menu 1.x (Minecraft 1.14-1.16) API (not packaged; the real one comes with Mod Menu). */
public interface ModMenuApi {
	String getModId();

	default Function<Screen, ? extends Screen> getConfigScreenFactory() {
		return parent -> null;
	}

	default ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> null;
	}
}
