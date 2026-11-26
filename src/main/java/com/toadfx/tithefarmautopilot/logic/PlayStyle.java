package com.toadfx.tithefarmautopilot.logic;

/** How hard you want to work. All three use the wiki's basic route, just with fewer plants. */
public enum PlayStyle
{
	CHILL("Chill", "Low effort: 8-12 plants with plenty of slack between waterings", 10, false),
	STEADY("Steady", "Moderate: the wiki's basic 20 (or 16) plants, plant + water, water, water, harvest", 20, false),
	FERTILISER("Fertiliser", "10 plants with Gricoller's fertiliser: growth twice as fast, under 2 minutes a lap", 10, true);

	private final String shortName;
	private final String description;
	private final int defaultPlants;
	private final boolean fertiliser;

	PlayStyle(String shortName, String description, int defaultPlants, boolean fertiliser)
	{
		this.shortName = shortName;
		this.description = description;
		this.defaultPlants = defaultPlants;
		this.fertiliser = fertiliser;
	}

	public String shortName()
	{
		return shortName;
	}

	public String description()
	{
		return description;
	}

	public int defaultPlants()
	{
		return defaultPlants;
	}

	public boolean usesFertiliser()
	{
		return fertiliser;
	}

	public int stageTicks()
	{
		return fertiliser ? Plot.FAST_STAGE_TICKS : Plot.NORMAL_STAGE_TICKS;
	}

	/** Plants per lap for this style given the player's settings. */
	public int plants(int chillPlants, boolean steadyCutoff16)
	{
		switch (this)
		{
			case CHILL:
				return Math.max(8, Math.min(12, chillPlants));
			case STEADY:
				return steadyCutoff16 ? 16 : 20;
			default:
				return 10;
		}
	}

	@Override
	public String toString()
	{
		return shortName;
	}
}
