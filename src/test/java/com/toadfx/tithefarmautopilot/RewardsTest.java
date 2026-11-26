package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.logic.Rewards;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RewardsTest
{
	@Test
	public void wikiPoints()
	{
		// 1 per 3 fruit + 2 per 100: a full 100 = 35 (OSRS Wiki)
		assertEquals(35, Rewards.points(100));
		assertEquals(0, Rewards.points(2));
		assertEquals(1, Rewards.points(3));
		assertEquals(70, Rewards.points(200));
	}

	@Test
	public void wikiFullSackXp()
	{
		assertEquals(9660, Rewards.fullSackXp(0), 0.01);
		assertEquals(22540, Rewards.fullSackXp(1), 0.01);
		assertEquals(37030, Rewards.fullSackXp(2), 0.01);
	}

	@Test
	public void fruitAndLapsForGoal()
	{
		assertEquals(100, Rewards.fruitFor(35));
		assertEquals(Rewards.points(Rewards.fruitFor(200)) >= 200, true);
		assertEquals(Rewards.points(Rewards.fruitFor(200) - 1) < 200, true);
		// Gricoller's can: 200 points at 20 plants a lap
		assertEquals((int) Math.ceil(Rewards.fruitFor(200) / 20.0), Rewards.lapsFor(200, 20));
		assertEquals(0, Rewards.lapsFor(0, 20));
	}

	@Test
	public void seedsAndBonus()
	{
		assertEquals(-1, Rewards.bestSeed(33));
		assertEquals(0, Rewards.bestSeed(34));
		assertEquals(1, Rewards.bestSeed(73));
		assertEquals(2, Rewards.bestSeed(99));
		assertEquals(75, Rewards.toBonus(0));
		assertEquals(1, Rewards.toBonus(74));
		assertEquals(0, Rewards.toBonus(80));
		assertEquals(75, Rewards.toBonus(100));
	}
}
