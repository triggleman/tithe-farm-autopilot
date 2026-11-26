package com.toadfx.tithefarmautopilot.ui;

import com.toadfx.tithefarmautopilot.TitheFarmAutopilotConfig;
import com.toadfx.tithefarmautopilot.TitheFarmAutopilotPlugin;
import com.toadfx.tithefarmautopilot.coach.LapRecord;
import com.toadfx.tithefarmautopilot.coach.Session;
import com.toadfx.tithefarmautopilot.logic.Goal;
import com.toadfx.tithefarmautopilot.logic.Instruction;
import com.toadfx.tithefarmautopilot.logic.PlayStyle;
import com.toadfx.tithefarmautopilot.logic.Rewards;
import com.toadfx.tithefarmautopilot.logic.Urgency;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.QuantityFormatter;

/** Side panel: style and goal, next step, session, last lap, recent laps. */
public class TitheFarmAutopilotPanel extends PluginPanel
{
	private static final Color MAGENTA = new Color(0xFF, 0x00, 0xF1);
	private static final Color GOLD = new Color(0xFF, 0xEB, 0x00);
	private static final Color NOW = new Color(0xFF, 0x1E, 0x1E);
	private static final Color GOOD = new Color(0x00, 0xE6, 0x76);
	private static final Color BLUE = new Color(0x3F, 0xA9, 0xF5);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR;
	private static final int HISTORY_ROWS = 8;

	private final TitheFarmAutopilotPlugin plugin;
	private final TitheFarmAutopilotConfig config;
	private final ConfigManager configManager;

	private final JComboBox<PlayStyle> styleBox = new JComboBox<>(PlayStyle.values());
	private final JComboBox<Goal> goalBox = new JComboBox<>(Goal.values());
	private final JLabel styleNote = new JLabel();
	private final JLabel stepTitle = new JLabel();
	private final JLabel stepDetail = new JLabel();
	private final JPanel goalRows = new JPanel();
	private final JPanel sessionRows = new JPanel();
	private final JPanel lastRows = new JPanel();
	private final JPanel historyRows = new JPanel();
	private boolean syncing;

	public TitheFarmAutopilotPanel(TitheFarmAutopilotPlugin plugin, TitheFarmAutopilotConfig config, ConfigManager configManager, BufferedImage logo)
	{
		super(true);
		this.plugin = plugin;
		this.config = config;
		this.configManager = configManager;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(content, BorderLayout.NORTH);

		if (logo != null)
		{
			JLabel logoLabel = new JLabel(new ImageIcon(logo));
			logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
			JPanel logoRow = new JPanel(new BorderLayout());
			logoRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
			logoRow.add(logoLabel, BorderLayout.CENTER);
			logoRow.setBorder(new EmptyBorder(0, 0, 8, 0));
			content.add(logoRow);
		}

		content.add(section("Play style", settingsCard()));

		JPanel stepCard = card();
		stepTitle.setFont(FontManager.getRunescapeBoldFont());
		stepTitle.setForeground(MAGENTA);
		stepDetail.setFont(FontManager.getRunescapeSmallFont());
		stepDetail.setForeground(Color.WHITE);
		stepCard.add(stepTitle);
		stepCard.add(Box.createVerticalStrut(2));
		stepCard.add(stepDetail);
		content.add(section("Next step", stepCard));

		content.add(section("Points goal", rows(goalRows)));
		content.add(section("Session", rows(sessionRows)));
		content.add(section("Last lap", rows(lastRows)));
		content.add(section("Recent laps", rows(historyRows)));

		JButton reset = new JButton("Reset session");
		reset.setFocusPainted(false);
		reset.addActionListener(e -> plugin.resetSession());
		JPanel buttons = new JPanel(new GridLayout(1, 1));
		buttons.setBackground(ColorScheme.DARK_GRAY_COLOR);
		buttons.add(reset);
		buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
		content.add(buttons);

		JLabel credit = new JLabel("Made by ToadFx");
		credit.setFont(FontManager.getRunescapeSmallFont());
		credit.setForeground(new Color(140, 140, 140));
		credit.setBorder(new EmptyBorder(8, 2, 0, 0));
		content.add(credit);
		if (config.showSocials())
		{
			JPanel socials = SocialLinks.row();
			socials.setBorder(new EmptyBorder(4, 0, 0, 0));
			content.add(socials);
		}

		refresh();
	}

	private JPanel settingsCard()
	{
		JPanel p = card();
		styleBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		goalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		styleBox.addActionListener(e ->
		{
			if (!syncing && styleBox.getSelectedItem() != null)
			{
				configManager.setConfiguration(TitheFarmAutopilotConfig.GROUP, "playStyle", styleBox.getSelectedItem());
			}
		});
		goalBox.addActionListener(e ->
		{
			if (!syncing && goalBox.getSelectedItem() != null)
			{
				configManager.setConfiguration(TitheFarmAutopilotConfig.GROUP, "goal", goalBox.getSelectedItem());
			}
		});
		styleNote.setFont(FontManager.getRunescapeSmallFont());
		styleNote.setForeground(MUTED);
		styleNote.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.add(small("Style"));
		p.add(styleBox);
		p.add(Box.createVerticalStrut(4));
		p.add(styleNote);
		p.add(Box.createVerticalStrut(6));
		p.add(small("Saving for"));
		p.add(goalBox);
		return p;
	}

