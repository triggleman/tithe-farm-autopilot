package com.toadfx.tithefarmautopilot.coach;

/** One finished lap: plant everything, grow, harvest. */
public final class LapRecord
{
	public final long endedAt;
	public final String style;
	public final int plants;
	public final int harvested;
	public final int deaths;
	public final int seconds;
	public final String grade;
	public final String tip;

	public LapRecord(long endedAt, String style, int plants, int harvested, int deaths, int seconds, String grade, String tip)
	{
		this.endedAt = endedAt;
		this.style = style;
		this.plants = plants;
		this.harvested = harvested;
		this.deaths = deaths;
		this.seconds = seconds;
		this.grade = grade;
		this.tip = tip;
	}

	public String time()
	{
		return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
	}

	/** Compact form for saving in the config: fields joined by '|'. */
	public String encode()
	{
		return endedAt + "|" + style.replace("|", "") + "|" + plants + "|" + harvested + "|" + deaths + "|" + seconds + "|" + grade + "|" + tip.replace("|", "");
	}

	public static LapRecord decode(String s)
	{
		try
		{
			String[] f = s.split("\\|", -1);
			return new LapRecord(Long.parseLong(f[0]), f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]),
				Integer.parseInt(f[4]), Integer.parseInt(f[5]), f[6], f.length > 7 ? f[7] : "");
		}
		catch (RuntimeException e)
		{
			return null;
		}
	}
}
