package com.guillaumevdn.questcreator.data;

import java.util.HashMap;
import java.util.Map;

public class PoolData {

	// base
	private String poolId;
	private Map<String, PoolDataFrame> frames = new HashMap<String, PoolDataFrame>();// LOWER-CASE KEY

	public PoolData(String poolId) {
		this.poolId = poolId;
	}

	// get
	public String getPoolId() {
		return poolId;
	}

	public Map<String, PoolDataFrame> getFrames() {
		return frames;
	}	

	public PoolDataFrame getFrame(String frameId) {
		return frameId != null ? frames.get(frameId.toLowerCase()) : null;
	}

	// set
	public void setFrame(String frameId, PoolDataFrame frame) {
		if (frameId == null) return;
		frames.put(frameId.toLowerCase(), frame);
	}

}
