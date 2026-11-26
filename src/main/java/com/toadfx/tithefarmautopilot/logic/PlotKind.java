package com.toadfx.tithefarmautopilot.logic;

/** What a Tithe Farm patch looks like right now. */
public enum PlotKind
{
	/** Bare soil, ready to plant. */
	EMPTY,
	/** Planted and waiting for water this stage. */
	DRY,
	/** Watered for this stage. */
	WET,
	/** Blighted: it missed a watering. Clear it before planting again. */
	DEAD,
	/** Fully grown, ready to harvest. Grown plants never die. */
	GROWN
}
