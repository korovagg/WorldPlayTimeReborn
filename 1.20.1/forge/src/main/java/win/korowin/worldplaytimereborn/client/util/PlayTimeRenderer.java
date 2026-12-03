package win.korowin.worldplaytimereborn.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import win.korowin.worldplaytimereborn.WorldPlayTimeReborn;
import win.korowin.worldplaytimereborn.util.Color;

import java.util.Locale;

public class PlayTimeRenderer {
	private static final ResourceLocation TIME_ICON = WorldPlayTimeReborn.id("textures/gui/time_icon.png");

	/**
	 * Builds a localized component representing playtime in hours.
	 */
	public static @Nullable Component getPlayTimeComponent(int ticks) {
		if (ticks <= 0) {
			return null;
		}

		double hours = (ticks / 20.0) / 3600.0;

		return Component.translatable(
				"worldplaytimereborn.format",
				Component.literal(hours >= 100.0 ? String.valueOf((int) hours) : String.format(Locale.US, "%.1f", hours))
		);
	}

	/**
	 * Returns total pixel width of the rendered indicator (icon + text).
	 */
	public static int getWholeWidth(int ticks) {
		Component component = getPlayTimeComponent(ticks);

		if (component == null) {
			return 0;
		}

		Minecraft minecraft = Minecraft.getInstance();

		return minecraft.font.width(component) + 11;
	}

	/**
	 * Builds a component representing a byte size with binary units.
	 */
	public static @Nullable Component getWorldSizeComponent(long bytes) {
		if (bytes < 0) {
			return null;
		}

		String[] units = {"B", "KB", "MB", "GB", "TB"};
		double size = bytes;
		int unit = 0;

		while (size >= 1024.0 && unit < units.length - 1) {
			size /= 1024.0;
			unit++;
		}

		return Component.literal(unit == 0 ? bytes + " B" : String.format(Locale.US, "%.1f %s", size, units[unit]));
	}

	/**
	 * Returns the rendered width of the world size text.
	 */
	public static int getWorldSizeWidth(long bytes) {
		Component component = getWorldSizeComponent(bytes);
		return component == null ? 0 : Minecraft.getInstance().font.width(component);
	}


	/**
	 * Renders the indicator with icon and formatted time.
	 * In 1.21.1 the icon is tinted through the shader color, since blit has no color parameter.
	 */
	public static void render(GuiGraphics guiGraphics, int x, int y, int playTimeTicks, Color color) {
		Minecraft minecraft = Minecraft.getInstance();
		Component component = getPlayTimeComponent(playTimeTicks);

		if (component == null) {
			return;
		}

		guiGraphics.setColor(color.r / 255.0f, color.g / 255.0f, color.b / 255.0f, color.a / 255.0f);
		guiGraphics.blit(TIME_ICON, x, y, 0.0f, 0.0f, 9, 9, 9, 9);
		guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
		guiGraphics.drawString(minecraft.font, component, x + 11, y + 1, color.toARGB(), false);
	}

	/**
	 * Renders the world size text.
	 */
	public static void renderWorldSize(GuiGraphics guiGraphics, int x, int y, long bytes, Color color) {
		Component component = getWorldSizeComponent(bytes);
		if (component != null) {
			guiGraphics.drawString(Minecraft.getInstance().font, component, x, y + 1, color.toARGB(), false);
		}
	}
}
