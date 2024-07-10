package com.guillaumevdn.questcreator.lib.object.type.special;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ConditionsCheckResult;
import com.guillaumevdn.questcreator.lib.element.container.ElementConditionsSwitchElement;
import com.guillaumevdn.questcreator.lib.element.list.ElementConditionsSwitchElementList;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalDefault;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeConditionsSwitch extends QuestObjectTypeTimerGoalDefault {

	public TypeConditionsSwitch(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.NO, AllowProgressConditions.NO,
				AllowWaitAfterMatchFail.NO, ProgressionThread.ASYNC);
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementConditionsSwitchElementList(object, "cases", Need.required(), TextEditorQC.descriptionObjectTypeConditionsSwitchCases));
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		return players.size() == playersOnline.size();
	}

	private RWWeakHashMap<ObjectProgression, Goto> matchingGotos = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this avoids the need of re-checking
																								// conditions when getting custom goto

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		ElementConditionsSwitchElementList cases = object.getElementAs("cases");
		for (ElementConditionsSwitchElement elem : cases.values()) {
			ConditionsCheckResult result = elem.getConditions().match(playersOnline, call.getQuest(), call, true);
			if (result.isValid()) {
				Goto goto_ = elem.getGoto().parse(call).orNull();
				if (goto_ != null) {
					elem.getConditions().takeIfNeededAndSupported(playersOnline, call.getQuest(), call);
					matchingGotos.put(progression, goto_);
					break;
				}
			} else {
				result.getErrors().forEach(text -> text.send(playersOnline));
			}
		}
		progression.completeDefault();
	}

	@Override
	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		return matchingGotos.get(progression);
	}

}
