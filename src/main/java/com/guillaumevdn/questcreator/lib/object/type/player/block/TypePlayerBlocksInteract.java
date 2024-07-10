package com.guillaumevdn.questcreator.lib.object.type.player.block;

import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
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
public class TypePlayerBlocksInteract extends AbstractTypePlayerBlocks<BlockStateInteractEvent> {

	public TypePlayerBlocksInteract(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().BLOCK_INTERACT, "getBlock");
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addPhysicalClickType("click_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksInteractClickType);
		object.addBoolean("allow_player_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksInteractAllowPlayerBlocks);
		object.addText("allow_player_blocks_error_message", Need.optional(),
				TextEditorQC.descriptionObjectTypePlayerBlocksInteractAllowPlayerBlocksErrorMessage);
		object.addBoolean("allow_same_blocks", Need.optional(true), TextEditorQC.descriptionObjectTypePlayerBlocksInteractAllowSameBlocks);
		object.addText("allow_same_blocks_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksInteractAllowSameBlocksErrorMessage);
	}

	// ----- call
	private WeakHashMap<ObjectProgression, Set<String>> sameBlocks = new WeakHashMap<>(1);

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BlockStateInteractEvent event,
			Player eventPlayer) {
		// only count left hand (events are fired twice, once for each hand)
		if (Version.ATLEAST_1_9 && event.getEvent().getHand() != null /* if null, physical interaction */
				&& !event.getEvent().getHand().toString().equals("HAND")) {
			return false;
		}
		// super match (blocks)
		if (!super.match(object, call, progression, event, eventPlayer)) {
			return false;
		}
		// settings
		PhysicalClickType clickType = object.directParseOrNull("click_type", call);
		if (clickType != null && !event.getEvent().getAction().toString().contains(clickType.toString())) {
			return false;
		}
		if (!object.directParseOrElse("allow_same_blocks", call, true)
				&& !sameBlocks.computeIfAbsent(progression, __ -> new HashSet<>()).add(Serializer.LOCATION.serialize(event.getBlock().getLocation()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> block already progressed");
			object.directParseAndIfPresentDo("allow_same_blocks_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		if (!object.directParseOrElse("allow_player_blocks", call, true) && BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(event.getBlock())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> block was placed by player");
			object.directParseAndIfPresentDo("allow_player_blocks_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		return true;
	}

}
