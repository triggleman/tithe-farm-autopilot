package com.toadfx.tithefarmautopilot.logic;

/** One patch on the route, with the tick its current growth stage started. */
public final class Plot
{
	/** Stage length with no fertiliser: one minute. */
	public static final int NORMAL_STAGE_TICKS = 100;
	/** Gricoller's fertiliser doubles growth speed. */
	public static final int FAST_STAGE_TICKS = 50;

	/** Position on the route, from 0. Shown to the player as index + 1. */
	public final int index;
	/** Tile inside map region 7222 (the plot's centre). */
	public final int regionX;
	public final int regionY;

	private PlotKind kind = PlotKind.EMPTY;
	private int stage;
	private int stageStart = -1;
	private int stageTicks = NORMAL_STAGE_TICKS;
	private boolean seen;

	public Plot(int index, int regionX, int regionY)
	{
		this.index = index;
		this.regionX = regionX;
		this.regionY = regionY;
	}

	/**
	 * Records the patch's new look. Returns what changed so the caller can tell who did it
	 * (planting, watering and harvesting are the player; a stage change is the game).
	 */
	public Change update(PlotKind newKind, int newStage, int tick)
	{
		PlotKind oldKind = kind;
		int oldStage = stage;
		boolean wasSeen = seen;
		seen = true;
		kind = newKind;
		stage = newStage;

		if (!wasSeen)
		{
			stageStart = tick;
			return Change.FIRST_SEEN;
		}
		if (oldKind == newKind && oldStage == newStage)
		{
			return Change.NONE;
		}
		if (oldKind == PlotKind.EMPTY && (newKind == PlotKind.DRY || newKind == PlotKind.WET))
		{
			stageStart = tick;
			return Change.PLANTED;
		}
		if (newKind == PlotKind.EMPTY)
		{
			stageStart = -1;
			return oldKind == PlotKind.GROWN ? Change.HARVESTED : Change.CLEARED;
		}
		if (newKind == PlotKind.DEAD)
		{
			stageStart = tick;
			return Change.DIED;
		}
		if (oldStage == newStage && oldKind == PlotKind.DRY && newKind == PlotKind.WET)
		{
			return Change.WATERED;
		}
		// A new stage (or grown). Learn the stage length so fertilised plants time correctly.
		if (newStage == oldStage + 1 && stageStart >= 0)
		{
			int took = tick - stageStart;
			if (took > 20 && took < 140)
			{
				stageTicks = took < 75 ? FAST_STAGE_TICKS : NORMAL_STAGE_TICKS;
			}
		}
		stageStart = tick;
		return newKind == PlotKind.GROWN ? Change.GREW : Change.NEW_STAGE;
	}

	public void forget()
	{
		kind = PlotKind.EMPTY;
		stage = 0;
		stageStart = -1;
		seen = false;
	}

	public PlotKind getKind()
	{
		return kind;
	}

	public int getStage()
	{
		return stage;
	}

	public boolean isSeen()
	{
		return seen;
	}

	public boolean isGrowing()
	{
		return (kind == PlotKind.DRY || kind == PlotKind.WET) && stage >= 1 && stage <= 3;
	}

	public int getStageTicks()
	{
		return stageTicks;
	}

	public void setStageTicks(int ticks)
	{
		stageTicks = ticks;
	}

	/** Ticks until this stage ends (a dry plant dies then), or -1 if not growing. */
	public int ticksLeft(int tick)
	{
		if (!isGrowing() || stageStart < 0)
		{
			return -1;
		}
		return Math.max(0, stageStart + stageTicks - tick);
	}

	/** 0..1 through the current stage, for the timer pie. */
	public double stageProgress(int tick)
	{
		if (!isGrowing() || stageStart < 0)
		{
			return 0;
		}
		return Math.min(1.0, Math.max(0, (tick - stageStart) / (double) stageTicks));
	}

	/** Waterings this plant still needs before it's grown. */
	public int wateringsLeft()
	{
		if (kind == PlotKind.DRY)
		{
			return 4 - stage;
		}
		if (kind == PlotKind.WET)
		{
			return 3 - stage;
		}
		return 0;
	}

	public String label()
	{
		return String.valueOf(index + 1);
	}

	public enum Change
	{
		NONE, FIRST_SEEN, PLANTED, WATERED, NEW_STAGE, GREW, HARVESTED, DIED, CLEARED
	}
}
