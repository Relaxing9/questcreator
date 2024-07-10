package com.guillaumevdn.questcreator.lib.object.type.player.block;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStatePlaceEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerBlockFarm extends QuestObjectTypeEventGoalCustom<BlockStatePlaceEvent> {

	public TypePlayerBlockFarm(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_PLACE);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStatePlaceEvent event,
			Player eventPlayer) {
		if (!event.getBlock().getType().name().equals(Version.ATLEAST_1_13 ? "FARMLAND" : "SOIL")) {
			return false;
		}
		Mat mat = Mat.fromItem(eventPlayer.getItemInHand()).orElse(null);
		if (mat == null || !mat.getData().getDataName().toUpperCase().contains("_HOE")) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found item " + mat + " isn't a hoe");
			return false;
		}
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, BlockStatePlaceEvent event, Player eventPlayer) {
		return event.getBlock().getLocation();
	}

}
