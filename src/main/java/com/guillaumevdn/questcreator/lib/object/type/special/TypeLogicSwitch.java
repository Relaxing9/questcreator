package com.guillaumevdn.questcreator.lib.object.type.special;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementLogicSwitchElement;
import com.guillaumevdn.questcreator.lib.element.list.ElementLogicSwitchElementList;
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
public class TypeLogicSwitch extends QuestObjectTypeTimerGoalDefault {

	public TypeLogicSwitch(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.NO, AllowProgressConditions.NO,
				AllowWaitAfterMatchFail.NO, ProgressionThread.ASYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementLogicSwitchElementList(object, "cases", Need.required(), TextEditorQC.descriptionObjectTypeLogicSwitchCases));
	}

	// ----- call
	@Override
	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		ElementLogicSwitchElementList cases = object.getElementAs("cases");
		for (ElementLogicSwitchElement elem : cases.values()) {
			String logic = elem.getLogic().parse(call).orNull();
			if (logic != null && LogicUtils.match(logic, call.cloneReplacer().formatNumbers(false), null)) {
				Goto goto_ = elem.getGoto().parse(call).orNull();
				if (goto_ != null) {
					return goto_;
				}
			}
		}
		return null;
	}

}
