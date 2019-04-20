package com.guillaumevdn.questcreator.integration.citizens;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;

public class NpcData {

	// base
	private int id;
	private transient NPC npc = null;
	private transient List<NpcCustomGoal> goals = new ArrayList<NpcCustomGoal>();

	public NpcData(int id) {
		this.id = id;
	}

	// get
	/**
	 * @return the Citizens NPC id
	 */
	public int getId() {
		return id;
	}

	/**
	 * @return the Citizens NPC
	 */
	public NPC getNpc() {
		if (npc == null) {
			this.npc = CitizensAPI.getNPCRegistry().getById(id);
		}
		return npc;
	}

	/**
	 * @eturn true if the Citizens NPC is spawned
	 */
	public boolean isNpcSpawned() {
		NPC npc = getNpc();
		return npc != null && npc.isSpawned();
	}

	/**
	 * @return the last known location of the NPC, or null if it was never spawned
	 */
	public Location getLocation() {
		NPC npc = getNpc();
		if (npc != null) {
			return npc.isSpawned() ? npc.getEntity().getLocation() : npc.getStoredLocation();
		}
		return null;
	}

	public List<NpcCustomGoal> getGoals() {
		return goals;
	}

	// methods
	public void addGoal(NpcCustomGoal goal) {
		goals.add(goal);
	}
	
	@Override
	public String toString() {
		return "NPC " + id;
	}

}