	/** Called on the Swing thread. */
	public void refresh()
	{
		syncing = true;
		styleBox.setSelectedItem(config.playStyle());
		goalBox.setSelectedItem(config.goal());
		syncing = false;
		int plants = plugin.getFarm().size();
		styleNote.setText(html(config.playStyle().description() + ". " + plants + " plants a lap."));

		Instruction step = plugin.getInstruction();
		stepTitle.setText(html(step.isEmpty() ? "Head to the Tithe Farm (Hosidius)" : step.getTitle()));
		stepTitle.setForeground(step.getUrgency() == Urgency.NOW ? NOW : step.getUrgency() == Urgency.SOON ? GOLD : MAGENTA);
		stepDetail.setText(html(step.getDetail()));

		long now = System.currentTimeMillis();
		goalRows.removeAll();
		int points = plugin.getPoints();
		Goal goal = config.goal();
		if (points < 0)
		{
			addRow(goalRows, "Points show once you're at the farm", "", MUTED);
		}
		else
		{
			addRow(goalRows, "Points", QuantityFormatter.formatNumber(points), Color.WHITE);
			if (goal.points() > 0)
			{
				int left = goal.points() - points;
				if (left <= 0)
				{
					addRow(goalRows, goal.toString(), "ready!", GOOD);
				}
				else
				{
					addRow(goalRows, "Points left", String.valueOf(left), Color.WHITE);
					addRow(goalRows, "Fruit left", String.valueOf(Rewards.fruitFor(left)), MUTED);
					addRow(goalRows, "Laps left (" + plants + " plants)", String.valueOf(Rewards.lapsFor(left, plants)), MUTED);
				}
			}
		}

		sessionRows.removeAll();
		Session s = plugin.getSession();
		if (!s.isStarted())
		{
			addRow(sessionRows, "Starts when you plant", "", MUTED);
		}
		else
		{
			addRow(sessionRows, "Laps", String.valueOf(s.getLaps()), Color.WHITE);
			addRow(sessionRows, "Fruit harvested", String.valueOf(s.getHarvested()), Color.WHITE);
			addRow(sessionRows, "Plants lost", String.valueOf(s.getDeaths()), s.getDeaths() > 0 ? NOW : Color.WHITE);
			addRow(sessionRows, "Farming XP", QuantityFormatter.quantityToStackSize(s.getXp()), Color.WHITE);
			addRow(sessionRows, "XP/hr", QuantityFormatter.quantityToStackSize(s.perHour(s.getXp(), now)), GOOD);
			addRow(sessionRows, "Points gained", String.valueOf(s.getPoints()), Color.WHITE);
			addRow(sessionRows, "Points/hr", String.valueOf(s.perHour(s.getPoints(), now)), GOOD);
			if (s.getBestLapSeconds() > 0)
			{
				addRow(sessionRows, "Best clean lap", clock(s.getBestLapSeconds()), MAGENTA);
			}
		}

		lastRows.removeAll();
		LapRecord last = plugin.getLastLap();
		if (last == null)
		{
			addRow(lastRows, "No lap yet", "", MUTED);
		}
		else
		{
			addRow(lastRows, "Grade", last.grade, gradeColor(last.grade));
			addRow(lastRows, "Time", last.time(), Color.WHITE);
			addRow(lastRows, "Harvested", last.harvested + "/" + last.plants, Color.WHITE);
			if (last.deaths > 0)
			{
				addRow(lastRows, "Died", String.valueOf(last.deaths), NOW);
			}
			JLabel tip = small(html(last.tip));
			lastRows.add(tip);
		}

		historyRows.removeAll();
		List<LapRecord> history = plugin.getHistory();
		if (history.isEmpty())
		{
			addRow(historyRows, "None yet", "", MUTED);
		}
		else
		{
			for (int i = history.size() - 1, shown = 0; i >= 0 && shown < HISTORY_ROWS; i--, shown++)
			{
				LapRecord r = history.get(i);
				addRow(historyRows, r.grade + "  " + r.style + " " + r.plants, r.time() + (r.deaths > 0 ? "  -" + r.deaths : ""), gradeColor(r.grade));
			}
		}

		revalidate();
		repaint();
	}

	private static String clock(int seconds)
	{
		return seconds / 60 + ":" + String.format("%02d", seconds % 60);
	}

	private static Color gradeColor(String grade)
	{
		switch (grade)
		{
			case "S":
				return MAGENTA;
			case "A":
				return GOOD;
			case "B":
				return BLUE;
			case "C":
				return GOLD;
			case "D":
				return new Color(255, 140, 60);
			default:
				return NOW;
		}
	}

	private static String html(String s)
	{
		return "<html><body style='width:150px'>" + s.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>";
	}

	private static JLabel small(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setForeground(MUTED);
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private static JPanel card()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		p.setBorder(new EmptyBorder(6, 8, 6, 8));
		return p;
	}

	private static JPanel rows(JPanel inner)
	{
		inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
		inner.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		inner.setBorder(new EmptyBorder(6, 8, 6, 8));
		return inner;
	}

	private static JPanel section(String title, JPanel body)
	{
		JPanel wrap = new JPanel(new BorderLayout());
		wrap.setBackground(ColorScheme.DARK_GRAY_COLOR);
		wrap.setBorder(new EmptyBorder(0, 0, 8, 0));
		JLabel label = new JLabel(title);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(Color.WHITE);
		label.setBorder(new EmptyBorder(0, 2, 3, 0));
		wrap.add(label, BorderLayout.NORTH);
		wrap.add(body, BorderLayout.CENTER);
		return wrap;
	}

	private static void addRow(JPanel panel, String left, String right, Color rightColor)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel l = new JLabel(left);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setForeground(right.isEmpty() ? rightColor : MUTED);
		JLabel r = new JLabel(right);
		r.setFont(FontManager.getRunescapeSmallFont());
		r.setForeground(rightColor);
		row.add(l, BorderLayout.WEST);
		row.add(r, BorderLayout.EAST);
		panel.add(row);
	}
}
