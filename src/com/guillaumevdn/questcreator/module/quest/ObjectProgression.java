package com.guillaumevdn.questcreator.module.quest;

import java.util.UUID;

import com.guillaumevdn.questcreator.QuestCreator;

/**
 * Represents a quest object progression
 */
public class ObjectProgression {

	// base
	private UUID questUUID;
	private double current, goal;
	private transient Quest quest;

	public ObjectProgression(Quest quest) {
		this(quest, 0D, 1D);
	}

	public ObjectProgression(Quest quest, double current, double goal) {
		this.questUUID = (this.quest = quest).getUniqueId();
		this.current = current;
		this.goal = goal;
	}

	public ObjectProgression(UUID questUUID, double current, double goal) {
		this.questUUID = questUUID;
		this.current = current;
		this.goal = goal;
	}

	// get
	public UUID getQuestUUID() {
		return questUUID;
	}

	public Quest getQuest() {
		if (quest == null) {
			this.quest = QuestCreator.inst().getData().getQuests().getElement(questUUID);
		}
		return quest;
	}

	public double getCurrent() {
		return current;
	}

	public double getGoal() {
		return goal;
	}

	public void setGoal(double goal) {
		this.goal = goal;
		getQuest().mustSave();
	}

	public boolean isComplete() {
		return current >= goal;
	}

	// methods
	public void setCurrent(double current) {
		this.current = current;
		getQuest().mustSave();
	}

	public void alterCurrent(double delta) {
		current += delta;
		getQuest().mustSave();
	}

	public double calculatePercentage() {
		return current < 0D ? (isComplete() ? 100D : 0D) : (current / goal * 100D);
	}

	@Override
	public String toString() {
		return current + "/" + goal;
	}

}
