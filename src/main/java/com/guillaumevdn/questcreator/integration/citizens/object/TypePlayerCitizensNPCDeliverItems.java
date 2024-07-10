package com.guillaumevdn.questcreator.integration.citizens.object;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPC;
import com.guillaumevdn.gcore.integration.citizens.event.NPCBothClickEvent;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.citizens.IntegrationInstanceCitizens;
import com.guillaumevdn.questcreator.lib.element.container.ElementItemObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementItemObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerCitizensNPCDeliverItems extends QuestObjectTypeEvent<NPCBothClickEvent> {

	public TypePlayerCitizensNPCDeliverItems(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceCitizens.EVENT_CLICK);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementCitizensNPC(object, "npc", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNPC));
		object.addStringList("npc_names", Need.optional(), TextEditorQC.descriptionIntegrationCitizensNPCNames);
		object.add(new ElementItemObjectiveList(object, "goals", true, true, Need.required(), TextEditorQC.descriptionObjectTypeGenericItemObjectives));
		object.addPhysicalClickTypeList("click_types", Need.optional(CollectionUtils.asList(PhysicalClickType.RIGHT_CLICK)),
				TextEditorQC.descriptionIntegrationCitizensClickTypes);
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementItemObjectiveList items = object.getElementAs("goals");
		if (items.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no items are configured
		} else {
			items.values().forEach(
					item -> progression.setPart(item.getId(), item.getInitialProgression().parse(quest).orElse(0d), item.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	protected RWWeakHashMap<NPCBothClickEvent, Map<ElementItemObjective, Map<Integer, ItemStack>>> matchingItems = new RWWeakHashMap<>(5, 1f); // kind of dirty,
																																				// but this
																																				// avoids the
																																				// need of
																																				// re-checking
																																				// which items
																																				// matches when
																																				// performing
																																				// effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, NPCBothClickEvent event,
			Player eventPlayer) {
		// npc match
		NPC npc = object.directParseOrNull("npc", call);
		if (npc != null && event.getNPC().getId() != npc.getId()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> expected npc " + npc.getId() + " (" + npc.getName() + ") but found "
					+ event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}

		// npc match : by name
		List<String> npcNames = npc != null ? null : object.directParseOrNull("npc_names", call);
		if (npcNames != null && !npcNames.stream().anyMatch(n -> n.equals(event.getNPC().getFullName()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of names " + npcNames + " for NPC but found '" + event.getNPC().getFullName() + "'");
			return false;
		}

		// click match
		List<PhysicalClickType> clicks = object.directParseOrNull("click_types", call);
		if (clicks != null && !clicks.isEmpty() && !clicks.contains(event.getClick())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of clicks " + clicks + " for NPC but found '" + event.getClick() + "'");
			return false;
		}

		// find matching items
		ElementItemObjectiveList items = object.getElementAs("goals");
		List<ElementItemObjective> remainingToMatch = items.values().stream().filter(obj -> !progression.getPart(obj.getId()).aAtLeastB())
				.collect(Collectors.toList());
		Map<ElementItemObjective, Map<Integer, ItemStack>> matching = matchingItems.compute(event, (__, ___) -> new HashMap<>());
		for (int slot = 0; slot < eventPlayer.getInventory().getContents().length; ++slot) {
			ItemStack playerItem = eventPlayer.getInventory().getContents()[slot];
			if (playerItem != null) {
				ElementItemObjective objective = remainingToMatch.stream().filter(obj -> obj.match(playerItem, call)).findFirst().orElse(null);
				if (objective != null) {
					matching.computeIfAbsent(objective, __ -> new HashMap<>()).put(slot,
							objective.getTake().parse(call).orElse(false) ? playerItem.clone() : playerItem); // #2203, clone the item if must take ; our
																												// algorithm below will get confused when
																												// taking, since it's the same item object
																												// apparently...
				}
			}
		}
		if (matching.isEmpty()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching item found");
			return false;
		}

		// done
		WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
				() -> ">>>> found matching items : " + StringUtils.toTextString(", ", matching.keySet().stream().map(Element::getId)));
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			NPCBothClickEvent event, Player eventPlayer) {
		Map<ElementItemObjective, Map<Integer, ItemStack>> matching = matchingItems.remove(event);
		if (matching != null) {
			matching.forEach((matchingItem, slots) -> {
				int remaining = (int) (progression.getPart(matchingItem.getId()).getB() - progression.getPart(matchingItem.getId()).getA());
				for (Integer slot : slots.keySet()) {
					ItemStack slotItem = slots.get(slot);

					// alter progression
					int toProgress = remaining < slotItem.getAmount() ? remaining : slotItem.getAmount();
					remaining -= toProgress;
					progression.alterPart(matchingItem.getId(), (double) toProgress);

					// take items
					if (matchingItem.getTake().parse(call).orElse(false)) {
						ItemUtils.take(eventPlayer, slotItem, toProgress, ItemCheck.ExactSame, true);
					}

					// done for that item
					if (remaining <= 0) {
						return;
					}
				}
			});
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching items for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

	protected void takeItem(ItemStack item, int amount, NPCBothClickEvent event, Player eventPlayer) {
	}

	protected void takeItemLater(ItemStack item, int amount, NPCBothClickEvent event, Player eventPlayer) {
		throw new UnsupportedOperationException();
	}

	// ----- gps
	@Override
	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		NPC npc = object.directParseOrNull("npc", replacer);
		return com.guillaumevdn.gcore.integration.citizens.IntegrationInstanceCitizens.getNPCLocation(npc);
	}

}
