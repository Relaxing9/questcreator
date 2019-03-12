package be.pyrrh4.questcreator.module.activator;

import java.util.List;
import java.util.Map;

import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.model.Model;

public class PlayerStatus {

	// base
	private List<Model> available;
	private List<Quest> progress;
	private List<Model> completed;
	private List<Model> unavailable;
	private Map<Model, Long> cooldown;

	public PlayerStatus(List<Model> available, List<Quest> progress, Map<Model, Long> cooldown, List<Model> completed, List<Model> unavailable) {
		this.available = available;
		this.progress = progress;
		this.cooldown = cooldown;
		this.completed = completed;
		this.unavailable = unavailable;
	}

	// get
	public List<Model> getAvailable() {
		return available;
	}

	public List<Quest> getProgress() {
		return progress;
	}

	public Map<Model, Long> getCooldown() {
		return cooldown;
	}

	public List<Model> getCompleted() {
		return completed;
	}

	public List<Model> getUnavailable() {
		return unavailable;
	}

	public List<Model> getAll() {
		return Utils.asListMultiple(available, progress, cooldown.values(), completed, unavailable);
	}

}
