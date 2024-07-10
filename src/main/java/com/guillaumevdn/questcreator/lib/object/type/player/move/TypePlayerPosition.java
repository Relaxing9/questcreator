package com.guillaumevdn.questcreator.lib.object.type.player.move;

import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.ElementPosition;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.ObjectTypeDistance;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerGoalDefault;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerPosition extends QuestObjectTypeTimerGoalDefault implements ObjectTypeDistance {

	public TypePlayerPosition(String id) {
		super(id, CommonMats.MINECART, PositionNeed.REQUIRED, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC, ConfigQC.questTimerAsyncTaskTicks);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("display_distance", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerPositionMatchDisplayDistance);
	}

	@Override
	public double getRemainingDistance(Quest quest, Branch branch, ElementQuestObject object, RWDoublePair progression, List<UUID> players,
			List<Player> playersOnline) {
		if (players.size() != playersOnline.size()) {
			WorkerQC.inst().logSpam(quest, null, null, () -> ">>>> not everyone is online");
			return -1d;
		}
		Position position = object.getElementAs("position", ElementPosition.class).parse(quest).orNull();
		if (position == null) {
			WorkerQC.inst().logSpam(quest, null, null, () -> ">>>> no matching position found");
			return -1d;
		}
		double distance = 0d;
		for (Player player : playersOnline) {
			if (!position.match(player)) {
				Location closest = position.findClosestTo(player);
				if (closest == null || !closest.getWorld().equals(player.getWorld())) {
					WorkerQC.inst().logSpam(quest, null, null, () -> ">>>> one of the players isn't in the same world");
					return -1;
				}
				distance += closest.distance(player.getLocation());
			}
		}
		return distance;
	}

	@Override
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		return !object.directParseOrElse("display_distance", replacer, true);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, List<UUID> players,
			List<Player> playersOnline) {
		// not everyone is there (we need everyone to validate objectives)
		if (players.size() != playersOnline.size()) {
			return false;
		}
		// invalid position
		Position position = object.getElementAs("position", ElementPosition.class).parse(call).orNull();
		if (position == null) {
			return false;
		}
		// check position
		for (Player player : playersOnline) {
			if (!position.match(player)) {
				return false;
			}
		}
		// good
		return true;
	}

}
