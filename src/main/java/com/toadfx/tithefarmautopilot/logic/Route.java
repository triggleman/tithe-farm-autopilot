package com.toadfx.tithefarmautopilot.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Patch orders for every method, from the OSRS Wiki's Tithe Farm strategy tile markers.
 *
 * <p>The farm (map region 7222) has five patch columns centred at region x 19, 24, 29, 34 and 39.
 * Each column has four patches in the south half (y 33, 36, 39, 42) and four in the north half
 * (48, 51, 54, 57), plus one lone patch at (29, 27). Each patch is 3x3 tiles. Coordinates here are
 * patch centres. Where the wiki marks the tile you stand on, it's been mapped to the patch beside
 * it (the 3x3 patch nearest that tile).
 */
public final class Route
{
	public static final int REGION = 7222;

	/** Basic 20: zig-zag the two east columns (north half), down the far east and back up its
	 * neighbour (south half), then up the middle column's north half. Can be cut off at 16. */
	public static final int[] BASIC_20 = {
		34, 57, 39, 57, 34, 54, 39, 54, 39, 51, 34, 51, 34, 48, 39, 48,
		39, 42, 39, 39, 39, 36, 39, 33, 34, 33, 34, 36, 34, 39, 34, 42,
		29, 48, 29, 51, 29, 54, 29, 57,
	};

	/** Combo 20: zig-zag both west columns top to bottom, then up the middle column's south half. */
	public static final int[] COMBO_20 = {
		19, 57, 24, 57, 24, 54, 19, 54, 19, 51, 24, 51, 24, 48, 19, 48,
		19, 42, 24, 42, 24, 39, 19, 39, 19, 36, 24, 36, 24, 33, 19, 33,
		29, 33, 29, 36, 29, 39, 29, 42,
	};

	/** 23x: down the middle column to the lone patch, then back up the west side. */
	public static final int[] SIMPLE_23 = {
		24, 57, 29, 57, 24, 54, 29, 54, 24, 51, 29, 51, 29, 48, 29, 42,
		29, 39, 29, 36, 29, 33, 29, 27, 19, 33, 19, 36, 24, 39, 19, 39,
		24, 42, 19, 42, 24, 48, 19, 48, 19, 51, 19, 54, 19, 57,
	};

	/** 25x4: the centre three columns plus the lone patch, four rounds of 25. */
	public static final int[] R25X4 = {
		29, 42, 24, 42, 24, 39, 24, 36, 29, 36, 24, 33, 29, 27, 34, 33,
		29, 33, 34, 36, 34, 39, 29, 39, 34, 42, 34, 48, 34, 51, 29, 51,
		34, 54, 34, 57, 29, 57, 24, 57, 24, 54, 29, 54, 24, 51, 24, 48,
		29, 48,
	};

	/** 25x easy: east-centre column first, plants 18, 19, 22 and 23 are tended from the side. */
	public static final int[] R25_EASY = {
		34, 33, 34, 36, 34, 39, 34, 42, 34, 48, 29, 48, 29, 51, 34, 51,
		34, 54, 29, 54, 29, 57, 34, 57, 24, 57, 24, 54, 24, 51, 24, 48,
		24, 42, 29, 42, 29, 39, 24, 39, 24, 36, 29, 36, 29, 33, 24, 33,
		29, 27,
	};

	/** 25x recursive: the same 25 patches in an order that repeats every lap without corrections. */
	public static final int[] R25_RECURSIVE = {
		34, 33, 34, 36, 34, 39, 34, 42, 29, 48, 34, 48, 34, 51, 29, 51,
		29, 54, 34, 54, 34, 57, 29, 57, 24, 57, 24, 54, 24, 51, 24, 48,
		29, 42, 24, 42, 24, 39, 29, 39, 29, 36, 24, 36, 24, 33, 29, 33,
		29, 27,
	};

	/** 24x combo: harvest, replant and water in one visit around the centre three columns. */
	public static final int[] R24_COMBO = {
		29, 57, 34, 57, 34, 54, 29, 51, 34, 51, 34, 48, 34, 42, 29, 39,
		34, 39, 34, 36, 34, 33, 29, 33, 29, 27, 24, 33, 24, 36, 29, 36,
		24, 39, 24, 42, 29, 42, 24, 48, 24, 51, 24, 54, 29, 54, 24, 57,
	};

	/** 24x: the 25x4 route without the lone patch. */
	public static final int[] R24X = without(R25X4, 29, 27);

	public static final int MAX = 25;

	private Route()
	{
	}

	/** The first {@code plants} patches of a route, numbered from 0. */
	public static List<Plot> build(int[] route, int plants)
	{
		int n = Math.max(1, Math.min(route.length / 2, plants));
		List<Plot> list = new ArrayList<>(n);
		for (int i = 0; i < n; i++)
		{
			list.add(new Plot(i, route[i * 2], route[i * 2 + 1]));
		}
		return Collections.unmodifiableList(list);
	}

	/** Route position of the patch centred on this region tile, or -1 if it's not on the route. */
	public static int indexOf(int[] route, int regionX, int regionY, int plants)
	{
		int n = Math.min(route.length / 2, plants);
		for (int i = 0; i < n; i++)
		{
			if (route[i * 2] == regionX && route[i * 2 + 1] == regionY)
			{
				return i;
			}
		}
		return -1;
	}

	/** True if this region tile is the centre of a real Tithe Farm patch. */
	public static boolean isPatch(int x, int y)
	{
		if (x == 29 && y == 27)
		{
			return true;
		}
		boolean col = x == 19 || x == 24 || x == 29 || x == 34 || x == 39;
		boolean row = y == 33 || y == 36 || y == 39 || y == 42 || y == 48 || y == 51 || y == 54 || y == 57;
		return col && row;
	}

	private static int[] without(int[] route, int x, int y)
	{
		int[] out = new int[route.length - 2];
		int j = 0;
		for (int i = 0; i < route.length; i += 2)
		{
			if (route[i] == x && route[i + 1] == y)
			{
				continue;
			}
			out[j++] = route[i];
			out[j++] = route[i + 1];
		}
		return out;
	}
}
