package com.guillaumevdn.questcreator.migration.v6_0.data;

import java.util.List;
import java.util.Map;

public class V5QCUser {

	public List<String> questHistory;
	public Map<String, String> variables;
	public boolean journalToggle = false, scoreboardToggle = true, actionbarToggle = true, bossbarToggle = true;
	public Map<String, V5PoolData> poolData;

}
