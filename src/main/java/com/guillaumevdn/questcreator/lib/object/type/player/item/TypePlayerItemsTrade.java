package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.event.PlayerTradedVillagerEvent;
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
public class TypePlayerItemsTrade extends AbstractTypePlayerItems<PlayerTradedVillagerEvent> {

	public TypePlayerItemsTrade(String id) {
		super(id, CommonMats.EMERALD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_TRADE_VILLAGER, false);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addBoolean("allow_same_villagers", Need.optional(false), TextEditorQC.descriptionObjectTypePlayerItemsTradeAllowSameVillagers);
		object.addText("allow_same_villagers_error_message", Need.optional(), TextEditorQC.descriptionObjectTypePlayerItemsTradeAllowSameVillagersErrorMessage);
	}

	// ----- call
	private WeakHashMap<ObjectProgression, Set<Entity>> sameEntities = new WeakHashMap<>(1);

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerTradedVillagerEvent event,
			Player eventPlayer) {
		// same villagers
		if (!object.directParseOrElse("allow_same_villagers", call, false)
				&& !sameEntities.computeIfAbsent(progression, __ -> new HashSet<>()).add(event.getVillager())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> villager already progressed");
			object.directParseAndIfPresentDo("allow_same_villagers_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		// done
		return super.match(object, call, progression, event, eventPlayer);
	}

	@Override
	protected List<ItemStack> findItemsToMatch(PlayerTradedVillagerEvent event) {
		return CollectionUtils.asList(event.getReceived().values());
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, PlayerTradedVillagerEvent event,
			Player eventPlayer) {
		return event.getVillager().getLocation();
	}

	@Override
	protected void takeItemLater(ItemStack item, int amount, PlayerTradedVillagerEvent event, Player eventPlayer) {
		ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
	}

}
