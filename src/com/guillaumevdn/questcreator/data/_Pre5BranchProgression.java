package com.guillaumevdn.questcreator.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.guillaumevdn.questcreator.module.ForbiddenActionType;

public class _Pre5BranchProgression {

	public UUID questUUID;
	public String branchId;
	public String currentObjectId;
	public Map<String, ObjectProgression> objectProgression = new HashMap<String, ObjectProgression>();
	public List<ForbiddenActionType> currentForbidden = new ArrayList<ForbiddenActionType>();
	public long waitingTimeEnd = 0L;
	public String latestCheckpointId = null;
	public boolean ended = false;

}
