/*
 * Copyright (c) 2026, timmckenna04
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.herbiboarplus;

import com.google.inject.Provides;
import java.util.Collections;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.VarbitChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.herbiboars.HerbiboarConfig;
import net.runelite.client.plugins.herbiboars.HerbiboarPlugin;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * Add-on for the built-in Herbiboar plugin: fills in the tiles it outlines.
 * It reads the built-in plugin's tracked objects and settings instead of tracking the trail itself.
 */
@Slf4j
@PluginDescriptor(
	name = "Herbiboar Plus",
	description = "Fills the tile markers of the built-in Herbiboar plugin",
	tags = {"herbiboar", "herbi", "hunter", "tile", "fill"}
)
public class HerbiboarPlusPlugin extends Plugin
{
	@Inject
	@Getter
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private HerbiboarPlusOverlay overlay;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private ConfigManager configManager;

	// Looked up rather than injected: since RuneLite 1.13.0, @PluginDependency requires the
	// dependency to expose services, which the built-in Herbiboar plugin does not.
	@Getter
	private HerbiboarPlugin herbiboarPlugin;

	// The built-in plugin's own settings, so the fill uses the same colors and show/hide options
	@Getter
	private HerbiboarConfig herbiboarConfig;

	// Footprint ids of the trail already walked, which the built-in plugin stops highlighting
	@Getter
	private Set<Integer> walkedTrailFootprints = Collections.emptySet();

	@Override
	protected void startUp()
	{
		herbiboarPlugin = pluginManager.getPlugins().stream()
			.filter(HerbiboarPlugin.class::isInstance)
			.map(HerbiboarPlugin.class::cast)
			.findFirst()
			.orElse(null);
		if (herbiboarPlugin == null)
		{
			log.warn("Herbiboar plugin not found, Herbiboar Plus will be inactive");
		}

		herbiboarConfig = configManager.getConfig(HerbiboarConfig.class);
		overlayManager.add(overlay);

		if (client.getGameState() == GameState.LOGGED_IN)
		{
			clientThread.invokeLater(this::updateWalkedTrail);
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		herbiboarPlugin = null;
		walkedTrailFootprints = Collections.emptySet();
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		updateWalkedTrail();
	}

	// Same rule the built-in plugin uses to pick its "next trail" (whose footprints it hides)
	private void updateWalkedTrail()
	{
		if (!isActive())
		{
			walkedTrailFootprints = Collections.emptySet();
			return;
		}

		Set<Integer> walked = Collections.emptySet();
		for (HerbiboarSearchSpot spot : HerbiboarSearchSpot.values())
		{
			for (TrailToSpot trail : spot.getTrails())
			{
				if (client.getVarbitValue(trail.getVarbitId()) == trail.getValue())
				{
					walked = trail.getFootprintIds();
				}
			}
		}
		walkedTrailFootprints = walked;
	}

	/**
	 * True while the built-in Herbiboar plugin is running and the player is on the hunting grounds.
	 */
	public boolean isActive()
	{
		return herbiboarPlugin != null
			&& pluginManager.isPluginActive(herbiboarPlugin)
			&& herbiboarPlugin.isInHerbiboarArea();
	}

	@Provides
	HerbiboarPlusConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HerbiboarPlusConfig.class);
	}
}
