package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeTime;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimer;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSneak extends QuestObjectTypeTimer implements ObjectTypeTime {

	public TypePlayerSneak(String id) {
		super(id, CommonMats.DIAMOND_BOOTS, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC, 1L);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addDuration("goal", Need.required(), 5, TimeUnit.SECOND, TextEditorQC.descriptionObjectTypePlayerSneakGoal);
		object.addDuration("initial_progression", Need.optional(), 0, TimeUnit.SECOND, TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		Long goal = object.directParseOrNull("goal", quest);
		Long initialProgression = object.directParseOrNull("initial_progression", quest);
		return new ObjectProgression(initialProgression == null ? 0L : (double) ((initialProgression / 50L)), goal == null ? 1L : (double) ((goal / 50L)));
	}

	@Override
	public long getRemainingTimeTicks(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline) {
		return (long) (progression.getB() - progression.getA());
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		// not everybody's here
		if (players.size() != playersOnline.size()) {
			return false;
		}
		// not all sneaking
		if (!playersOnline.stream().allMatch(player -> player.isSneaking())) {
			return false;
		}
		// good
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		progression.alterDefault((double) call.getElapsedTicks());
	}

}
