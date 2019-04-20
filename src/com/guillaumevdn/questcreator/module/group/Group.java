package com.guillaumevdn.questcreator.module.group;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.model.RegModel;
import com.guillaumevdn.questcreator.quest.QuestManager.CheckContext;
import com.guillaumevdn.questcreator.quest.QuestManager.StartStatus;

public class Group extends ContainerParseable {

	// base
	private PPInteger maxConcurrent = addComponent(new PPInteger("max_concurrent", this, "1", -1, Integer.MAX_VALUE, false, 0, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_MAXCONCURRENTLORE.getLines()));
	private PPBoolean executionOrder = addComponent(new PPBoolean("execution_order", this, "true", false, 1, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_EXECUTIONORDERLORE.getLines()));
	private PPString gui = addComponent(new PPString("gui", this, null, false, 2, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_QUESTGROUP_GUILORE.getLines()));

	public Group(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest group", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getMaxConcurrent() {
		return maxConcurrent;
	}

	public Integer getMaxConcurrent(Player parser) {
		return maxConcurrent.getParsedValue(parser);
	}

	public PPBoolean getExecutionOrder() {
		return executionOrder;
	}

	public Boolean getExecutionOrder(Player parser) {
		return executionOrder.getParsedValue(parser);
	}

	public PPString getGui() {
		return gui;
	}

	public String getGui(Player parser) {
		return gui.getParsedValue(parser);
	}

	public List<String> getQuests(Player parser) {
		List<String> quests = new ArrayList<String>();
		for (RegModel model : QuestCreator.inst().getModuleManager().getModelRegistrationSorted()) {
			if (getId().equals(model.getGroup(parser))) {
				quests.add(model.getId().toLowerCase());
			}
		}
		QuestCreator.inst().getModuleManager().sortModelsIdsByRegistrationOrder(quests);
		return quests;
	}

	public PlayerStatus getStatus(Player player, StartCause startCause) {
		List<Model> available = new ArrayList<Model>();
		List<Quest> progress = new ArrayList<Quest>();
		Map<Model, Long> cooldown = new HashMap<Model, Long>();
		List<Model> completed = new ArrayList<Model>();
		List<Model> unavailable = new ArrayList<Model>();
		QCUser user = QCUser.get(player);
		List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
		// check all quests
		for (String modelId : getQuests(player)) {
			RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(modelId);
			if (reg.getActivators(player).contains(this.getId())) {
				// get model
				Model model = QuestCreator.inst().getModuleManager().getModel(reg.getId());
				if (model == null) continue;
				// in progress
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user.getInfo(), model.getId());
				if (quest != null) {
					progress.add(quest);
				} else {
					// completed
					int max = model.getMaxCompletions(player);
					if (max > 0 && user.getQuestHistorySize(model.getId()) >= max) {
						completed.add(model);
					}
					// cooldown
					else if (!user.isCooldownOver(model.getId())) {
						cooldown.put(model, user.getRemainingCooldown(model.getId()));
					} else {
						// unavailable (group)
						List<String> groupQuests = this.getQuests(player);
						// max concurrent reached
						int curr = 0;
						for (Quest qu : userQuests) {
							if (groupQuests.contains(qu.getModel().getId())) {
								++curr;
							}
						}
						int maxConcurrent = this.getMaxConcurrent(player);
						if (maxConcurrent > 0 && curr > maxConcurrent) {
							unavailable.add(model);
							continue;
						}
						// previous quest not done
						if (this.getExecutionOrder(player)) {
							int index = groupQuests.indexOf(model.getId());
							if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
								continue;
							}
						}
						// unavailable (preconditions)
						StartStatus result = QuestCreator.inst().getQuestManager().checkPreconditions(model, player, null, CheckContext.STATUS, false, startCause);
						if (!result.isValid()) {
							unavailable.add(model);
						}
						// available
						else {
							available.add(model);
						}
					}
				}
			}
		}
		// return
		return new PlayerStatus(available, progress, cooldown, completed, unavailable);
	}

	// clone
	protected Group() {
	}

	@Override
	public Group clone() {
		return (Group) super.clone();
	}

}
