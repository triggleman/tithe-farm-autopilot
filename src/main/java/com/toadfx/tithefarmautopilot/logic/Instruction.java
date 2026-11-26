package com.toadfx.tithefarmautopilot.logic;

/** One step to show the player. */
public final class Instruction
{
	public static final Instruction NONE = new Instruction(Action.NONE, -1, "", "", Urgency.CALM);

	private final Action action;
	private final int target;
	private final String title;
	private final String detail;
	private final Urgency urgency;

	public Instruction(Action action, int target, String title, String detail, Urgency urgency)
	{
		this.action = action;
		this.target = target;
		this.title = title;
		this.detail = detail;
		this.urgency = urgency;
	}

	public Action getAction()
	{
		return action;
	}

	/** Route index of the patch to go to, or -1. */
	public int getTarget()
	{
		return target;
	}

	public String getTitle()
	{
		return title;
	}

	public String getDetail()
	{
		return detail;
	}

	public Urgency getUrgency()
	{
		return urgency;
	}

	public boolean isEmpty()
	{
		return action == Action.NONE;
	}

	@Override
	public String toString()
	{
		return action + (target >= 0 ? " #" + (target + 1) : "") + " " + title;
	}
}
