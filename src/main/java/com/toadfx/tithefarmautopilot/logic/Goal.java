package com.toadfx.tithefarmautopilot.logic;

/** What you're saving Tithe points for. Costs from Farmer Gricoller's shop (OSRS Wiki). */
public enum Goal
{
	REWARDS_PLANNER("Rewards planner (next item)", 0),
	GRICOLLERS_CAN("Gricoller's can", 200),
	FARMERS_OUTFIT("Farmer's outfit", 400),
	SEED_BOX("Seed box", 250),
	HERB_SACK("Herb sack", 250),
	CAN_AND_OUTFIT("Can + outfit", 600),
	ALL_UNLOCKS("Every unlock", 1150),
	NONE("No goal (XP)", 0);

	private final String name;
	private final int points;

	Goal(String name, int points)
	{
		this.name = name;
		this.points = points;
	}

	public int points()
	{
		return points;
	}

	@Override
	public String toString()
	{
		return name + (points > 0 ? " (" + points + ")" : "");
	}

	public String displayName()
	{
		return name;
	}
}
