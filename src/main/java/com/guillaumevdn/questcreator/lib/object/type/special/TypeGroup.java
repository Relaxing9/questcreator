package com.guillaumevdn.questcreator.lib.object.type.special;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectRelativeReferenceList;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalDefault;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeGroup extends QuestObjectTypeTimerGoalDefault implements QuestObjectTypeDelegate {

	public TypeGroup(String id) {
		super(id, CommonMats.ENDER_CHEST, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.NO, AllowProgressConditions.NO,
				AllowWaitAfterMatchFail.NO, ProgressionThread.ASYNC, Long.MAX_VALUE);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementQuestObjectRelativeReferenceList(object, (ElementQuestObjectList) object.getParent(), "objects", Need.required(),
				TextEditorQC.descriptionObjectTypeGroupObjects));
		object.addBoolean("ordered_objects", Need.optional(false), TextEditorQC.descriptionObjectTypeGroupOrderedObjects);
		object.addInteger("required_objects", Need.optional(999), 1, TextEditorQC.descriptionObjectTypeGroupRequiredObjects);
	}

	// ----- match
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		if (ObjectUtils.instanceOf(call.getQuest(), FunctionalQuest.class)) {
			QuestCreator.inst().getMainLogger()
					.error("object of type " + getId() + " isn't allowed in functional quests but it's present in model " + call.getQuest().getModelId());
			progression.completeDefault();
			return false;
		}
		return true;
	}

	// ----- delegates
	@Override
	public List<ElementQuestObject> parseDelegates(ElementQuestObject object, Replacer replacer) {
		return object.getElementAs("objects", ElementQuestObjectRelativeReferenceList.class).parse(replacer).orEmptyList().stream()
				.map(obj -> obj.getActualValue()).collect(Collectors.toList());
	}

	@Override
	public Optional<Boolean> parseOrderedDelegates(ElementQuestObject object, Replacer replacer) {
		return object.getElementAs("ordered_objects", ElementBoolean.class).parse(replacer);
	}

	@Override
	public Optional<Integer> parseRequiredDelegates(ElementQuestObject object, Replacer replacer) {
		return object.getElementAs("required_objects", ElementInteger.class).parse(replacer);
	}

}
