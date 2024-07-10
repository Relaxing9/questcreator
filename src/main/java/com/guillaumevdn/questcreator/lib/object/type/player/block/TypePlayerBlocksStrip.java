package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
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
public class TypePlayerBlocksStrip extends AbstractTypePlayerBlocks<BlockStatePlaceEvent> {

	public TypePlayerBlocksStrip(String id) {
		super(id, CommonMats.OAK_LOG, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_PLACE, "getBlock");
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocksErrorMessage);
	}

	// ----- call
	private static final List<String> ACCEPTED_CONTAINS = CollectionUtils.asList("WOOD", "LOG", "STEM", "PUMPKIN");

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStatePlaceEvent event,
			Player eventPlayer) {

		Mat blockMat = Mat.fromBlock(event.getBlock()).orElse(null);
		String matStr = blockMat == null ? null : blockMat.getData().getDataName().toUpperCase();
		if (matStr == null || !(matStr.contains("STRIPPED") || matStr.contains("CARVED"))
				|| !ACCEPTED_CONTAINS.stream().anyMatch(contains -> matStr.contains(contains))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found block " + blockMat + " isn't stripped wood/log/pumpkin");
			return false;
		}

		Mat itemMat = Mat.fromItem(event.getItemInHand()).orElse(null);
		if (itemMat == null || (matStr.contains("CARVED") ? !itemMat.getData().getDataName().toUpperCase().equals("SHEARS")
				: !itemMat.getData().getDataName().toUpperCase().contains("_AXE"))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found item " + itemMat + " isn't an axe");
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
