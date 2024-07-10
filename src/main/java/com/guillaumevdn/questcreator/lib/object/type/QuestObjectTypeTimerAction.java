package com.guillaumevdn.questcreator.lib.object.type;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public abstract class QuestObjectTypeTimerAction extends QuestObjectTypeTimer {

	public QuestObjectTypeTimerAction(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, ProgressionThread progressionThread) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, AllowWaitAfterMatchFail.YES, progressionThread);
	}

	public QuestObjectTypeTimerAction(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, ProgressionThread progressionThread, long ticksModulo) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, AllowWaitAfterMatchFail.YES, progressionThread,
				ticksModulo);
	}

	// ----- goals
	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		return new ObjectProgression(1d);
	}

	@Override
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		return true;
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		performInstantEffects(object, call.getQuest().getModel(), call.getQuest(), call, playersOnline);
		progression.completeDefault();
	}

	@Override
	public abstract void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players);

}
