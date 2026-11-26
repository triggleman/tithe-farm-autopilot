package com.toadfx.tithefarmautopilot.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The patch order used by every play style.
 *
 * <p>The farm (map region 7222) has five patch columns centred at region x 19, 24, 29, 34 and 39.
 * Each column has four patches in the south half (y 33, 36, 39, 42) and four in the north half
 * (48, 51, 54, 57), plus one lone patch at (29, 27). Coordinates are patch centres.
 *
 * <p>The order is the OSRS Wiki's basic 20-plant route: zig-zag down the two east columns through
 * the north half, down the far east column and back up its neighbour in the south half, then up
 * the middle column's north half. The wiki says it can be cut off at 16. Shorter styles use the
 * first plants of the same route, so the patches stay together and close to the sack and barrel.
 */
public final class Route
{
	public static final int REGION = 7222;

	private static final int[] BASIC_20 = {
		34, 57, 39, 57, 34, 54, 39, 54, 39, 51, 34, 51, 34, 48, 39, 48,
		39, 42, 39, 39, 39, 36, 39, 33, 34, 33, 34, 36, 34, 39, 34, 42,
		29, 48, 29, 51, 29, 54, 29, 57,
	};

	public static final int MAX = BASIC_20.length / 2;

	private Route()
	{
	}

	/** The first {@code plants} patches of the route, numbered from 0. */
	public static List<Plot> build(int plants)
	{
		int n = Math.max(1, Math.min(MAX, plants));
		List<Plot> list = new ArrayList<>(n);
		for (int i = 0; i < n; i++)
		{
			list.add(new Plot(i, BASIC_20[i * 2], BASIC_20[i * 2 + 1]));
		}
		return Collections.unmodifiableList(list);
	}

	/** Route position of the patch centred on this region tile, or -1 if it's not on the route. */
	public static int indexOf(int regionX, int regionY, int plants)
	{
		int n = Math.min(MAX, plants);
		for (int i = 0; i < n; i++)
		{
			if (BASIC_20[i * 2] == regionX && BASIC_20[i * 2 + 1] == regionY)
			{
				return i;
			}
		}
		return -1;
	}
}
