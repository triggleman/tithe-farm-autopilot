package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.logic.Reward;
import com.toadfx.tithefarmautopilot.logic.RewardPlan;
import com.toadfx.tithefarmautopilot.logic.Rewards;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public class RewardPlanTest
{
	@Test
	public void totalMatchesWiki()
	{
		// "All untradeable rewards and unlocks total 1,150 points" (OSRS Wiki)
		assertEquals(1150, Reward.total());
		assertEquals(Reward.values().length, RewardPlan.DEFAULT_ORDER.size());
	}

	@Test
	public void runningTotalsSkipOwned()
	{
		Set<Reward> owned = EnumSet.of(Reward.GRICOLLERS_CAN);
		List<RewardPlan.Row> rows = RewardPlan.plan(RewardPlan.DEFAULT_ORDER, owned, 160, 99, 20, 0);
		assertEquals(RewardPlan.Status.OWNED, rows.get(0).status);
		// Jacket 150: affordable with 160
		assertEquals(Reward.FARMERS_JACKET, rows.get(1).reward);
		assertEquals(RewardPlan.Status.BUY_NOW, rows.get(1).status);
		// Trousers: 150 + 125 = 275, 115 short
		assertEquals(275, rows.get(2).cumulative);
		assertEquals(115, rows.get(2).pointsLeft);
		assertEquals(Rewards.fruitFor(115), rows.get(2).fruitLeft);
		assertEquals(Rewards.lapsFor(115, 20), rows.get(2).lapsLeft);
		assertEquals(-1, rows.get(2).minutesLeft);
		assertEquals(Reward.FARMERS_JACKET, RewardPlan.next(rows).reward);
		assertEquals(1150 - 200 - 160, RewardPlan.pointsLeftForAll(rows));
	}

	@Test
	public void herbSackLockedBelow58Herblore()
	{
		List<RewardPlan.Row> rows = RewardPlan.plan(RewardPlan.DEFAULT_ORDER, EnumSet.noneOf(Reward.class), 0, 40, 20, 100);
		RewardPlan.Row sack = null;
		for (RewardPlan.Row r : rows)
		{
			if (r.reward == Reward.HERB_SACK)
			{
				sack = r;
			}
		}
		assertEquals(RewardPlan.Status.LOCKED, sack.status);
		// Locked rewards don't count towards the total.
		assertEquals(1150 - 250, RewardPlan.pointsLeftForAll(rows));
	}

	@Test
	public void minutesFromRate()
	{
		List<RewardPlan.Row> rows = RewardPlan.plan(List.of(Reward.GRICOLLERS_CAN), EnumSet.noneOf(Reward.class), 0, 99, 20, 100);
		assertEquals(120, rows.get(0).minutesLeft);
		// 20 plants in a 300 s lap = 7 points a lap, 84 an hour
		assertEquals(84.0, RewardPlan.estimatePointsPerHour(20, 300), 0.01);
	}

	@Test
	public void planDone()
	{
		List<RewardPlan.Row> rows = RewardPlan.plan(RewardPlan.DEFAULT_ORDER, EnumSet.allOf(Reward.class), 50, 99, 20, 0);
		assertNull(RewardPlan.next(rows));
		assertEquals(0, RewardPlan.pointsLeftForAll(rows));
	}

	@Test
	public void saveAndReorder()
	{
		List<Reward> moved = RewardPlan.moveUp(RewardPlan.DEFAULT_ORDER, Reward.SEED_BOX);
		assertEquals(Reward.SEED_BOX, moved.get(4));
		List<Reward> back = RewardPlan.decodeOrder(RewardPlan.encodeOrder(moved));
		assertEquals(moved, back);
		// Unknown names dropped, missing rewards added on the end.
		List<Reward> partial = RewardPlan.decodeOrder("AUTO_WEED,NOPE");
		assertEquals(Reward.AUTO_WEED, partial.get(0));
		assertEquals(Reward.values().length, partial.size());
		Set<Reward> owned = RewardPlan.decodeOwned(RewardPlan.encodeOwned(EnumSet.of(Reward.SEED_BOX, Reward.AUTO_WEED)));
		assertTrue(owned.contains(Reward.SEED_BOX) && owned.contains(Reward.AUTO_WEED) && owned.size() == 2);
		assertTrue(RewardPlan.decodeOwned(null).isEmpty());
	}
}
