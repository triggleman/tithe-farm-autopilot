package com.toadfx.tithefarmautopilot.coach;

/** Totals since you entered the farm (or pressed reset). */
public final class Session
{
	private long startedAt;
	private int laps;
	private int harvested;
	private int deaths;
	private int xp;
	private int pointsAtStart = -1;
	private int points;
	private int bestLapSeconds;

	public void reset(long now)
	{
		startedAt = now;
		laps = 0;
		harvested = 0;
		deaths = 0;
		xp = 0;
		pointsAtStart = -1;
		points = 0;
		bestLapSeconds = 0;
	}

	public boolean isStarted()
	{
		return startedAt > 0;
	}

	public void start(long now)
	{
		if (startedAt == 0)
		{
			startedAt = now;
		}
	}

	public void addLap(LapRecord lap)
	{
		laps++;
		if (lap.deaths == 0 && (bestLapSeconds == 0 || lap.seconds < bestLapSeconds))
		{
			bestLapSeconds = lap.seconds;
		}
	}

	public void addHarvest(int n)
	{
		harvested += n;
	}

	public void addDeath()
	{
		deaths++;
	}

	public void addXp(int gained)
	{
		if (gained > 0 && gained < 100_000)
		{
			xp += gained;
		}
	}

	public void setPoints(int current)
	{
		if (current < 0)
		{
			return;
		}
		if (pointsAtStart < 0)
		{
			pointsAtStart = current;
		}
		points = Math.max(0, current - pointsAtStart);
	}

	public double hours(long now)
	{
		return startedAt == 0 ? 0 : Math.max(1, now - startedAt) / 3_600_000.0;
	}

	public int perHour(int value, long now)
	{
		double h = hours(now);
		// Wait a minute before showing rates, they jump around at first.
		return h < 1 / 60.0 ? 0 : (int) Math.round(value / h);
	}

	public int getLaps()
	{
		return laps;
	}

	public int getHarvested()
	{
		return harvested;
	}

	public int getDeaths()
	{
		return deaths;
	}

	public int getXp()
	{
		return xp;
	}

	public int getPoints()
	{
		return points;
	}

	public int getBestLapSeconds()
	{
		return bestLapSeconds;
	}

	public long getStartedAt()
	{
		return startedAt;
	}
}
