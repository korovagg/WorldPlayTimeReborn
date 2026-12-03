package win.korowin.worldplaytimereborn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.korowin.worldplaytimereborn.client.util.PlayTimeRenderer;
import win.korowin.worldplaytimereborn.config.ServerPlayTimeManager;
import win.korowin.worldplaytimereborn.config.WptConfig;
import win.korowin.worldplaytimereborn.util.ServerEntryRenderPos;

@Mixin(value = ServerSelectionList.OnlineServerEntry.class, priority = 2000)
public class OnlineServerEntryMixin {
	@Shadow
	@Final
	private ServerData serverData;

	@Shadow
	@Final
	private Minecraft minecraft;

	/**
	 * Renders playtime indicator in the multiplayer server list entry.
	 * The entry render signature in 1.21.1 is (gui, index, y, x, width, height, mouseX, mouseY, hovered, partialTick).
	 */
	@Inject(at = @At("TAIL"), method = "render")
	public void onRender(GuiGraphics guiGraphics, int entryIndex, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta, CallbackInfo ci) {
		if (!WptConfig.showServerPlayTime.get()) {
			return;
		}

		int playTime = ServerPlayTimeManager.getPlayTime(serverData.ip);
		int playTimeWidth = PlayTimeRenderer.getWholeWidth(playTime);

		if (playTimeWidth <= 0) {
			return;
		}

		int renderX;
		int renderY;
		ServerEntryRenderPos renderPos = WptConfig.serverPlayTimePosition.get();

		switch (renderPos) {
			case AFTER_NAME -> {
				int serverNameWidth = this.minecraft.font.width(serverData.name);
				renderX = x + 32 + 3 + 3 + serverNameWidth;
				renderY = y + 1;
			}
			case BEHIND_COUNT -> {
				int statusWidth = this.minecraft.font.width(serverData.status);
				renderX = x + entryWidth - 24 - statusWidth - playTimeWidth;
				renderY = y;
			}
			case LEFT -> {
				renderX = x - playTimeWidth - 5;
				renderY = y + 10;
			}
			case RIGHT -> {
				renderX = x + entryWidth + 6;
				renderY = y + 10;
			}
			default -> {
				return;
			}
		}

		PlayTimeRenderer.render(guiGraphics, renderX, renderY, playTime, WptConfig.serverPlayTimeColor.get());
	}
}
