package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.event.PlayerInteractItemEvent;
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
public class TypePlayerItemsInteract extends AbstractTypePlayerItems<PlayerInteractItemEvent> {

	public TypePlayerItemsInteract(String id) {
		super(id, CommonMats.DIAMOND_PICKAXE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_INTERACT_ITEM, true);
	}

	// ----- settings
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addPhysicalClickType("click_type", Need.optional(), TextEditorQC.descriptionObjectTypePlayerBlocksInteractClickType);
	}

	// ----- call
	@Override
	protected List<ItemStack> findItemsToMatch(PlayerInteractItemEvent event) {
		return CollectionUtils.asList(event.getInteracted());
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerInteractItemEvent event,
			Player eventPlayer) {
		// - check click type first, less cost than item comparison
		PhysicalClickType clickType = object.directParseOrNull("click_type", call);
		if (clickType != null && !event.getClickType().equals(clickType)) {
			return false;
		}
		return super.match(object, call, progression, event, eventPlayer);
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerInteractItemEvent event, Player eventPlayer) {
		ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
	}

}
