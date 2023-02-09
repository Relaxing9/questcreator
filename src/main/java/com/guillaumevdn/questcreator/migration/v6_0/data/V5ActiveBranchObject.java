package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class V5ActiveBranchObject implements Cloneable {

	public String objectId;
	public List<String> objectsIds;

	public int waitingTime = -1;
	public int timeLimit = -1;
	public boolean hideChat = false;

	public Map<String, String> objectProgression = new HashMap<>();
	public Map<String, String> randomOnlyForRolePlayer = new HashMap<>();

}
