package com.toadfx.tithefarmautopilot.logic;

/** What the planner needs to know about the player each tick. Plain fields so tests can fill it in. */
public final class Snapshot
{
	public boolean inFarm;
	public int tick;
	public int seeds;
	/** Water left: doses in normal cans plus Gricoller's can charges. */
	public int water;
	/** Doses in normal watering cans only (the plugin adds Gricoller's can charges). */
	public int cansWater;
	public boolean hasGricollerCan;
	public int cans;
	public boolean canPlant = true;
	public boolean hasSpade = true;
	public int fruit;
	/** Farmer's outfit pieces in the inventory (owned but not worn). */
	public boolean outfitInInventory;
	public boolean hasFertiliser;
}
