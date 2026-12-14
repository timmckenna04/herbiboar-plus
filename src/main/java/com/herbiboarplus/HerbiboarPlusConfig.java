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

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("herbiboarplus")
public interface HerbiboarPlusConfig extends Config
{
	@Range(max = 255)
	@ConfigItem(
		position = 0,
		keyName = "fillOpacity",
		name = "Fill opacity",
		description = "How solid the tile fill is, from 0 (clear) to 255 (solid). Colors come from the Herbiboar plugin's settings."
	)
	default int fillOpacity()
	{
		return 90;
	}

	@ConfigItem(
		position = 1,
		keyName = "fillStarts",
		name = "Fill start objects",
		description = "Fill the tiles of the rocks, mushrooms and driftwood that start a trail."
	)
	default boolean fillStarts()
	{
		return true;
	}

	@ConfigItem(
		position = 2,
		keyName = "fillTrails",
		name = "Fill trail",
		description = "Fill the tiles of the trail footprints."
	)
	default boolean fillTrails()
	{
		return true;
	}

	@ConfigItem(
		position = 3,
		keyName = "fillObjects",
		name = "Fill trail objects",
		description = "Fill the tile of the mushroom, mud, seaweed, etc. to search next."
	)
	default boolean fillObjects()
	{
		return true;
	}

	@ConfigItem(
		position = 4,
		keyName = "fillTunnels",
		name = "Fill end tunnels",
		description = "Fill the tile of the tunnel the herbiboar is hiding in."
	)
	default boolean fillTunnels()
	{
		return true;
	}
}
