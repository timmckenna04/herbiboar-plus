/*
 * Copyright (c) 2017, Tyler <https://github.com/tylerthardy>
 * Copyright (c) 2020, dekvall <https://github.com/dekvall>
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
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.inject.Provides;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GroundObjectDespawned;
import net.runelite.api.events.GroundObjectSpawned;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.npcoverlay.HighlightedNpc;
import net.runelite.client.game.npcoverlay.NpcOverlayService;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;
import java.awt.Color;
import java.util.ArrayList;
import java.util.function.Function;
import net.runelite.api.ChatMessageType;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import org.apache.commons.lang3.ArrayUtils;

@PluginDescriptor(
	name = "Herbiboar Plus",
	description = "Herbiboar with a minimap arrow, herbiboar outline and filled tile markers",
	tags = {"herblore", "hunter", "skilling", "overlay"}
)
@Slf4j
@Getter
public class HerbiboarPlusPlugin extends Plugin
{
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

	// Where each trail starts (from Herbi AFK), used to point the arrow at the nearest start
	private static final List<WorldPoint> START_LOCATIONS = ImmutableList.of(
		new WorldPoint(3686, 3870, 0),
		new WorldPoint(3751, 3850, 0),
		new WorldPoint(3695, 3800, 0),
		new WorldPoint(3704, 3810, 0),
		new WorldPoint(3705, 3830, 0)
	);

	private static final String HERBIBOAR_NAME = "Herbiboar";
	private static final String HERBI_STUN = "You stun the creature";
	private static final String HERBI_KC = "Your herbiboar harvest count is:";
	private static final String HERBI_CIRCLES = "The creature has successfully confused you with its tracks, leading you round in circles";
	private static final int PATH_LINE_DIVISION = 10;

	private static final String[] TRAIL_MENU_ENTRY_TARGETS = {
		"Tunnel", "Mushroom", "Smelly mushroom", "Muddy patch", "Seaweed", "Rock", "Driftwood"
	};

	private static final String[] NPC_MENU_ENTRY_TARGETS = {
		"Ancient Fungi", "Ancient Zygomite", "Ammonite Crab", "Tool Leprechaun", "Tree patch", "Teak tree", "Mahogany tree"
	};

	private WorldPoint arrowTarget;
	private List<WorldPoint> pathLinePoints = new ArrayList<>();
	private boolean stunned;
	private boolean herbiboarVisible;

	private static final Set<Integer> START_OBJECT_IDS = ImmutableSet.of(
		ObjectID.HUNTING_TRAIL_SPAWN_FOSSIL1,
		ObjectID.HUNTING_TRAIL_SPAWN_FOSSIL2,
		ObjectID.HUNTING_TRAIL_SPAWN_FOSSIL3,
		ObjectID.HUNTING_TRAIL_SPAWN_FOSSIL4,
		ObjectID.HUNTING_TRAIL_SPAWN_FOSSIL5
	);

	private static final List<Integer> HERBIBOAR_REGIONS = ImmutableList.of(
		14652,
		14651,
		14908,
		14907
	);

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private HerbiboarPlusOverlay overlay;

	@Inject
	private HerbiboarPlusMinimapOverlay minimapOverlay;

	@Inject
	private HerbiboarPlusConfig config;

	@Inject
	private NpcOverlayService npcOverlayService;

	/**
	 * Objects which appear at the beginning of Herbiboar hunting trails
	 */
	private final Map<WorldPoint, TileObject> starts = new HashMap<>();
	/**
	 * Herbiboar hunting "footstep" trail objects
	 */
	private final Map<WorldPoint, TileObject> trails = new HashMap<>();
	/**
	 * Objects which trigger next trail (mushrooms, mud, seaweed, etc)
	 */
	private final Map<WorldPoint, TileObject> trailObjects = new HashMap<>();
	/**
	 * Tunnel where the Herbiboar is hiding at the end of a trail
	 */
	private final Map<WorldPoint, TileObject> tunnels = new HashMap<>();
	/**
	 * Trail object IDs which should be highlighted
	 */
	private final Set<Integer> shownTrails = new HashSet<>();
	/**
	 * Sequence of herbiboar spots searched along the current trail
	 */
	private final List<HerbiboarSearchSpot> currentPath = Lists.newArrayList();

	private boolean inHerbiboarArea;
	private TrailToSpot nextTrail;
	private HerbiboarSearchSpot.Group currentGroup;
	private int finishId;

	private boolean started;
	private WorldPoint startPoint;
	private HerbiboarStart startSpot;

	@Provides
	HerbiboarPlusConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HerbiboarPlusConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(overlay);
		overlayManager.add(minimapOverlay);
		npcOverlayService.registerHighlighter(herbiboarHighlighter);

		if (client.getGameState() == GameState.LOGGED_IN)
		{
			clientThread.invokeLater(() ->
			{
				inHerbiboarArea = checkArea();
				updateTrailData();
			});
		}
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		overlayManager.remove(minimapOverlay);
		npcOverlayService.unregisterHighlighter(herbiboarHighlighter);
		resetTrailData();
		clearCache();
		inHerbiboarArea = false;
	}

	private void updateTrailData()
	{
		if (!isInHerbiboarArea())
		{
			return;
		}

		boolean pathActive = false;
		boolean wasStarted = started;

		// Get trail data
		for (HerbiboarSearchSpot spot : HerbiboarSearchSpot.values())
		{
			for (TrailToSpot trail : spot.getTrails())
			{
				int value = client.getVarbitValue(trail.getVarbitId());

				if (value == trail.getValue())
				{
					// The trail after you have searched the spot
					currentGroup = spot.getGroup();
					nextTrail = trail;

					// You never visit the same spot twice
					if (!currentPath.contains(spot))
					{
						currentPath.add(spot);
					}
				}
				else if (value > 0)
				{
					// The current trail
					shownTrails.addAll(trail.getFootprintIds());
					pathActive = true;
				}
			}
		}

		finishId = client.getVarbitValue(VarbitID.HUNTING_TRAIL_ENDS_FOSSIL);

		// The started varbit doesn't get set until the first spot of the rotation has been searched
		// so we need to use the current group as an indicator of the rotation being started
		started = client.getVarbitValue(VarbitID.HUNTING_TRAILS_USED_FOSSIL) > 0 || currentGroup != null;
		boolean finished = !pathActive && started;

		if (!wasStarted && started)
		{
			stunned = false;
			startSpot = HerbiboarStart.from(startPoint);
		}

		if (finished)
		{
			resetTrailData();
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked menuOpt)
	{
		if (!inHerbiboarArea || started || MenuAction.GAME_OBJECT_FIRST_OPTION != menuOpt.getMenuAction())
		{
			return;
		}

		switch (Text.removeTags(menuOpt.getMenuTarget()))
		{
			case "Rock":
			case "Mushroom":
			case "Driftwood":
				startPoint = WorldPoint.fromScene(client, menuOpt.getParam0(), menuOpt.getParam1(), client.getPlane());
		}
	}

	private void resetTrailData()
	{
		log.debug("Reset trail data");
		shownTrails.clear();
		currentPath.clear();
		nextTrail = null;
		currentGroup = null;
		finishId = 0;
		started = false;
		startPoint = null;
		startSpot = null;
	}

	private void clearCache()
	{
		starts.clear();
		trails.clear();
		trailObjects.clear();
		tunnels.clear();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case HOPPING:
			case LOGGING_IN:
				resetTrailData();
				stunned = false;
				arrowTarget = null;
				pathLinePoints = new ArrayList<>();
				break;
			case LOADING:
				clearCache();
				inHerbiboarArea = checkArea();
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		updateTrailData();
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		onTileObject(null, event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		onTileObject(event.getGameObject(), null);
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event)
	{
		onTileObject(null, event.getGroundObject());
	}

	@Subscribe
	public void onGroundObjectDespawned(GroundObjectDespawned event)
	{
		onTileObject(event.getGroundObject(), null);
	}

	// Store relevant GameObjects (starts, tracks on trails, objects used to trigger next trails, and tunnels)
	private void onTileObject(TileObject oldObject, TileObject newObject)
	{
		if (oldObject != null)
		{
			WorldPoint oldLocation = oldObject.getWorldLocation();
			starts.remove(oldLocation);
			trails.remove(oldLocation);
			trailObjects.remove(oldLocation);
			tunnels.remove(oldLocation);
		}

		if (newObject == null)
		{
			return;
		}

		// Starts
		if (START_OBJECT_IDS.contains(newObject.getId()))
		{
			starts.put(newObject.getWorldLocation(), newObject);
			return;
		}

		// Trails
		if (HerbiboarSearchSpot.isTrail(newObject.getId()))
		{
			trails.put(newObject.getWorldLocation(), newObject);
			return;
		}

		// GameObject to trigger next trail (mushrooms, mud, seaweed, etc)
		if (HerbiboarSearchSpot.isSearchSpot(newObject.getWorldLocation()))
		{
			trailObjects.put(newObject.getWorldLocation(), newObject);
			return;
		}

		// Herbiboar tunnel
		if (END_LOCATIONS.contains(newObject.getWorldLocation()))
		{
			tunnels.put(newObject.getWorldLocation(), newObject);
		}
	}

	private boolean checkArea()
	{
		final int[] mapRegions = client.getMapRegions();
		for (int region : HERBIBOAR_REGIONS)
		{
			if (ArrayUtils.contains(mapRegions, region))
			{
				return true;
			}
		}
		return false;
	}

	List<WorldPoint> getEndLocations()
	{
		return END_LOCATIONS;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (HerbiboarPlusConfig.GROUP.equals(event.getGroup()))
		{
			npcOverlayService.rebuild();
		}
	}

	// ---- Herbi AFK features: arrow target, path lines, menu swaps ----

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (!inHerbiboarArea || player == null)
		{
			arrowTarget = null;
			pathLinePoints = new ArrayList<>();
			stunned = false;
			return;
		}

		herbiboarVisible = findHerbiboar() != null;
		if (herbiboarVisible)
		{
			npcOverlayService.rebuild();
		}

		arrowTarget = computeTarget(player.getWorldLocation());

		WorldPoint lineStart = config.pathRelativeToPlayer() ? player.getWorldLocation() : previousSpot();
		if (lineStart == null)
		{
			lineStart = player.getWorldLocation();
		}
		pathLinePoints = arrowTarget == null ? new ArrayList<>() : getPathLinePoints(lineStart, arrowTarget);
	}

	/**
	 * Where to go next: the herbiboar once it is stunned, then the end tunnel,
	 * then the next spot to search, else the nearest trail start.
	 */
	private WorldPoint computeTarget(WorldPoint playerLocation)
	{
		boolean skipLoot = stunned && config.noLootMode();

		if (!skipLoot)
		{
			NPC herbiboar = findHerbiboar();
			if (herbiboar != null)
			{
				return herbiboar.getWorldLocation();
			}
		}

		if (!skipLoot && finishId > 0 && finishId <= END_LOCATIONS.size())
		{
			return END_LOCATIONS.get(finishId - 1);
		}

		if (!skipLoot && !currentPath.isEmpty())
		{
			return currentPath.get(currentPath.size() - 1).getLocation();
		}

		if ((!started || skipLoot) && config.arrowToNearestStart())
		{
			WorldPoint nearest = null;
			int best = Integer.MAX_VALUE;
			for (WorldPoint start : START_LOCATIONS)
			{
				int d = playerLocation.distanceTo2D(start);
				if (d < best)
				{
					best = d;
					nearest = start;
				}
			}
			return nearest;
		}

		return null;
	}

	// The spot the current trail leg started from, for non-player-relative path lines
	private WorldPoint previousSpot()
	{
		int size = currentPath.size();
		if (finishId > 0 && size > 0)
		{
			return currentPath.get(size - 1).getLocation();
		}
		if (size >= 2)
		{
			return currentPath.get(size - 2).getLocation();
		}
		return startPoint;
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		String message = Text.sanitize(Text.removeTags(event.getMessage()));
		if (message.contains(HERBI_STUN))
		{
			stunned = true;
		}
		else if (message.contains(HERBI_KC) || message.contains(HERBI_CIRCLES))
		{
			stunned = false;
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!inHerbiboarArea)
		{
			return;
		}

		String target = event.getTarget();
		MenuEntry entry = event.getMenuEntry();

		if (config.dynamicMenuEntrySwap())
		{
			for (String menuTarget : TRAIL_MENU_ENTRY_TARGETS)
			{
				if (target.contains(menuTarget))
				{
					WorldPoint point = WorldPoint.fromScene(client, entry.getParam0(), entry.getParam1(), client.getPlane());
					// Once the herbiboar is out, every trail object is the wrong click
					boolean goingToHerbi = herbiboarVisible && !(stunned && config.noLootMode());
					if (arrowTarget != null && (goingToHerbi || !point.equals(arrowTarget)))
					{
						entry.setDeprioritized(true);
					}
					return;
				}
			}

			if (stunned && config.noLootMode() && target.contains(HERBIBOAR_NAME))
			{
				entry.setDeprioritized(true);
				return;
			}
		}

		if (config.npcMenuEntrySwap())
		{
			for (String menuTarget : NPC_MENU_ENTRY_TARGETS)
			{
				if (target.contains(menuTarget))
				{
					entry.setDeprioritized(true);
					return;
				}
			}
		}
	}

	private static List<WorldPoint> getPathLinePoints(WorldPoint start, WorldPoint end)
	{
		List<WorldPoint> points = new ArrayList<>();
		double distance = start.distanceTo2D(end);
		int divisions = Math.max(1, (int) Math.ceil(distance / PATH_LINE_DIVISION));

		points.add(start);
		if (divisions > 1)
		{
			double angle = Math.atan2(end.getY() - start.getY(), end.getX() - start.getX());
			double step = distance / divisions;
			int dx = (int) (step * Math.cos(angle));
			int dy = (int) (step * Math.sin(angle));
			int x = start.getX();
			int y = start.getY();
			for (int i = 1; i < divisions; i++)
			{
				x += dx;
				y += dy;
				points.add(new WorldPoint(x, y, 0));
			}
		}
		points.add(end);
		return points;
	}

	private NPC findHerbiboar()
	{
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			if (npc != null && HERBIBOAR_NAME.equals(npc.getName()))
			{
				return npc;
			}
		}
		return null;
	}

	private final Function<NPC, HighlightedNpc> herbiboarHighlighter = (n) ->
	{
		boolean any = config.highlightHerbiOutline() || config.highlightHerbiHull() || config.highlightHerbiTile();
		if (!any || !HERBIBOAR_NAME.equals(n.getName()))
		{
			return null;
		}

		Color color = config.herbiboarColor();
		return HighlightedNpc.builder()
			.npc(n)
			.highlightColor(color)
			.fillColor(ColorUtil.colorWithAlpha(color, color.getAlpha() / 12))
			.outline(config.highlightHerbiOutline())
			.hull(config.highlightHerbiHull())
			.tile(config.highlightHerbiTile())
			.build();
	};
}
