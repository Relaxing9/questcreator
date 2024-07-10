package com.guillaumevdn.questcreator.lib.object.type.special;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.ElementGotoList;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalDefault;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class TypeRandom extends QuestObjectTypeTimerGoalDefault {

	public TypeRandom(String id) {
		super(id, CommonMats.ENDER_CHEST, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.NO, AllowProgressConditions.NO,
				AllowWaitAfterMatchFail.NO, ProgressionThread.ASYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementGotoList(object, "gotos", Need.required(), TextEditorQC.descriptionObjectTypeRandomGotos));
		object.add(new ElementQuestEndTypeList(object, "avoid_repeat_end_types", Need.optional(CollectionUtils.asList(QuestEndType.SUCCESS)),
				TextEditorQC.descriptionObjectTypeRandomGotosAvoidRepeatEndTypes));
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

	// ----- methods
	@Override
	protected Goto getCustomGoto(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		Quest regularQuest = ObjectUtils.castOrNull(call.getQuest(), Quest.class);
		return object.directParseAndIfPresentMap("gotos", call, (List<Goto> gotos) -> {
			// select a goto that wasn't selected yet
			List<QuestEndType> avoidRepeatEndTypes = object.directParseOrElse("avoid_repeat_end_types", call, null);
			List<Goto> shuffled = CollectionUtils.asList(gotos); // obviously clone the list, you pepega, otherwise it takes the cached list and empties it
			Collections.shuffle(shuffled);
			WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> available goto's : " + shuffled);
			while (!shuffled.isEmpty()) {
				Goto goto_ = shuffled.remove(0);
				WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> checking " + goto_);
				// object, already done
				if (!avoidRepeatEndTypes.isEmpty() && goto_.getType().equals(GotoType.OBJECT)) {
					ElementQuestObject obj = regularQuest.getModelBranchObject(call.getBranch().getBranchId(), goto_.getValidArgument(0)).getActualValue();
					if (checkMadeObject(call.getReplacerData().getPlayer(), regularQuest.getModel(),
							regularQuest.getModelBranch(call.getBranch().getBranchId()), obj, avoidRepeatEndTypes)) {
						WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> -object, already done");
						continue;
					}
				}
				// branch, already done
				if (!avoidRepeatEndTypes.isEmpty() && goto_.getType().equals(GotoType.BRANCH)) {
					ElementBranch br = regularQuest.getModelBranch(goto_.getValidArgument(0));
					QuestObjectNode obj = br.getStartsAt().parse(call).orNull();
					if (obj != null
							&& checkMadeObject(call.getReplacerData().getPlayer(), regularQuest.getModel(), br, obj.getActualValue(), avoidRepeatEndTypes)) {
						WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> -branch, already done");
						continue;
					}
				}
				// this one is good
				WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> -valid");
				return goto_;
			}
			// no final goto, select one randomly even in those that were already selected
			Goto finalGoto = object.getGoto().parse(call).orNull();
			if (finalGoto == null || finalGoto.getType().equals(GotoType.NONE)) {
				WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> getting random in " + gotos);
				return CollectionUtils.random(gotos);
			}
			WorkerQC.inst().logSpam(regularQuest, null, null, () -> ">>>> final goto " + finalGoto);
			// final goto
			return finalGoto;
		}).orNull();
	}

	private static boolean checkMadeObject(Player leader, ElementModel model, ElementBranch branch, AbstractElementQuestObject object,
			List<QuestEndType> endTypes) {
		UserQC user = UserQC.cachedOrNull(leader);
		if (user == null) {
			return false;
		}
		AbstractQuest quest = user.getCachedActiveQuest(model.getId());
		if (quest != null && quest.getPath().contains(branch.getId(), object.getId(), null)) {
			return true;
		}
		List<QuestHistoryElement> elements = user.getQuestHistory().getElements(model.getId(), endTypes, -1L);
		for (QuestHistoryElement element : elements) {
			if (element.containsFollowedPath(branch.getId(), object.getId(), null)) {
				return true;
			}
		}
		return false;
	}

}
