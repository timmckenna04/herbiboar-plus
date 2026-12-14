package com.herbiboarplus;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class HerbiboarPlusTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(HerbiboarPlusPlugin.class);
		RuneLite.main(args);
	}
}
