package com.toadfx.tithefarmautopilot.coach;

/**
 * Grades a lap S to F on two things: plants lost and lap time against a target.
 *
 * <p>Target = growth time (3 stages) + about 3 seconds per plant to plant, water and harvest,
 * + 15 seconds to deposit and refill. 20 plants unfertilised: 180 + 60 + 15 = 255 s.
 */
public final class Grader
{
	private Grader()
	{
	}

	public static int targetSeconds(int plants, boolean fertiliser)
	{
		int growth = fertiliser ? 90 : 180;
		return growth + 3 * plants + 15;
	}

	public static String grade(int plants, int harvested, int deaths, int seconds, boolean fertiliser)
	{
		if (plants <= 0)
		{
			return "-";
		}
		if (deaths * 4 >= plants || harvested == 0)
		{
			return "F";
		}
		double pace = targetSeconds(plants, fertiliser) / (double) Math.max(1, seconds);
		String g;
		if (pace >= 1.0)
		{
			g = "S";
		}
		else if (pace >= 0.9)
		{
			g = "A";
		}
		else if (pace >= 0.8)
		{
			g = "B";
		}
		else if (pace >= 0.65)
		{
			g = "C";
		}
		else
		{
			g = "D";
		}
		// Each dead plant drops a grade.
		String order = "SABCDF";
		int idx = Math.min(order.length() - 1, order.indexOf(g) + deaths);
		return String.valueOf(order.charAt(idx));
	}

	public static String tip(int plants, int harvested, int deaths, int seconds, boolean fertiliser, int maxPlants)
	{
		if (deaths > 0)
		{
			return deaths == 1 ? "1 plant died. Water as soon as a patch turns dry; the step box goes red with 12s left."
				: deaths + " plants died. Try fewer plants until the route feels easy.";
		}
		int target = targetSeconds(plants, fertiliser);
		if (seconds > target * 1.25)
		{
			return "Slow lap. Deposit and refill during the last wait (grown plants can't die).";
		}
		if (seconds > target)
		{
			return "Water right after planting to skip the dibber animation, and cut corners diagonally.";
		}
		if (plants < maxPlants)
		{
			return "Clean lap! Ready for more plants: try the next style up.";
		}
		return "Clean lap. Keep it up.";
	}
}
