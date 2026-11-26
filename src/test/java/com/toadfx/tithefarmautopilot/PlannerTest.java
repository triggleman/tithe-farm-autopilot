package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.logic.Action;
import com.toadfx.tithefarmautopilot.logic.Farm;
import com.toadfx.tithefarmautopilot.logic.Instruction;
import com.toadfx.tithefarmautopilot.logic.PlayStyle;
import com.toadfx.tithefarmautopilot.logic.Planner;
import com.toadfx.tithefarmautopilot.logic.Plot;
import com.toadfx.tithefarmautopilot.logic.PlotKind;
import com.toadfx.tithefarmautopilot.logic.Snapshot;
import com.toadfx.tithefarmautopilot.logic.Urgency;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class PlannerTest
{
	private static Snapshot ready()
	{
		Snapshot s = new Snapshot();
		s.inFarm = true;
		s.seeds = 500;
		s.water = 80;
		s.hasFertiliser = true;
		return s;
	}

	private static Farm seen(int plants, int stageTicks)
	{
		return seen(PlayStyle.STEADY, plants);
	}

	private static Farm seen(PlayStyle style, int plants)
	{
		Farm f = new Farm(style, plants);
		for (Plot p : f.getRoute())
		{
			f.apply(p, PlotKind.EMPTY, 0, 0);
		}
		return f;
	}

	@Test
	public void outsideSaysEnter()
	{
		Snapshot s = new Snapshot();
		Instruction i = Planner.next(seen(20, 100).getRoute(), -1, s, PlayStyle.STEADY, true);
		assertEquals(Action.ENTER, i.getAction());
	}

	@Test
	public void startsAtPatchOneAndWatersBeforeMovingOn()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		Instruction i = Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.STEADY, true);
		assertEquals(Action.PLANT, i.getAction());
		assertEquals(0, i.getTarget());

		f.apply(f.getRoute().get(0), PlotKind.DRY, 1, 5);
		i = Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.STEADY, true);
		assertEquals(Action.WATER, i.getAction());
		assertEquals(0, i.getTarget());

		f.apply(f.getRoute().get(0), PlotKind.WET, 1, 7);
		i = Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.STEADY, true);
		assertEquals(Action.PLANT, i.getAction());
		assertEquals(1, i.getTarget());
	}

	@Test
	public void dyingPlantJumpsTheQueue()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		f.apply(f.getRoute().get(3), PlotKind.DRY, 1, 0);
		f.apply(f.getRoute().get(4), PlotKind.DRY, 1, 30);
		s.tick = 85;
		Instruction i = Planner.next(f.getRoute(), 4, s, PlayStyle.STEADY, true);
		assertEquals(Action.WATER, i.getAction());
		assertEquals(3, i.getTarget());
		assertEquals(Urgency.NOW, i.getUrgency());
	}

	@Test
	public void betweenLapsDepositThenRefill()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		s.fruit = 20;
		assertEquals(Action.DEPOSIT, Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getAction());
		s.fruit = 0;
		s.water = 10;
		assertEquals(Action.FILL_CANS, Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getAction());
		s.water = 60;
		s.seeds = 0;
		assertEquals(Action.GET_SEEDS, Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getAction());
		s.seeds = 50;
		s.canPlant = false;
		assertEquals(Action.GET_TOOLS, Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getAction());
	}

	@Test
	public void outfitBeforeHarvest()
	{
		Farm f = seen(10, 100);
		Snapshot s = ready();
		f.apply(f.getRoute().get(0), PlotKind.GROWN, 4, 0);
		s.outfitInInventory = true;
		assertEquals(Action.WEAR_OUTFIT, Planner.next(f.getRoute(), -1, s, PlayStyle.CHILL, true).getAction());
		assertEquals(Action.HARVEST, Planner.next(f.getRoute(), -1, s, PlayStyle.CHILL, false).getAction());
	}

	@Test
	public void picksSeedsForYourLevel()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		s.seeds = 0;
		s.farmingLevel = 76;
		s.realFarmingLevel = 76;
		Instruction i = Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true);
		assertEquals(Action.GET_SEEDS, i.getAction());
		assertEquals("Take Logavano seeds", i.getTitle());

		s.farmingLevel = 55;
		s.realFarmingLevel = 52;
		i = Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true);
		assertEquals("Take Bologano seeds", i.getTitle());
		assertTrue(i.getDetail().contains("boosted"));

		s.farmingLevel = 70;
		s.realFarmingLevel = 70;
		assertTrue(Planner.seedAdvice(s).contains("+4 boost unlocks Logavano"));

		s.farmingLevel = 30;
		s.realFarmingLevel = 30;
		assertEquals("You need 34 Farming", Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getTitle());
	}

	@Test
	public void boostWoreOffStopsPlanting()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		s.seedTier = 2;
		s.farmingLevel = 72;
		s.realFarmingLevel = 72;
		Instruction i = Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true);
		assertEquals("Boost wore off", i.getTitle());
		s.farmingLevel = 74;
		assertEquals(Action.PLANT, Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true).getAction());
	}

	@Test
	public void suggestsBetterSeedNextVisit()
	{
		Farm f = seen(20, 100);
		Snapshot s = ready();
		s.seedTier = 1;
		s.farmingLevel = 80;
		s.realFarmingLevel = 80;
		Instruction i = Planner.next(f.getRoute(), -1, s, PlayStyle.STEADY, true);
		assertEquals(Action.PLANT, i.getAction());
		assertTrue(i.getDetail().contains("Take Logavano next visit"));
	}

	@Test
	public void secsFormat()
	{
		assertEquals("0:36", Planner.secs(60));
		assertEquals("1:00", Planner.secs(100));
		assertEquals("0:00", Planner.secs(-5));
	}

	// ---------------------------------------------------------------- full-lap simulation

	@Test
	public void steady20FollowingTheStepsLosesNothing()
	{
		simulate(PlayStyle.STEADY, 20, 100, 2);
	}

	@Test
	public void steady16()
	{
		simulate(PlayStyle.STEADY, 16, 100, 3);
	}

	@Test
	public void chill8And12()
	{
		simulate(PlayStyle.CHILL, 8, 100, 5);
		simulate(PlayStyle.CHILL, 12, 100, 5);
	}

	@Test
	public void fertiliser10()
	{
		simulate(PlayStyle.FERTILISER, 10, 50, 2);
	}

	@Test
	public void fertiliserGetsUsedAfterWatering()
	{
		Farm f = seen(PlayStyle.FERTILISER, 10);
		Snapshot s = ready();
		f.apply(f.getRoute().get(0), PlotKind.DRY, 1, 0);
		f.apply(f.getRoute().get(0), PlotKind.WET, 1, 2);
		s.tick = 3;
		Instruction i = Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.FERTILISER, false);
		assertEquals(Action.FERTILISE, i.getAction());
		assertEquals(0, i.getTarget());
		f.getRoute().get(0).markFertilised(3);
		assertEquals(Action.PLANT, Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.FERTILISER, false).getAction());
		// Steady never asks for fertiliser.
		Farm g = seen(PlayStyle.STEADY, 20);
		g.apply(g.getRoute().get(0), PlotKind.DRY, 1, 0);
		g.apply(g.getRoute().get(0), PlotKind.WET, 1, 2);
		assertEquals(Action.PLANT, Planner.next(g.getRoute(), g.getCursor(), s, PlayStyle.STEADY, false).getAction());
	}

	@Test
	public void comboReplantsRightAfterHarvest()
	{
		Farm f = seen(PlayStyle.COMBO_20, 20);
		Snapshot s = ready();
		for (Plot p : f.getRoute())
		{
			f.apply(p, PlotKind.DRY, 1, 0);
			f.apply(p, PlotKind.WET, 3, 0);
		}
		f.apply(f.getRoute().get(0), PlotKind.GROWN, 4, 300);
		s.tick = 300;
		assertEquals(Action.HARVEST, Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.COMBO_20, false).getAction());
		f.apply(f.getRoute().get(0), PlotKind.EMPTY, 0, 302);
		Instruction i = Planner.next(f.getRoute(), f.getCursor(), s, PlayStyle.COMBO_20, false);
		assertEquals(Action.PLANT, i.getAction());
		assertEquals(0, i.getTarget());
	}

	@Test
	public void staggeredKeepsGroupsSpacedApart()
	{
		Farm f = seen(PlayStyle.STAGGERED, 24);
		Snapshot s = ready();
		s.tick = 10;
		// Group A (patches 1-4) in stage 1: group B may still go in.
		for (int i = 0; i < 4; i++)
		{
			f.apply(f.getRoute().get(i), PlotKind.DRY, 1, 0);
			f.apply(f.getRoute().get(i), PlotKind.WET, 1, 1);
		}
		Instruction i = Planner.next(f.getRoute(), 3, s, PlayStyle.STAGGERED, false);
		assertEquals(Action.PLANT, i.getAction());
		assertEquals(4, i.getTarget());
		// Groups A and B both in stage 1: group C waits.
		for (int k = 4; k < 8; k++)
		{
			f.apply(f.getRoute().get(k), PlotKind.DRY, 1, 5);
			f.apply(f.getRoute().get(k), PlotKind.WET, 1, 6);
		}
		assertEquals(Action.WAIT, Planner.next(f.getRoute(), 7, s, PlayStyle.STAGGERED, false).getAction());
	}

	@Test
	public void everyMethodFollowingTheStepsLosesNothing()
	{
		simulate(PlayStyle.COMBO_20, 20, 100, 2);
		simulate(PlayStyle.SIMPLE_23, 23, 100, 2);
		simulate(PlayStyle.R24X, 24, 100, 2);
		simulate(PlayStyle.R25_EASY, 25, 100, 2);
		simulate(PlayStyle.R25X4, 25, 100, 2);
		simulate(PlayStyle.R25_RECURSIVE, 25, 100, 2);
		simulate(PlayStyle.R24_COMBO, 24, 100, 2);
		simulate(PlayStyle.STAGGERED, 24, 100, 2, false);
	}

	@Test
	public void slowPlayerStillLosesNothing()
	{
		// Too slow to plant 20 in time: the planner stops planting rather than letting plants die.
		simulate(PlayStyle.STEADY, 20, 100, 6, false);
		simulate(PlayStyle.FERTILISER, 10, 50, 5, false);
		simulate(PlayStyle.R25X4, 25, 100, 5, false);
		simulate(PlayStyle.COMBO_20, 20, 100, 5, false);
	}

	private static void simulate(PlayStyle style, int plants, int stageTicks, int actionTicks)
	{
		simulate(style, plants, stageTicks, actionTicks, true);
	}

	/**
	 * Plays laps by doing exactly what the planner says, with each action taking {@code actionTicks}
	 * (walk + click + animation), and the game growing plants on its own clock. Every plant should
	 * survive and every lap should finish.
	 */
	private static void simulate(PlayStyle style, int plants, int stageTicks, int actionTicks, boolean full)
	{
		Farm f = seen(style, plants);
		Snapshot s = ready();
		s.water = 3 * plants;
		int[] stageStart = new int[plants];
		boolean[] fertilised = new boolean[plants];
		List<Farm.Lap> laps = new ArrayList<>();
		int busy = 0;
		for (int tick = 1; tick < 12000 && laps.size() < 3; tick++)
		{
			s.tick = tick;
			// The game: stages end on their own clock.
			for (Plot p : f.getRoute())
			{
				int len = fertilised[p.index] ? 50 : 100;
				if (p.isGrowing() && tick - stageStart[p.index] >= len)
				{
					if (p.getKind() == PlotKind.DRY)
					{
						f.apply(p, PlotKind.DEAD, p.getStage(), tick);
					}
					else if (p.getStage() < 3)
					{
						f.apply(p, PlotKind.DRY, p.getStage() + 1, tick);
						stageStart[p.index] = tick;
					}
					else
					{
						f.apply(p, PlotKind.GROWN, 4, tick);
					}
				}
			}
			Farm.Lap lap = f.takeFinishedLap();
			if (lap != null)
			{
				laps.add(lap);
			}
			if (busy > 0)
			{
				busy--;
				continue;
			}
			// The player: do the step.
			Instruction i = Planner.next(f.getRoute(), f.getCursor(), s, style, false);
			Plot t = i.getTarget() >= 0 ? f.getRoute().get(i.getTarget()) : null;
			switch (i.getAction())
			{
				case PLANT:
					f.apply(t, PlotKind.DRY, 1, tick);
					stageStart[t.index] = tick;
					fertilised[t.index] = false;
					s.seeds--;
					busy = actionTicks;
					break;
				case WATER:
					f.apply(t, PlotKind.WET, t.getStage(), tick);
					s.water--;
					busy = actionTicks;
					break;
				case FERTILISE:
					// The real game halves what's left of the stage; the sim restarts a short stage.
					fertilised[t.index] = true;
					stageStart[t.index] = Math.max(stageStart[t.index], tick - 50 + (100 - (tick - stageStart[t.index])) / 2);
					t.markFertilised(tick);
					busy = actionTicks;
					break;
				case HARVEST:
					f.apply(t, PlotKind.EMPTY, 0, tick);
					s.fruit++;
					busy = actionTicks;
					break;
				case CLEAR:
					f.apply(t, PlotKind.EMPTY, 0, tick);
					busy = actionTicks;
					break;
				case DEPOSIT:
					s.fruit = 0;
					busy = 8;
					break;
				case FILL_CANS:
					s.water = 3 * plants;
					busy = 15;
					break;
				case WAIT:
				case NONE:
					break;
				default:
					throw new AssertionError("Unexpected step " + i);
			}
		}
		assertEquals(style + " " + plants + ": laps finished", 3, laps.size());
		for (Farm.Lap lap : laps)
		{
			assertEquals(style + " " + plants + ": deaths", 0, lap.deaths);
			assertEquals(style + " " + plants + ": harvested what was planted", lap.planted, lap.harvested);
			if (full)
			{
				assertEquals(style + " " + plants + ": planted the whole route", plants, lap.planted);
			}
			assertTrue(lap.seconds() > 0);
		}
	}
}
