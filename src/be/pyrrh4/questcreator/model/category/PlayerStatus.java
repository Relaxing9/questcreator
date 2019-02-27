package be.pyrrh4.questcreator.model.category;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import be.pyrrh4.questcreator.model.Model;

public class PlayerStatus {

	// bases
	private Map<Model, Long> inCooldown = new HashMap<Model, Long>();
	private List<Model> inProgress = new ArrayList<Model>(), completed = new ArrayList<Model>(), available = new ArrayList<Model>(), unavailable = new ArrayList<Model>();

	public PlayerStatus() {
	}

	// get
	public List<Model> getInProgress() {
		return inProgress;
	}

	public Map<Model, Long> getInCooldown() {
		return inCooldown;
	}

	public List<Model> getAvailable() {
		return available;
	}
	
	public List<Model> getCompleted() {
		return completed;
	}
	
	public List<Model> getUnavailable() {
		return unavailable;
	}

	public int getTotalSize() {
		return inProgress.size() + inCooldown.size() + available.size();
	}

}
