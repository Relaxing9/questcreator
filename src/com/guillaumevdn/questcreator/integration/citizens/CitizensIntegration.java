package com.guillaumevdn.questcreator.integration.citizens;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.Utils;
import net.citizensnpcs.api.ai.Goal;
import net.citizensnpcs.api.npc.NPC;

public class CitizensIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_CITIZENS_NPC_INTERACT;
	public QObjectType OBJECT_PLAYER_CITIZENS_NPC_KILL;
	public QObjectType OBJECT_SERVER_CITIZENS_NPC_DISPLAY_CHANGE;
	public QObjectType OBJECT_SERVER_CITIZENS_NPC_MOVE;
	private Map<Integer, NpcData> knownNpcs = new HashMap<Integer, NpcData>();

	public CitizensIntegration(String pluginName) {
		super(pluginName);
	}

	// get
	/**
	 * @return a map of known NPCs
	 */
	public Map<Integer, NpcData> getKnownNpcs() {
		return knownNpcs;
	}

	/**
	 * @param npc the Citizens NPC
	 * @return NPC data for the specified NPC, or null if none in cache
	 */
	public NpcData getNpc(NPC npc) {
		return npc == null ? null : getNpc(npc.getId());
	}

	/**
	 * @param id the Citizens NPC id
	 * @return NPC data for the specified NPC
	 */
	public NpcData getNpc(int id) {
		initializeNpc(id);
		return knownNpcs.get(id);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// object types
		this.OBJECT_PLAYER_CITIZENS_NPC_INTERACT = QObjectType.registerType("PLAYER_CITIZENS_NPC_INTERACT", ObjectCitizensPlayerNpcInteract.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Citizens");
		this.OBJECT_PLAYER_CITIZENS_NPC_KILL = QObjectType.registerType("PLAYER_CITIZENS_NPC_KILL", ObjectCitizensPlayerNpcKill.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Citizens");
		this.OBJECT_SERVER_CITIZENS_NPC_DISPLAY_CHANGE = QObjectType.registerType("SERVER_CITIZENS_NPC_DISPLAY_CHANGE", ObjectCitizensServerNpcDisplayChange.class, Category.SERVER, CPLocation.Need.USELESS, "Citizens");
		this.OBJECT_SERVER_CITIZENS_NPC_MOVE = QObjectType.registerType("SERVER_CITIZENS_NPC_MOVE", ObjectCitizensServerNpcMove.class, Category.SERVER, CPLocation.Need.REQUIRED, "Citizens");
		// events
		Bukkit.getPluginManager().registerEvents(listeners = new EventsCitizens(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationCitizens(this);
	}

	@Override
	public void disable() {
		// clear NPC goals (will be reinitialized)
		for (NpcData npc : knownNpcs.values()) {
			npc.getGoals().clear();
		}
		// object types
		this.OBJECT_PLAYER_CITIZENS_NPC_INTERACT = OBJECT_PLAYER_CITIZENS_NPC_INTERACT.unregister();
		this.OBJECT_PLAYER_CITIZENS_NPC_KILL = OBJECT_PLAYER_CITIZENS_NPC_KILL.unregister();
		this.OBJECT_SERVER_CITIZENS_NPC_DISPLAY_CHANGE = OBJECT_SERVER_CITIZENS_NPC_DISPLAY_CHANGE.unregister();
		this.OBJECT_SERVER_CITIZENS_NPC_MOVE = OBJECT_SERVER_CITIZENS_NPC_MOVE.unregister();
		// unregister events
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationCitizens(null);
	}

	/**
	 * @param id the Citizens NPC id
	 * @return true if the NPC was initialized in cache
	 */
	public boolean initializeNpc(int id) {
		if (!knownNpcs.containsKey(id)) {
			knownNpcs.put(id, new NpcData(id));
			return true;
		}
		return false;
	}

	// goals
	public void cleanupNpcGoals(boolean force) {
		for (NpcData npc : knownNpcs.values()) {
			for (NpcCustomGoal goal : Utils.asList(npc.getGoals())) {
				if (force) {
					goal.forceOver();
				}
				if (goal.isOver()) {
					npc.getNpc().getDefaultGoalController().removeGoal((Goal) goal);
					if (goal instanceof NpcCustomMoveToGoal) {
						npc.getNpc().getNavigator().cancelNavigation();
					}
					npc.getGoals().remove(goal);
				}
			}
		}
	}

}
