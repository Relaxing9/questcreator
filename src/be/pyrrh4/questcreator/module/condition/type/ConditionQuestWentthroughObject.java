package be.pyrrh4.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.condition.Condition;
import be.pyrrh4.questcreator.module.condition.ConditionType;
import be.pyrrh4.questcreator.module.model.Branch;
import be.pyrrh4.questcreator.module.model.Model;
import be.pyrrh4.questcreator.module.object.QObject;
import be.pyrrh4.questcreator.util.FollowedObjectData;
import be.pyrrh4.questcreator.util.QuestHistoryElement;
import be.pyrrh4.questcreator.util.parseable.primitive.PPModel;

// TODO : add amount here maybe ?
public class ConditionQuestWentthroughObject extends Condition {

	// base
	private PPModel quest = addComponent(new PPModel("quest", this, null, true, 9, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MODELLORE.getLines()));
	private PPString branch = addComponent(new PPString("branch", this, null, true, 10, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BRANCHLORE.getLines()));
	private PPString object = addComponent(new PPString("object", this, null, true, 11, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OBJECTLORE.getLines()));
	private PPBoolean checkLastCompletionOnly = addComponent(new PPBoolean("check_last_completion_only", this, "false", false, 12, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLASTCOMPLETIONONLYLORE.getLines()));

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
	public boolean isValid(Player player, Player parser) {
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
	public void take(Player player, Player parser) {
	}

}
