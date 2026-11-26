package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.logic.PlotIds;
import com.toadfx.tithefarmautopilot.logic.PlotKind;
import static org.junit.Assert.assertEquals;
import net.runelite.api.gameval.ObjectID;
import org.junit.Test;

/** Checks PlotIds' numbers against RuneLite's gameval names (runs in GitHub Actions). */
public class IdsTest
{
	@Test
	public void numbersMatchGameval()
	{
		assertEquals(ObjectID.HOSIDIUS_TITHE_EMPTY, PlotIds.EMPTY);
		assertEquals(ObjectID.HOSIDIUS_TITHE_A_1_DRY, PlotIds.FIRST);
		assertEquals(ObjectID.HOSIDIUS_TITHE_C_4_DEAD, PlotIds.LAST);
	}

	@Test
	public void everyNamedStateDecodes()
	{
		check(ObjectID.HOSIDIUS_TITHE_A_1_DRY, PlotKind.DRY, 1, 0);
		check(ObjectID.HOSIDIUS_TITHE_A_2_WET, PlotKind.WET, 2, 0);
		check(ObjectID.HOSIDIUS_TITHE_A_4, PlotKind.GROWN, 4, 0);
		check(ObjectID.HOSIDIUS_TITHE_B_3_DEAD, PlotKind.DEAD, 3, 1);
		check(ObjectID.HOSIDIUS_TITHE_B_1_WET, PlotKind.WET, 1, 1);
		check(ObjectID.HOSIDIUS_TITHE_C_3_DRY, PlotKind.DRY, 3, 2);
		check(ObjectID.HOSIDIUS_TITHE_C_4, PlotKind.GROWN, 4, 2);
		check(ObjectID.HOSIDIUS_TITHE_C_4_DEAD, PlotKind.DEAD, 4, 2);
	}

	private static void check(int id, PlotKind kind, int stage, int seed)
	{
		PlotIds.Decoded d = PlotIds.decode(id);
		assertEquals(kind, d.kind);
		assertEquals(stage, d.stage);
		assertEquals(seed, d.seed);
	}
}
