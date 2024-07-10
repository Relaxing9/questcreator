package com.guillaumevdn.questcreator.lib.object.type.player.block;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.blockstate.PlayerBlockStateIgniteEvent;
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
public class TypePlayerBlocksIgnite extends AbstractTypePlayerBlocks<PlayerBlockStateIgniteEvent> {

	public TypePlayerBlocksIgnite(String id) {
		super(id, CommonMats.NETHERRACK, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_IGNITE, "getOnFire");
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksIgniteAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksIgniteAllowPlayerBlocksErrorMessage);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerBlockStateIgniteEvent event,
			Player eventPlayer) {
		if (!super.match(object, call, progression, event, eventPlayer)) {
			return false;
		}
		if (!object.directParseOrElse("allow_player_blocks", call, false) && WorkerQC.inst().wasIgnitedByPlayer(event.getOnFire())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> block was already ignited by player");
			object.directParseAndIfPresentDo("allow_player_blocks_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		return true;
	}

}
