package com.guillaumevdn.questcreator.integration.legacy_npc.object;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.item.ItemCheck;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.PlayerInteractedNPCEvent;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.legacy_npc.IntegrationInstanceLegacyNPCs;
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

/**
 * @author GuillaumeVDN
 */
public class TypePlayerLegacyNPCDeliverItems extends QuestObjectTypeEvent<PlayerInteractedNPCEvent> {

	public TypePlayerLegacyNPCDeliverItems(String id) {
		super(id, CommonMats.PLAYER_HEAD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceLegacyNPCs.EVENT_INTERACT);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.addInteger("npc", Need.optional(), 1, new TextElement(CollectionUtils.asList("§7The NPC id")));
		object.addStringList("npc_names", Need.optional(), new TextElement(CollectionUtils.asList("§7The NPC names")));
		object.add(new ElementItemObjectiveList(object, "goals", true, true, Need.required(), TextEditorQC.descriptionObjectTypeGenericItemObjectives));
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
	protected RWWeakHashMap<PlayerInteractedNPCEvent, Map<ElementItemObjective, Map<Integer, ItemStack>>> matchingItems = new RWWeakHashMap<>(5, 1f); // kind of
																																						// dirty,
																																						// but
																																						// this
																																						// avoids
																																						// the
																																						// need
																																						// of
																																						// re-checking
																																						// which
																																						// items
																																						// matches
																																						// when
																																						// performing
																																						// effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, PlayerInteractedNPCEvent event,
			Player eventPlayer) {
		// npc match : by id
		Integer npcId = object.directParseOrNull("npc", call);
		if (npcId != null && event.getNPC().getId() != npcId) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected npc " + npcId + " but found " + event.getNPC().getId() + " (" + event.getNPC().getName() + ")");
			return false;
		}
		// npc match : by name
		List<String> npcNames = npcId != null ? null : object.directParseOrNull("npc_names", call);
		if (npcNames != null && !npcNames.stream().anyMatch(n -> n.equals(event.getNPC().getName()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of names " + npcNames + " for NPC but found '" + event.getNPC().getName() + "'");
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
			PlayerInteractedNPCEvent event, Player eventPlayer) {
		Map<ElementItemObjective, Map<Integer, ItemStack>> matching = matchingItems.remove(event);
		if (matching != null) {
			matching.forEach((matchingItem, slots) -> {
				int remaining = (int) (progression.getPart(matchingItem.getId()).getB() - progression.getPart(matchingItem.getId()).getA());
				for (Entry<Integer, ItemStack> entry : slots.entrySet()) {
					// alter progression
					int toProgress = remaining < entry.getValue().getAmount() ? remaining : entry.getValue().getAmount();
					remaining -= toProgress;
					progression.alterPart(matchingItem.getId(), (double) toProgress);
					// take items
					if (matchingItem.getTake().parse(call).orElse(false)) {
						QuestCreator.inst().operateSyncLater(() -> {
							ItemUtils.take(eventPlayer, entry.getValue(), toProgress, ItemCheck.ExactSame, true);
						}, null, 1);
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

	protected void takeItem(ItemStack item, int amount, PlayerInteractedNPCEvent event, Player eventPlayer) {
	}

	protected void takeItemLater(ItemStack item, int amount, PlayerInteractedNPCEvent event, Player eventPlayer) {
		throw new UnsupportedOperationException();
	}

	// ----- gps
	@Override
	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		Integer npcId = object.directParseOrNull("npc", replacer);
		NPC npc = NPCManager.inst().getNpc(replacer.getReplacerData().getPlayer() != null ? replacer.getReplacerData().getPlayer() : player, npcId);
		return npc == null ? null : npc.getLocation();
	}

}
