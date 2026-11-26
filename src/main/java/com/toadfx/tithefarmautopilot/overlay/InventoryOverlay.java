package com.toadfx.tithefarmautopilot.overlay;

import com.toadfx.tithefarmautopilot.TitheFarmAutopilotConfig;
import com.toadfx.tithefarmautopilot.TitheFarmAutopilotPlugin;
import com.toadfx.tithefarmautopilot.logic.Action;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Outlines the item the step needs: fertiliser, seeds or a watering can. */
public class InventoryOverlay extends WidgetItemOverlay
{
	private final TitheFarmAutopilotPlugin plugin;
	private final TitheFarmAutopilotConfig config;
	private final ItemManager itemManager;

	@Inject
	public InventoryOverlay(TitheFarmAutopilotPlugin plugin, TitheFarmAutopilotConfig config, ItemManager itemManager)
	{
		this.plugin = plugin;
		this.config = config;
		this.itemManager = itemManager;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D g, int itemId, WidgetItem item)
	{
		if (!config.highlightItems() || !plugin.isInFarm())
		{
			return;
		}
		Action a = plugin.getInstruction().getAction();
		// Harvesting needs no item: only outline the spade for clearing dead plants.
		if (a == Action.HARVEST)
		{
			return;
		}
		for (int id : plugin.itemsToHighlight())
		{
			if (id == itemId && id > 0)
			{
				Color c = config.targetColor();
				Rectangle r = item.getCanvasBounds();
				BufferedImage outline = itemManager.getItemOutline(itemId, item.getQuantity(), c);
				g.drawImage(outline, (int) r.getX(), (int) r.getY(), null);
				return;
			}
		}
	}
}
