package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemsNeeded;
import com.guillaumevdn.gcore.lib.element.type.list.ItemMatch;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerItemsRequire extends QuestObjectTypeEvent<PlayerInventoryChangedQuestEvent> {

	public TypePlayerItemsRequire(String id) {
		super(id, CommonMats.DIAMOND_PICKAXE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO, AllowProgressConditions.YES,
				EventRegistry.inst().PLAYER_INVENTORY_CHANGED);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.addItemsNeeded("items", Need.required(), TextEditorQC.descriptionObjectTypeGenericItemObjectives);
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementItemsNeeded items = object.getElementAs("items");
		if (items.getItems().isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no items are configured
		} else {
			items.getItems().values().forEach(item -> progression.setPart(item.getId(), 0d, (double) item.getGoal().parse(quest).orElse(0)));
		}
		return progression;
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerInventoryChangedQuestEvent event, Player eventPlayer) {
		List<Player> plList = CollectionUtils.asList(eventPlayer);
		// all good according to the items_needed settings ?
		ElementItemsNeeded items = object.getElementAs("items");
		if (items.match(progression, call, CollectionUtils.asList(eventPlayer.getUniqueId()), plList)) {
			// then mark everything as completed, and take items according to the items_needed settings
			progression.completeAll();
			items.takeIfNeeded(progression, call, plList);
		}
		// not all good ; update progression for each of the required items ; that's just for display purposes (maybe we'll have
		// more than required by the items_needed settings, but we don't care)
		else {
			Map<String, Integer> matches = CollectionUtils.remapKeys(items.lastMatches(progression, eventPlayer), ItemMatch::getId);
			progression.iterateParts((id, part) -> {
				part.setA(matches == null ? 0d : (double) matches.getOrDefault(id, 0));
			});
		}
	}

}
