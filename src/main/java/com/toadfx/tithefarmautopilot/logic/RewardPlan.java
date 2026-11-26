package com.toadfx.tithefarmautopilot.logic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Plans the shop: walks your rewards in order, skipping what you own, and works out the running
 * total of points, what you can buy now, and the fruit, laps and time left for the rest.
 */
public final class RewardPlan
{
	/** ToadFx's suggested order: the can first (fewer refills makes every lap after it faster). */
	public static final List<Reward> DEFAULT_ORDER = List.of(
		Reward.GRICOLLERS_CAN, Reward.FARMERS_JACKET, Reward.FARMERS_TROUSERS, Reward.FARMERS_HAT,
		Reward.FARMERS_BOOTS, Reward.SEED_BOX, Reward.HERB_SACK, Reward.AUTO_WEED);

	public enum Status
	{
		OWNED, BUY_NOW, SAVING, LOCKED
	}

	public static final class Row
	{
		public final Reward reward;
		public final Status status;
		/** Points needed to buy this and everything before it (not owned, not locked). */
		public final int cumulative;
		public final int pointsLeft;
		public final int fruitLeft;
		public final int lapsLeft;
		/** Minutes at the current rate, or -1 if unknown. */
		public final int minutesLeft;

		Row(Reward reward, Status status, int cumulative, int pointsLeft, int fruitLeft, int lapsLeft, int minutesLeft)
		{
			this.reward = reward;
			this.status = status;
			this.cumulative = cumulative;
			this.pointsLeft = pointsLeft;
			this.fruitLeft = fruitLeft;
			this.lapsLeft = lapsLeft;
			this.minutesLeft = minutesLeft;
		}
	}

	private RewardPlan()
	{
	}

	/**
	 * @param order         rewards in the order you want them
	 * @param owned         rewards you already have
	 * @param points        Tithe points now
	 * @param herblore      real Herblore level (-1 if unknown, treated as enough)
	 * @param plants        plants per lap (for laps left)
	 * @param pointsPerHour your rate, or 0 if unknown
	 */
	public static List<Row> plan(List<Reward> order, Set<Reward> owned, int points, int herblore, int plants, double pointsPerHour)
	{
		List<Row> rows = new ArrayList<>();
		int cumulative = 0;
		int have = Math.max(0, points);
		for (Reward r : order)
		{
			if (owned.contains(r))
			{
				rows.add(new Row(r, Status.OWNED, cumulative, 0, 0, 0, 0));
				continue;
			}
			if (herblore >= 0 && herblore < r.herbloreNeeded())
			{
				rows.add(new Row(r, Status.LOCKED, cumulative, 0, 0, 0, -1));
				continue;
			}
			cumulative += r.cost();
			int left = Math.max(0, cumulative - have);
			if (left == 0)
			{
				rows.add(new Row(r, Status.BUY_NOW, cumulative, 0, 0, 0, 0));
			}
			else
			{
				int minutes = pointsPerHour > 0 ? (int) Math.ceil(left / pointsPerHour * 60) : -1;
				rows.add(new Row(r, Status.SAVING, cumulative, left, Rewards.fruitFor(left), Rewards.lapsFor(left, plants), minutes));
			}
		}
		return rows;
	}

	/** The first reward you don't own and can buy (by level), or null when the plan is done. */
	public static Row next(List<Row> rows)
	{
		for (Row r : rows)
		{
			if (r.status == Status.BUY_NOW || r.status == Status.SAVING)
			{
				return r;
			}
		}
		return null;
	}

	/** Points left for everything you still want, or 0. */
	public static int pointsLeftForAll(List<Row> rows)
	{
		int max = 0;
		for (Row r : rows)
		{
			max = Math.max(max, r.pointsLeft);
		}
		return max;
	}

	/** Points per hour from plants per lap and lap time: 35 points per 100 fruit. */
	public static double estimatePointsPerHour(int plants, int lapSeconds)
	{
		if (plants <= 0 || lapSeconds <= 0)
		{
			return 0;
		}
		return plants * 0.35 * 3600.0 / lapSeconds;
	}

	// ---------------------------------------------------------------- saving in the config

	public static String encodeOrder(List<Reward> order)
	{
		StringBuilder sb = new StringBuilder();
		for (Reward r : order)
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(r.name());
		}
		return sb.toString();
	}

	/** Reads a saved order; unknown names are dropped and missing rewards go on the end. */
	public static List<Reward> decodeOrder(String s)
	{
		List<Reward> order = new ArrayList<>();
		if (s != null)
		{
			for (String part : s.split(","))
			{
				try
				{
					Reward r = Reward.valueOf(part.trim());
					if (!order.contains(r))
					{
						order.add(r);
					}
				}
				catch (IllegalArgumentException ignored)
				{
					// Renamed or removed reward.
				}
			}
		}
		for (Reward r : DEFAULT_ORDER)
		{
			if (!order.contains(r))
			{
				order.add(r);
			}
		}
		return order;
	}

	public static String encodeOwned(Collection<Reward> owned)
	{
		return encodeOrder(new ArrayList<>(owned));
	}

	public static Set<Reward> decodeOwned(String s)
	{
		Set<Reward> owned = EnumSet.noneOf(Reward.class);
		if (s != null && !s.isEmpty())
		{
			for (String part : s.split(","))
			{
				try
				{
					owned.add(Reward.valueOf(part.trim()));
				}
				catch (IllegalArgumentException ignored)
				{
					// Renamed or removed reward.
				}
			}
		}
		return owned;
	}

	/** Moves a reward one place earlier. */
	public static List<Reward> moveUp(List<Reward> order, Reward r)
	{
		List<Reward> copy = new ArrayList<>(order);
		int i = copy.indexOf(r);
		if (i > 0)
		{
			copy.remove(i);
			copy.add(i - 1, r);
		}
		return copy;
	}
}
