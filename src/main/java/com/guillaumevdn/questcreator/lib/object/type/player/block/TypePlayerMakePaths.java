package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStatePlaceEvent;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMakePaths extends AbstractTypePlayerBlocks<BlockStatePlaceEvent> {

	private static final Mat MAT_DIRTH_PATH = Mat.firstFromIdOrDataName("DIRT_PATH").orElse(null); // 1.9+ so can't be in common mats

	public TypePlayerMakePaths(String id) {
		super(id, MAT_DIRTH_PATH, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_PLACE, "getBlock");
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocksErrorMessage);
	}

	private static final List<String> ACCEPTED_CONTAINS = CollectionUtils.asList("GRASS_BLOCK", "CORSE_DIRT", "PODZOL", "ROOTED_DIRT", "DIRT", "MYCELIUM");

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStatePlaceEvent event,
			Player eventPlayer) {

		final Mat newMat = Mat.fromBlock(event.getBlock()).orAir();
		if (!newMat.equals(MAT_DIRTH_PATH)) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found block " + newMat + " isn't a dirt path");
			return false;
		}

		final Mat oldMat = Mat.fromBlock(event.getReplacedBlock()).orElse(null);
		final String oldMatStr = oldMat == null ? null : oldMat.getData().getDataName().toUpperCase();
		if (oldMatStr == null || !ACCEPTED_CONTAINS.stream().anyMatch(contains -> oldMatStr.contains(contains))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found replaced block " + oldMat + " isn't a dirt path");
			return false;
		}

		final Mat itemMat = Mat.fromItem(event.getItemInHand()).orElse(null);
		if (itemMat == null || !itemMat.getData().getDataName().toUpperCase().contains("_SHOVEL")) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found item " + itemMat + " isn't a shovel");
			return false;
		}

		if (!super.match(object, call, progression, event, eventPlayer)) {
			return false;
		}

		if (!object.directParseOrElse("allow_player_blocks", call, false) && BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(event.getBlock())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> block was placed by player");
			object.directParseAndIfPresentDo("allow_player_blocks_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}

		return true;
	}

}
