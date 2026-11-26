package com.toadfx.tithefarmautopilot.logic;

/**
 * Turns a Tithe Farm patch object ID into its state.
 *
 * <p>The game numbers the patches in one run: the empty patch (HOSIDIUS_TITHE_EMPTY, 27383), then
 * eleven IDs per seed (Golovanova, Bologano, Logavano): stages 1-3 as dry, wet and dead, then grown
 * and grown-dead. So HOSIDIUS_TITHE_A_1_DRY is 27384 and HOSIDIUS_TITHE_C_4_DEAD is 27416. The
 * numbers are checked against RuneLite's gameval ObjectID in IdsTest.
 */
public final class PlotIds
{
	public static final int EMPTY = 27383;
	public static final int FIRST = 27384;
	public static final int LAST = 27416;
	public static final int PER_SEED = 11;

	private PlotIds()
	{
	}

	public static boolean isPlot(int id)
	{
		return id >= EMPTY && id <= LAST;
	}

	/** Returns the state, or null if this isn't a Tithe Farm patch. */
	public static Decoded decode(int id)
	{
		if (id == EMPTY)
		{
			return new Decoded(PlotKind.EMPTY, 0, -1);
		}
		if (id < FIRST || id > LAST)
		{
			return null;
		}
		int offset = id - FIRST;
		int seed = offset / PER_SEED;
		int within = offset % PER_SEED;
		if (within == 9)
		{
			return new Decoded(PlotKind.GROWN, 4, seed);
		}
		if (within == 10)
		{
			return new Decoded(PlotKind.DEAD, 4, seed);
		}
		int stage = within / 3 + 1;
		switch (within % 3)
		{
			case 0:
				return new Decoded(PlotKind.DRY, stage, seed);
			case 1:
				return new Decoded(PlotKind.WET, stage, seed);
			default:
				return new Decoded(PlotKind.DEAD, stage, seed);
		}
	}

	public static final class Decoded
	{
		public final PlotKind kind;
		/** 1-3 while growing, 4 when grown, 0 when empty. */
		public final int stage;
		/** 0 Golovanova, 1 Bologano, 2 Logavano, -1 none. */
		public final int seed;

		Decoded(PlotKind kind, int stage, int seed)
		{
			this.kind = kind;
			this.stage = stage;
			this.seed = seed;
		}
	}
}
