package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.model.Branch;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.QuestHistoryElement;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPModel;

// TODO : add amount here maybe ?
public class ConditionQuestWentthroughObject extends Condition {

	// base
	private PPModel quest = addComponent(new PPModel("quest", this, null, true, 9, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
	private PPString branch = addComponent(new PPString("branch", this, null, true, 10, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE.getLines()));
	private PPString object = addComponent(new PPString("object", this, null, true, 11, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE.getLines()));
	private PPBoolean checkLastCompletionOnly = addComponent(new PPBoolean("check_last_completion_only", this, "false", false, 12, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE.getLines()));

	public ConditionQuestWentthroughObject(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.QUEST_WENTTHROUGH_OBJECT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}
	
	// get
	public PPModel getQuest() {
		return quest;
	}
	
	public Model getQuest(Player parser) {
		return quest.getParsedValue(parser);
	}
	
	public PPString getBranch() {
		return branch;
	}
	
	public String getBranch(Player parser) {
		return branch.getParsedValue(parser);
	}
	
	public PPString getObject() {
		return object;
	}
	
	public String getObject(Player parser) {
		return object.getParsedValue(parser);
	}
	
	public PPBoolean getCheckLastCompletionOnly() {
		return checkLastCompletionOnly;
	}
	
	public Boolean getCheckLastCompletionOnly(Player parser) {
		return checkLastCompletionOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest q) {
		// get
		Model quest = getQuest(parser);
		if (quest == null) return false;
		String branchId = getBranch(parser);
		Branch branch = branchId != null ? quest.getBranch(branchId) : null;
		if (branch == null) return false;
		String objectId = getObject(parser);
		QObject object = objectId != null ?branch.getObject(objectId) : null;
		if (object == null) return false;
		Boolean lastOnly = getCheckLastCompletionOnly(parser);
		if (lastOnly == null) return false;
		// check
		return has(parser, quest, branch, object, lastOnly);
	}

	public static boolean has(Player player, Model model, Branch branch, QObject object, boolean lastCompletionOnly) {
		// active quest
		Quest activeQuest = QuestCreator.inst().getData().getQuests().getElement(new UserInfo(player), model.getId());
		if (activeQuest != null) {
			for (FollowedObjectData followed : activeQuest.getFollowedPath()) {
				if (followed.equals(branch.getId(), object.getId())) {
					return true;
				}
			}
		}

		// completed quests
		QCUser user = QCUser.get(player);
		for (QuestHistoryElement completedQuest : user.getQuestHistory(model.getId())) {
			for (FollowedObjectData followed : completedQuest.getFollowedPath()) {
				if (followed.equals(branch.getId(), object.getId())) {
					return true;
				}
			}
			if (lastCompletionOnly) {
				return false;
			}
		}

		// hasn't
		return false;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
