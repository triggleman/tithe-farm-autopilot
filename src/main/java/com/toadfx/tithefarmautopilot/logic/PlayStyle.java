package com.toadfx.tithefarmautopilot.logic;

/**
 * Every method: which patches, in what order, and how the lap works. Routes and rates are from the
 * OSRS Wiki's Tithe Farm strategies page.
 */
public enum PlayStyle
{
	CHILL("Chill", "Low effort: 8-12 plants on the basic route with plenty of slack", Route.BASIC_20, Mode.LAPS, false, 4),
	STEADY("Steady", "Moderate: the wiki's basic 20 (or 16). Plant + water, water, water, harvest", Route.BASIC_20, Mode.LAPS, false, 8),
	FERTILISER("Fertiliser", "10 plants: water each one, then use Gricoller's fertiliser on it. Laps take under 2 minutes", Route.BASIC_20, Mode.LAPS, true, 4),
	COMBO_20("Combo 20", "Harvest, replant and water each patch in one visit, round and round. ~107 points/hr, ~108k XP/hr (Logavano)", Route.COMBO_20, Mode.COMBO, false, 8),
	SIMPLE_23("23x", "23 plants, no tick tricks or precise clicking. Bring 9 cans", Route.SIMPLE_23, Mode.LAPS, false, 9),
	R24X("24x", "The 25x4 route without the lone patch: practice for 25x4. Bring 10 cans", Route.R24X, Mode.LAPS, false, 10),
	R25_EASY("25x easy", "25 plants, no manual watering or tile markers. Plants 18, 19, 22 and 23 from the side. Bring 10+ cans", Route.R25_EASY, Mode.LAPS, false, 10),
	R25X4("25x4", "Max XP / points: four rounds of 25. ~115k XP/hr and ~110 points/hr with Logavano. Bring 10 cans", Route.R25X4, Mode.LAPS, false, 10),
	R25_RECURSIVE("25x recursive", "25 plants in an order that repeats every lap with no correction clicks. Bring 10 cans", Route.R25_RECURSIVE, Mode.LAPS, false, 10),
	R24_COMBO("24x combo", "Combo on the centre three columns: harvest, replant and water in one visit. Needs near-perfect play", Route.R24_COMBO, Mode.COMBO, false, 10),
	STAGGERED("Staggered", "Experimental: 24 patches in 6 groups of 4, each group a stage apart. Steady and continuous, but no breaks", Route.R24X, Mode.STAGGERED, false, 10);

	/** How a lap works. */
	public enum Mode
	{
		/** Plant everything, water it twice more, harvest everything, deposit and refill. */
		LAPS,
		/** One visit per patch: harvest, replant and water, then on to the next. Never-ending. */
		COMBO,
		/** Like combo, but groups of 4 are planted a stage apart so there's always something to do. */
		STAGGERED
	}

	public static final int GROUP = 4;

	private final String shortName;
	private final String description;
	private final int[] route;
	private final Mode mode;
	private final boolean fertiliser;
	private final int cans;

	PlayStyle(String shortName, String description, int[] route, Mode mode, boolean fertiliser, int cans)
	{
		this.shortName = shortName;
		this.description = description;
		this.route = route;
		this.mode = mode;
		this.fertiliser = fertiliser;
		this.cans = cans;
	}

	public String shortName()
	{
		return shortName;
	}

	public String description()
	{
		return description;
	}

	public int[] route()
	{
		return route;
	}

	public Mode mode()
	{
		return mode;
	}

	public boolean isContinuous()
	{
		return mode != Mode.LAPS;
	}

	public boolean usesFertiliser()
	{
		return fertiliser;
	}

	/** Watering cans to bring (or a Gricoller's can). */
	public int cans()
	{
		return cans;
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
			case FERTILISER:
				return 10;
			default:
				return route.length / 2;
		}
	}

	@Override
	public String toString()
	{
		return shortName;
	}
}
