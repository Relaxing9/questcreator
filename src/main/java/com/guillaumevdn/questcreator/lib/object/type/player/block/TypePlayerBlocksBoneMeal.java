package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.List;

import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStateInteractEvent;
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
public class TypePlayerBlocksBoneMeal extends AbstractTypePlayerBlocks<BlockStateInteractEvent> {

	public TypePlayerBlocksBoneMeal(String id) {
		super(id, CommonMats.WHEAT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_INTERACT, "getBlock");
	}

	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksStripAllowPlayerBlocksErrorMessage);
	}

	private static final List<String> ACCEPTED_CONTAINS = CollectionUtils.asList("POTATOES", "CARROTS", "WHEAT", "BEETROOTS", "PUMPKIN_STEM", "MELON_STEM",
			"COCOA", "SWEET_BERRY_BUSH"/* , "GRASS_BLOCK" if someone asks I'll have to store previous state of block above in event */);

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStateInteractEvent event,
			Player eventPlayer) {

		final Mat itemMat = Mat.fromItem(event.getItemInHand()).orElse(null);
		if (itemMat == null || !itemMat.getData().getDataName().toUpperCase().equals("BONE_MEAL")) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found item " + itemMat + " isn't bone meal");
			return false;
		}

		final Mat blockMat = Mat.fromBlock(event.getBlock()).orElse(null);
		final String matStr = blockMat == null ? null : blockMat.getData().getDataName().toUpperCase();

		if (matStr == null || !ACCEPTED_CONTAINS.stream().anyMatch(contains -> matStr.contains(contains))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found block " + blockMat + " isn't a target");
			return false;
		}

		final Ageable ageable = ObjectUtils.castOrNull(event.getBlock().getBlockData(), Ageable.class);
		if (ageable != null) {
			if (ageable.getAge() >= ageable.getMaximumAge()) {
				WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found block " + blockMat + " is of maximum age " + ageable.getAge());
				return false;
			}
		} /*
			 * else if (matStr.equals("GRASS_BLOCK") &&
			 * !Mat.fromBlock(event.getBlock().getBlock().getRelative(BlockFace.UP)).orAir().isAir()) {
			 * WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> found block " + blockMat +
			 * " above grass isn't air"); return false; }
			 */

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
