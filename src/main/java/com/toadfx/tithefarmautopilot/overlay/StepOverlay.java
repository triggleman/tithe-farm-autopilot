package com.toadfx.tithefarmautopilot.overlay;

import com.toadfx.tithefarmautopilot.TitheFarmAutopilotConfig;
import com.toadfx.tithefarmautopilot.TitheFarmAutopilotPlugin;
import com.toadfx.tithefarmautopilot.logic.Farm;
import com.toadfx.tithefarmautopilot.logic.Instruction;
import com.toadfx.tithefarmautopilot.logic.Planner;
import com.toadfx.tithefarmautopilot.logic.Urgency;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** The next-step box. */
public class StepOverlay extends OverlayPanel
{
	private static final Color MUTED = new Color(200, 200, 200);

	private final Client client;
	private final TitheFarmAutopilotPlugin plugin;
	private final TitheFarmAutopilotConfig config;

	@Inject
	public StepOverlay(Client client, TitheFarmAutopilotPlugin plugin, TitheFarmAutopilotConfig config)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Instruction step = plugin.getInstruction();
		if (!config.showStep() || !plugin.isNearFarm() || step.isEmpty())
		{
			return null;
		}
		Farm farm = plugin.getFarm();
		panelComponent.setPreferredSize(new Dimension(250, 0));
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("TITHE · " + config.playStyle().shortName().toUpperCase() + " " + farm.size())
			.color(config.targetColor())
			.build());
		Color color = step.getUrgency() == Urgency.NOW ? config.dangerColor()
			: step.getUrgency() == Urgency.SOON ? config.waterColor() : Color.WHITE;
		panelComponent.getChildren().add(TitleComponent.builder().text(step.getTitle()).color(color).build());
		if (!step.getDetail().isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder().left(step.getDetail()).leftColor(MUTED).build());
		}
		if (farm.isLapRunning())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Lap " + (plugin.getSession().getLaps() + 1) + " · " + Planner.secs(farm.lapTicks(client.getTickCount())))
				.right("Water " + plugin.getWater())
				.leftColor(MUTED)
				.rightColor(MUTED)
				.build());
		}
		return super.render(g);
	}
}
