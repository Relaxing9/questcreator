package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.util.Map;

import org.bukkit.Location;

public class V5SavedCheckpoint {

	public String checkpointBranchId, checkpointObjectId;
	public Map<String, Location> savedLocations;
	public Location savedSpecificLocation;
	public Map<String, V5ActiveBranch> savedBranches;
	public Map<String, Map<String, V5ActiveBranch>> savedIndividualBranches;

}
