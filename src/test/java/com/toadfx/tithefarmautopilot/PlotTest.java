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
		assertEquals(20, Route.MAX);
		assertEquals(0, Route.indexOf(34, 57, 20));
		assertEquals(19, Route.indexOf(29, 57, 20));
		assertEquals(-1, Route.indexOf(29, 57, 10));
		assertEquals(-1, Route.indexOf(19, 33, 20));
		assertEquals(12, Route.build(12).size());
		assertEquals(20, Route.build(99).size());
	}
}
