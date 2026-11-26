package com.toadfx.tithefarmautopilot.logic;

/**
 * Farmer Gricoller's permanent rewards (OSRS Wiki). Together they cost 1,150 points.
 * Compost, seed packs, herb boxes and other consumables aren't part of the plan.
 */
public enum Reward
{
	GRICOLLERS_CAN("Gricoller's can", 200, 0, "Holds 1,000 doses (about 333 plants): fewer cans, fewer refills"),
	FARMERS_HAT("Farmer's strawhat", 75, 0, "Farmer's outfit: more Farming XP (all 4 pieces add a set bonus)"),
	FARMERS_JACKET("Farmer's jacket", 150, 0, "Farmer's outfit: more Farming XP"),
	FARMERS_TROUSERS("Farmer's boro trousers", 125, 0, "Farmer's outfit: more Farming XP"),
	FARMERS_BOOTS("Farmer's boots", 50, 0, "Farmer's outfit: more Farming XP"),
	SEED_BOX("Seed box", 250, 0, "Stores seeds, great for farm runs"),
	HERB_SACK("Herb sack", 250, 58, "Holds grimy herbs, needs 58 Herblore"),
	AUTO_WEED("Auto-weed", 50, 0, "Unlock: your farming patches stop growing weeds");

	private final String displayName;
	private final int cost;
	private final int herbloreNeeded;
	private final String note;

	Reward(String displayName, int cost, int herbloreNeeded, String note)
	{
		this.displayName = displayName;
		this.cost = cost;
		this.herbloreNeeded = herbloreNeeded;
		this.note = note;
	}

	public String displayName()
	{
		return displayName;
	}

	public int cost()
	{
		return cost;
	}

	public int herbloreNeeded()
	{
		return herbloreNeeded;
	}

	public String note()
	{
		return note;
	}

	public static int total()
	{
		int t = 0;
		for (Reward r : values())
		{
			t += r.cost;
		}
		return t;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
