package win.korowin.worldplaytimereborn.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.korowin.worldplaytimereborn.client.util.PlayTimeRenderer;
import win.korowin.worldplaytimereborn.config.WptConfig;
import win.korowin.worldplaytimereborn.util.IWithPlayTime;

@Mixin(WorldSelectionList.WorldListEntry.class)
public class WorldListEntryMixin {
	@Shadow
	@Final
	private LevelSummary summary;

	/**
	 * Renders playtime indicator inside the world selection list.
	 * The entry render signature in 1.21.1 is (gui, index, y, x, width, height, mouseX, mouseY, hovered, partialTick).
	 */
	@Inject(at = @At("TAIL"), method = "render")
	public void render(GuiGraphics guiGraphics, int entryIndex, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta, CallbackInfo ci) {
		if (!WptConfig.showWorldPlayTime.get() && !WptConfig.showWorldSize.get()) {
			return;
		}

		if (this.summary instanceof IWithPlayTime withPlayTime) {
			int ticks = WptConfig.showWorldPlayTime.get() ? withPlayTime.getPlayTimeTicks() : -1;
			long bytes = WptConfig.showWorldSize.get() ? withPlayTime.getWorldSizeBytes() : -1;
			int playTimeWidth = PlayTimeRenderer.getWholeWidth(ticks);
			int worldSizeWidth = PlayTimeRenderer.getWorldSizeWidth(bytes);
			int indicatorWidth = Math.max(playTimeWidth, worldSizeWidth);

			if (indicatorWidth != 0) {
				int renderX;
				int renderY;

				switch (WptConfig.worldPlayTimePosition.get()) {
					case TOP_RIGHT -> {
						renderX = x + entryWidth - indicatorWidth - 4;
						renderY = y;
					}
					case LEFT -> {
						renderX = x - indicatorWidth - 5;
						renderY = y + 10;
					}
					case RIGHT -> {
						renderX = x + entryWidth + 14;
						renderY = y + 10;
					}
					default -> {
						return;
					}
				}

				if (playTimeWidth != 0) {
					PlayTimeRenderer.render(guiGraphics, renderX + indicatorWidth - playTimeWidth, renderY, ticks, WptConfig.worldPlayTimeColor.get());
				}
				if (worldSizeWidth != 0) {
					PlayTimeRenderer.renderWorldSize(guiGraphics, renderX + indicatorWidth - worldSizeWidth, renderY + (playTimeWidth == 0 ? 0 : 10), bytes, WptConfig.worldPlayTimeColor.get());
				}
			}
		}
	}
}
