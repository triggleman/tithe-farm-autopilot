package com.toadfx.tithefarmautopilot;

import com.toadfx.tithefarmautopilot.coach.Grader;
import com.toadfx.tithefarmautopilot.coach.LapRecord;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class CoachTest
{
	@Test
	public void grades()
	{
		int target = Grader.targetSeconds(20, false);
		assertEquals(255, target);
		assertEquals("S", Grader.grade(20, 20, 0, 250, false));
		assertEquals("A", Grader.grade(20, 20, 0, 280, false));
		assertEquals("B", Grader.grade(20, 20, 1, 280, false));
		assertEquals("F", Grader.grade(20, 15, 5, 250, false));
		assertEquals("F", Grader.grade(10, 0, 0, 250, false));
	}

	@Test
	public void lapRecordRoundTrip()
	{
		LapRecord r = new LapRecord(123L, "Steady", 20, 19, 1, 271, "B", "a|tip");
		LapRecord back = LapRecord.decode(r.encode());
		assertEquals("Steady", back.style);
		assertEquals(19, back.harvested);
		assertEquals("4:31", back.time());
		assertEquals("atip", back.tip);
	}
}
