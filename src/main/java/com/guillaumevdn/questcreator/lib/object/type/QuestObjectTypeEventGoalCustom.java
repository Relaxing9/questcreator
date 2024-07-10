package com.guillaumevdn.questcreator.lib.object.type;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public abstract class QuestObjectTypeEventGoalCustom<T extends Event> extends QuestObjectTypeEvent<T> {

	public QuestObjectTypeEventGoalCustom(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, QuestObjectEvent<T> event) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, event);
	}

	// ----- elements/goals/progression
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.addDouble("goal", Need.optional(minValueGenericGoal()), minValueGenericGoal(), Double.MAX_VALUE, TextEditorQC.descriptionObjectTypeGenericGoal);
		object.addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	protected double minValueGenericGoal() {
		return 1d;
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		return new ObjectProgression(object.directParseOrElse("initial_progression", quest, 0d), object.directParseOrElse("goal", quest, 1d));
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event,
			Player eventPlayer) {
		progression.alterDefault(1d);
	}

}
