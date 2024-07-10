package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketFillEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.entity.BucketType;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypePlayerBucketFill extends QuestObjectTypeEventGoalCustom<PlayerBucketFillEvent> {

	public TypePlayerBucketFill(String id) {
		super(id, CommonMats.RED_BED, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_BUCKET_FILL);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBucketType("bucket_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBucketFillBucketType);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerBucketFillEvent event,
			Player eventPlayer) {
		BucketType eventType = event.getItemStack().getType().toString().contains("MILK") ? BucketType.MILK : BucketType.fromBlock(event.getBlock());
		BucketType bucketType = object.directParseOrNull("bucket_type", call);
		if (bucketType != null && !bucketType.equals(eventType)) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected bucket type " + bucketType + " but found " + eventType);
			return false;
		}
		return true;
	}

	// ----- match
	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerBucketFillEvent event, Player eventPlayer) {
		return event.getBlock() != null ? event.getBlock().getLocation() : super.findLocationToMatch(object, call, event, eventPlayer);
	}

}
