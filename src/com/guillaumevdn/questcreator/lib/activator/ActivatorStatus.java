package com.guillaumevdn.questcreator.lib.activator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class ActivatorStatus {

	private List<Pair<ElementModel, QuestStatus>> models = new ArrayList<>();
	private List<Quest> progressQuests = new ArrayList<>();

	// ----- get
	public List<Pair<ElementModel, QuestStatus>> getModels() {
		return models;
	}

	public List<Quest> getProgressQuests() {
		return progressQuests;
	}

	public int countStatus(QuestStatus status) {
		return (int) models.stream().filter(pair -> pair.getB().equals(status)).count();
	}

	public List<ElementModel> getModelsWithStatus(QuestStatus status) {
		return models.stream().filter(pair -> pair.getB().equals(status)).map(pair -> pair.getA()).collect(Collectors.toList());
	}

	// ----- set
	public void add(ElementModel model, QuestStatus status) {
		models.add(Pair.of(model, status));
	}

}
