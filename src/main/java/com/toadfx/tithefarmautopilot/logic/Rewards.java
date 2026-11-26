package com.toadfx.tithefarmautopilot.logic;

/**
 * Points, XP and shop maths from the OSRS Wiki.
 *
 * <p>1 point per 3 fruit deposited, plus 2 bonus points per 100 (35 for a full 100). Points cap at
 * 16,000. Harvest XP per fruit is 6 / 14 / 23 (Golovanova / Bologano / Logavano). Depositing gives
 * ten times that per fruit, doubled for fruit 75-100 of a run, and the 75th fruit adds a bonus of
 * 250x the harvest rate. A full 100 is 9,660 / 22,540 / 37,030 XP.
 */
public final class Rewards
{
	public static final int POINT_CAP = 16000;
	public static final String[] SEED_NAMES = {"Golovanova", "Bologano", "Logavano"};
	public static final int[] SEED_LEVELS = {34, 54, 74};
	public static final double[] XP_PER_FRUIT = {6, 14, 23};

	private Rewards()
	{
	}

	/** Points for depositing this many fruit in one session. */
	public static int points(int fruit)
	{
		if (fruit <= 0)
		{
			return 0;
		}
		return fruit / 3 + 2 * (fruit / 100);
	}

	/** Fruit needed to earn this many points (35 per 100). */
	public static int fruitFor(int points)
	{
		if (points <= 0)
		{
			return 0;
		}
		int fruit = (int) Math.ceil(points * 100 / 35.0);
		while (points(fruit) < points)
		{
			fruit++;
		}
		while (fruit > 0 && points(fruit - 1) >= points)
		{
			fruit--;
		}
		return fruit;
	}

	/** Laps of {@code plants} fruit to earn {@code points}. */
	public static int lapsFor(int points, int plants)
	{
		if (points <= 0 || plants <= 0)
		{
			return 0;
		}
		return (int) Math.ceil(fruitFor(points) / (double) plants);
	}

	/** Best seed for a Farming level: 0, 1, 2, or -1 below 34. */
	public static int bestSeed(int farmingLevel)
	{
		for (int i = SEED_LEVELS.length - 1; i >= 0; i--)
		{
			if (farmingLevel >= SEED_LEVELS[i])
			{
				return i;
			}
		}
		return -1;
	}

	/** Harvest + deposit XP for a 100-fruit run (no outfit), e.g. 37,030 for Logavano. */
	public static double fullSackXp(int seed)
	{
		double per = XP_PER_FRUIT[seed];
		return 100 * per + 74 * per * 10 + 26 * per * 20 + 250 * per;
	}

	/** Fruit left until the 75th-fruit bonus, or 0 once it's passed this run. */
	public static int toBonus(int depositedThisRun)
	{
		int inRun = depositedThisRun % 100;
		return inRun < 75 ? 75 - inRun : 0;
	}
}
