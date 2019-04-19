package com.guillaumevdn.questcreator.data;

import java.util.HashMap;
import java.util.Map;

import com.guillaumevdn.questcreator.module.pool.timeframe.Period;

public class PoolDataFrame {

	// base
	private String frameId;
	private Period lastPeriod;
	private Map<String, Integer> tokens = new HashMap<String, Integer>();

	public PoolDataFrame(String frameId, Period lastPeriod) {
		this.frameId = frameId;
		this.lastPeriod = lastPeriod;
	}

	// get
	public String getFrameId() {
		return frameId;
	}

	public Period getLastPeriod() {
		return lastPeriod;
	}

	public Map<String, Integer> getTokens() {
		return tokens;
	}

	public int getTokens(String modelId) {
		Integer amount = tokens.get(modelId);
		return amount != null ? amount : 0;
	}

	// set
	public void setLastPeriod(Period lastPeriod) {
		this.lastPeriod = lastPeriod;
	}

	public void setTokens(String modelId, int amount) {
		tokens.put(modelId, amount);
	}

}
