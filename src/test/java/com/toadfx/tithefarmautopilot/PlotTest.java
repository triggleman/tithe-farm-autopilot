package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.logic.Plot;
import com.toadfx.tithefarmautopilot.logic.PlotIds;
import com.toadfx.tithefarmautopilot.logic.PlotKind;
import com.toadfx.tithefarmautopilot.logic.Route;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class PlotTest
{
	@Test
	public void decodesTheIdRun()
	{
		assertEquals(PlotKind.EMPTY, PlotIds.decode(27383).kind);
		assertEquals(PlotKind.DRY, PlotIds.decode(27384).kind);
		assertEquals(PlotKind.WET, PlotIds.decode(27385).kind);
		assertEquals(PlotKind.DEAD, PlotIds.decode(27386).kind);
		assertEquals(2, PlotIds.decode(27387).stage);
		assertEquals(PlotKind.GROWN, PlotIds.decode(27393).kind);
		assertEquals(PlotKind.DRY, PlotIds.decode(27406).kind);
		assertEquals(2, PlotIds.decode(27406).seed);
		assertEquals(PlotKind.GROWN, PlotIds.decode(27415).kind);
		assertNull(PlotIds.decode(27417));
		assertNull(PlotIds.decode(27382));
	}

	@Test
	public void lifecycleAndTimer()
	{
		Plot p = new Plot(0, 34, 57);
		assertEquals(Plot.Change.FIRST_SEEN, p.update(PlotKind.EMPTY, 0, 0));
		assertEquals(Plot.Change.PLANTED, p.update(PlotKind.DRY, 1, 10));
		assertEquals(100, p.ticksLeft(10));
		assertEquals(3, p.wateringsLeft());
		assertEquals(Plot.Change.WATERED, p.update(PlotKind.WET, 1, 12));
		// Watering doesn't restart the stage clock.
		assertEquals(98, p.ticksLeft(12));
		assertEquals(2, p.wateringsLeft());
		assertEquals(Plot.Change.NEW_STAGE, p.update(PlotKind.DRY, 2, 110));
		assertEquals(100, p.ticksLeft(110));
		p.update(PlotKind.WET, 2, 115);
		p.update(PlotKind.DRY, 3, 210);
		p.update(PlotKind.WET, 3, 215);
		assertEquals(0, p.wateringsLeft());
		assertEquals(Plot.Change.GREW, p.update(PlotKind.GROWN, 4, 310));
		assertEquals(-1, p.ticksLeft(310));
		assertEquals(Plot.Change.HARVESTED, p.update(PlotKind.EMPTY, 0, 320));
	}

	@Test
	public void learnsFertilisedStageLength()
	{
		Plot p = new Plot(0, 34, 57);
		p.update(PlotKind.EMPTY, 0, 0);
		p.update(PlotKind.DRY, 1, 0);
		p.update(PlotKind.WET, 1, 2);
		p.update(PlotKind.DRY, 2, 50);
		assertEquals(Plot.FAST_STAGE_TICKS, p.getStageTicks());
		assertEquals(50, p.ticksLeft(50));
	}

	@Test
	public void death()
	{
		Plot p = new Plot(0, 34, 57);
		p.update(PlotKind.EMPTY, 0, 0);
		p.update(PlotKind.DRY, 1, 0);
		assertEquals(Plot.Change.DIED, p.update(PlotKind.DEAD, 1, 100));
		assertEquals(Plot.Change.CLEARED, p.update(PlotKind.EMPTY, 0, 110));
	}

	@Test
	public void routeIsTheWikiBasic20()
	{
		assertEquals(0, Route.indexOf(Route.BASIC_20, 34, 57, 20));
		assertEquals(19, Route.indexOf(Route.BASIC_20, 29, 57, 20));
		assertEquals(-1, Route.indexOf(Route.BASIC_20, 29, 57, 10));
		assertEquals(-1, Route.indexOf(Route.BASIC_20, 19, 33, 20));
		assertEquals(12, Route.build(Route.BASIC_20, 12).size());
		assertEquals(20, Route.build(Route.BASIC_20, 99).size());
	}

	@Test
	public void everyRouteUsesRealPatchesOnce()
	{
		for (com.toadfx.tithefarmautopilot.logic.PlayStyle style : com.toadfx.tithefarmautopilot.logic.PlayStyle.values())
		{
			int[] r = style.route();
			java.util.Set<Integer> seen = new java.util.HashSet<>();
			for (int i = 0; i < r.length; i += 2)
			{
				org.junit.Assert.assertTrue(style + " patch " + r[i] + "," + r[i + 1], Route.isPatch(r[i], r[i + 1]));
				org.junit.Assert.assertTrue(style + " repeats " + r[i] + "," + r[i + 1], seen.add(r[i] * 100 + r[i + 1]));
			}
		}
		assertEquals(20, Route.COMBO_20.length / 2);
		assertEquals(23, Route.SIMPLE_23.length / 2);
		assertEquals(25, Route.R25X4.length / 2);
		assertEquals(24, Route.R24X.length / 2);
		assertEquals(25, Route.R25_EASY.length / 2);
		assertEquals(25, Route.R25_RECURSIVE.length / 2);
		assertEquals(24, Route.R24_COMBO.length / 2);
	}

	@Test
	public void fertiliserHalvesTheRestOfTheStage()
	{
		Plot p = new Plot(0, 34, 57);
		p.update(PlotKind.EMPTY, 0, 0);
		p.update(PlotKind.DRY, 1, 0);
		p.update(PlotKind.WET, 1, 2);
		p.markFertilised(10);
		// 90 ticks were left, now 45.
		assertEquals(45, p.ticksLeft(10));
		org.junit.Assert.assertTrue(p.isFertilised());
		p.update(PlotKind.DRY, 2, 55);
		assertEquals(50, p.ticksLeft(55));
		p.update(PlotKind.WET, 2, 56);
		p.update(PlotKind.DRY, 3, 105);
		p.update(PlotKind.WET, 3, 106);
		p.update(PlotKind.GROWN, 4, 155);
		p.update(PlotKind.EMPTY, 0, 160);
		org.junit.Assert.assertFalse(p.isFertilised());
	}
}
