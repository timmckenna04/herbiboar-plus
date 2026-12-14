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

import com.google.common.collect.ImmutableList;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.plugins.herbiboars.HerbiboarConfig;
import net.runelite.client.plugins.herbiboars.HerbiboarPlugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.ColorUtil;

/**
 * Fills the tiles that the built-in Herbiboar plugin outlines, using the same show/hide rules and colors.
 * The built-in plugin still draws the outline, so this only adds the fill.
 */
class HerbiboarPlusOverlay extends Overlay
{
	// Tunnels at the end of each trail, indexed by the "finish" varbit minus one (same order as the built-in plugin)
	private static final List<WorldPoint> END_LOCATIONS = ImmutableList.of(
		new WorldPoint(3693, 3798, 0),
		new WorldPoint(3702, 3808, 0),
		new WorldPoint(3703, 3826, 0),
		new WorldPoint(3710, 3881, 0),
		new WorldPoint(3700, 3877, 0),
		new WorldPoint(3715, 3840, 0),
		new WorldPoint(3751, 3849, 0),
		new WorldPoint(3685, 3869, 0),
		new WorldPoint(3681, 3863, 0)
	);

	private final HerbiboarPlusPlugin plugin;
	private final HerbiboarPlusConfig config;

	@Inject
	HerbiboarPlusOverlay(HerbiboarPlusPlugin plugin, HerbiboarPlusConfig config)
	{
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		// Draw under the built-in plugin's outline
		setPriority(PRIORITY_LOW);
		this.plugin = plugin;
		this.config = config;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.isActive())
		{
			return null;
		}

		HerbiboarPlugin herbiboar = plugin.getHerbiboarPlugin();
		HerbiboarConfig herbiConfig = plugin.getHerbiboarConfig();

		// The built-in plugin's search spot type isn't public, so read it as a plain enum
		List<? extends Enum<?>> currentPath = herbiboar.getCurrentPath();
		int finishId = herbiboar.getFinishId();

		// Start objects, shown before the first spot is searched
		if (config.fillStarts() && herbiConfig.isStartShown() && currentPath.isEmpty() && finishId == 0)
		{
			for (TileObject start : herbiboar.getStarts().values())
			{
				fillTile(graphics, start, herbiConfig.getStartColor());
			}
		}

		// Trail footprints, except the trail already walked
		if (config.fillTrails() && herbiConfig.isTrailShown())
		{
			Set<Integer> shownTrailIds = herbiboar.getShownTrails();
			Set<Integer> walked = plugin.getWalkedTrailFootprints();
			for (TileObject footprint : herbiboar.getTrails().values())
			{
				int id = footprint.getId();
				if (shownTrailIds.contains(id) && (finishId > 0 || !walked.isEmpty() && !walked.contains(id)))
				{
					fillTile(graphics, footprint, herbiConfig.getTrailColor());
				}
			}
		}

		// With "Show clickboxes" on, the built-in plugin fills the clickbox of these two itself
		boolean tilesShown = !herbiConfig.showClickBoxes();

		// The next object to search (mushroom, mud, seaweed, etc)
		if (config.fillObjects() && tilesShown && herbiConfig.isObjectShown() && finishId == 0 && !currentPath.isEmpty())
		{
			String lastSpot = currentPath.get(currentPath.size() - 1).name();
			WorldPoint location = HerbiboarSearchSpot.valueOf(lastSpot).getLocation();
			fillTile(graphics, herbiboar.getTrailObjects().get(location), herbiConfig.getObjectColor());
		}

		// The tunnel the herbiboar is hiding in
		if (config.fillTunnels() && tilesShown && herbiConfig.isTunnelShown() && finishId > 0 && finishId <= END_LOCATIONS.size())
		{
			WorldPoint location = END_LOCATIONS.get(finishId - 1);
			fillTile(graphics, herbiboar.getTunnels().get(location), herbiConfig.getTunnelColor());
		}

		return null;
	}

	private void fillTile(Graphics2D graphics, TileObject object, Color color)
	{
		if (object == null)
		{
			return;
		}

		Polygon poly = object.getCanvasTilePoly();
		if (poly == null)
		{
			return;
		}

		graphics.setColor(ColorUtil.colorWithAlpha(color, Math.min(config.fillOpacity(), color.getAlpha())));
		graphics.fill(poly);
	}
}
