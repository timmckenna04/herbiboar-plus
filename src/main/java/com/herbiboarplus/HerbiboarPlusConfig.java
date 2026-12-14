/*
 * Copyright (c) 2017, Tyler <https://github.com/tylerthardy>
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

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(HerbiboarPlusConfig.GROUP)
public interface HerbiboarPlusConfig extends Config
{
	String GROUP = "herbiboarplus";

	@ConfigItem(
		position = 0,
		keyName = "showStart",
		name = "Show start objects",
		description = "Show highlights for starting rocks and logs."
	)
	default boolean isStartShown()
	{
		return true;
	}

	@ConfigItem(
		position = 1,
		keyName = "showClickboxes",
		name = "Show clickboxes",
		description = "Show clickboxes on trail objects and tunnels instead of tiles."
	)
	default boolean showClickBoxes()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		position = 2,
		keyName = "colorStart",
		name = "Start color",
		description = "Color for rocks that start the trails."
	)
	default Color getStartColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		position = 3,
		keyName = "showTunnel",
		name = "Show end tunnels",
		description = "Show highlights for tunnels with herbiboars."
	)
	default boolean isTunnelShown()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 4,
		keyName = "colorTunnel",
		name = "Tunnel color",
		description = "Color for tunnels with herbiboars."
	)
	default Color getTunnelColor()
	{
		return Color.GREEN;
	}

	@ConfigItem(
		position = 5,
		keyName = "showObject",
		name = "Show trail objects",
		description = "Show highlights for mushrooms, mud, seaweed, etc."
	)
	default boolean isObjectShown()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 6,
		keyName = "colorGameObject",
		name = "Trail object color",
		description = "Color for mushrooms, mud, seaweed, etc."
	)
	default Color getObjectColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		position = 7,
		keyName = "showTrail",
		name = "Show trail",
		description = "Show highlights for trail prints."
	)
	default boolean isTrailShown()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 8,
		keyName = "colorTrail",
		name = "Trail color",
		description = "Color for mushrooms, mud, seaweed, etc."
	)
	default Color getTrailColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(
		position = 9,
		keyName = "fillTiles",
		name = "Fill tile markers",
		description = "Fill tile markers instead of only drawing their outline."
	)
	default boolean fillTiles()
	{
		return true;
	}

	@Range(max = 255)
	@ConfigItem(
		position = 10,
		keyName = "fillOpacity",
		name = "Tile fill opacity",
		description = "How solid the tile fill is, from 0 (clear) to 255 (solid)."
	)
	default int fillOpacity()
	{
		return 90;
	}

	@ConfigSection(
		position = 20,
		name = "Minimap arrow",
		description = "Arrow on the minimap pointing to where to go next."
	)
	String arrowSection = "arrow";

	@ConfigItem(
		position = 21,
		keyName = "showMinimapArrow",
		name = "Show minimap arrow",
		description = "Show an arrow on the minimap to the next search spot, tunnel or herbiboar.",
		section = arrowSection
	)
	default boolean showMinimapArrow()
	{
		return true;
	}

	@ConfigItem(
		position = 22,
		keyName = "arrowToNearestStart",
		name = "Point to nearest start",
		description = "When no trail is active, point the arrow to the nearest trail start.",
		section = arrowSection
	)
	default boolean arrowToNearestStart()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 23,
		keyName = "arrowColor",
		name = "Arrow color",
		description = "Color of the minimap arrow.",
		section = arrowSection
	)
	default Color arrowColor()
	{
		return Color.CYAN;
	}

	@ConfigSection(
		position = 30,
		name = "Herbiboar highlight",
		description = "Highlight the herbiboar at the end of the trail."
	)
	String herbiSection = "herbi";

	@ConfigItem(
		position = 31,
		keyName = "highlightHerbiOutline",
		name = "Outline",
		description = "Draw an outline around the herbiboar.",
		section = herbiSection
	)
	default boolean highlightHerbiOutline()
	{
		return true;
	}

	@ConfigItem(
		position = 32,
		keyName = "highlightHerbiHull",
		name = "Hull",
		description = "Highlight the herbiboar's hull.",
		section = herbiSection
	)
	default boolean highlightHerbiHull()
	{
		return false;
	}

	@ConfigItem(
		position = 33,
		keyName = "highlightHerbiTile",
		name = "Tile",
		description = "Highlight the herbiboar's tile.",
		section = herbiSection
	)
	default boolean highlightHerbiTile()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		position = 34,
		keyName = "herbiboarColor",
		name = "Highlight color",
		description = "Color of the herbiboar highlight.",
		section = herbiSection
	)
	default Color herbiboarColor()
	{
		return Color.CYAN;
	}

	@ConfigSection(
		position = 40,
		name = "Path lines",
		description = "Lines showing the way to the next spot."
	)
	String pathSection = "path";

	@ConfigItem(
		position = 41,
		keyName = "showPathLine",
		name = "Show path lines",
		description = "Show path lines on the world to the next spot.",
		section = pathSection
	)
	default boolean showPathLine()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 42,
		keyName = "lineColor",
		name = "Path line color",
		description = "Color of the path lines on the world.",
		section = pathSection
	)
	default Color lineColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		position = 43,
		keyName = "showMinimapLines",
		name = "Show minimap path lines",
		description = "Show path lines on the minimap.",
		section = pathSection
	)
	default boolean showMinimapLines()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		position = 44,
		keyName = "minimapPathColor",
		name = "Minimap path color",
		description = "Color of the path lines on the minimap.",
		section = pathSection
	)
	default Color minimapPathColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		position = 45,
		keyName = "pathRelativeToPlayer",
		name = "Path relative to player",
		description = "Draw the path from your position instead of from the last spot.",
		section = pathSection
	)
	default boolean pathRelativeToPlayer()
	{
		return true;
	}

	@ConfigSection(
		position = 50,
		name = "AFK helpers",
		description = "Menu swaps and other AFK helpers."
	)
	String afkSection = "afk";

	@ConfigItem(
		position = 51,
		keyName = "dynamicMenuEntrySwap",
		name = "Only allow correct trail click",
		description = "Deprioritize menu entries on every trail object except the next correct one.",
		section = afkSection
	)
	default boolean dynamicMenuEntrySwap()
	{
		return true;
	}

	@ConfigItem(
		position = 52,
		keyName = "npcMenuEntrySwap",
		name = "Hide Fossil Island NPC menus",
		description = "Deprioritize fungi, zygomite, crab, leprechaun and tree menu entries.",
		section = afkSection
	)
	default boolean npcMenuEntrySwap()
	{
		return true;
	}

	@ConfigItem(
		position = 53,
		keyName = "noLootMode",
		name = "No loot mode",
		description = "Skip harvesting the herbiboar and go straight to the next trail.",
		section = afkSection
	)
	default boolean noLootMode()
	{
		return false;
	}
}
