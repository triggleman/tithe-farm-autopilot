package com.toadfx.tithefarmautopilot;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Launches RuneLite with Tithe Farm Autopilot loaded. Run this from IntelliJ, or use the Gradle "run" task. */
public class TitheFarmAutopilotPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(TitheFarmAutopilotPlugin.class);
		RuneLite.main(args);
	}
}
