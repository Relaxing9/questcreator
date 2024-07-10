package com.guillaumevdn.questcreator.integration.dreamfish.object;

import java.util.HashMap;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.dreamfish.element.ElementDreamFishObjective;
import com.guillaumevdn.questcreator.integration.dreamfish.element.ElementDreamFishObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.praya.dreamfish.event.PlayerCatchFishEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerDreamFishFish extends QuestObjectTypeEvent<PlayerCatchFishEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(PlayerCatchFishEvent.class, "getPlayer");

	public TypePlayerDreamFishFish(String id) {
		super(id, CommonMats.FISHING_ROD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementDreamFishObjectiveList(object, "goals", true, Need.required(), TextEditorQC.descriptionIntegrationDreamFishObjectives));
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementDreamFishObjectiveList items = object.getElementAs("goals");
		if (items.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no items are configured
		} else {
			items.values().forEach(
					item -> progression.setPart(item.getId(), item.getInitialProgression().parse(quest).orElse(0d), item.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	protected RWWeakHashMap<PlayerCatchFishEvent, ElementDreamFishObjective> matchingFishes = new RWWeakHashMap<>(5, 1f); // kind of dirty, but this avoids the
																															// need of re-checking which items
																															// matches when performing effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerCatchFishEvent event,
			Player eventPlayer) {
		// find matching fish
		ElementDreamFishObjectiveList fishes = object.getElementAs("goals");
		ElementDreamFishObjective match = fishes.values().stream()
				.filter(fish -> CollectionUtils.containsIgnoreCase(fish.getFishes().parse(call).orEmptyList(), event.getFish())).findFirst().orElse(null);
		if (match == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching fish found for " + event.getFish());
			return false;
		}
		// done
		matchingFishes.put(event, match);
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			PlayerCatchFishEvent event, Player eventPlayer) {
		ElementDreamFishObjective matching = matchingFishes.remove(event);
		if (matching != null) {
			progression.alterPart(matching.getId(), (double) 1d);
			if (matching.getTake().parse(call).orElse(false)) {
				event.setCancelled(true);
			}
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching fish for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
