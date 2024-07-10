package com.guillaumevdn.questcreator.lib.object.type.player.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementItemObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementItemObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public abstract class AbstractTypePlayerItems<T extends Event> extends QuestObjectTypeEvent<T> {

	private final List<String> getItemMethods;

	public AbstractTypePlayerItems(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, QuestObjectEvent<T> objectEvent,
			boolean postProcessorCheckQuestLinkedItems, String... getItemMethods) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, objectEvent);
		this.getItemMethods = CollectionUtils.asList(getItemMethods);
		if (postProcessorCheckQuestLinkedItems) {
			getEvent().setPostProcessor((event, player, progressed) -> {
				// prevent doing anything with quest-linked items if no progression was made
				if (!progressed) {
					List<ItemStack> eventItems = findItemsToMatch(event);
					if (eventItems != null && eventItems.stream().anyMatch(it -> QuestUtils.hasLinkedQuest(it))) {
						Cancellable cancellable = ObjectUtils.castOrNull(event, Cancellable.class);
						if (cancellable != null) {
							cancellable.setCancelled(true);
							return;
						}
					}
				}
			}, true /* needs sync to cancel event */);
		}
	}

	private ItemStack getItem(Event event) {
		try {
			ReflectionObject obj = ReflectionObject.of(event);
			for (String method : getItemMethods) {
				obj = obj.invokeMethod(method);
			}
			if (obj.get() == null)
				throw new Error();
			return ObjectUtils.castOrNull(obj.get(), ItemStack.class);
		} catch (Throwable exception) {
			return null;
		}
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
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
	protected RWWeakHashMap<T, Map<ElementItemObjective, List<ItemStack>>> matchingItems = new RWWeakHashMap<>(5, 1f); // kind of dirty, but this avoids the
																														// need of re-checking which items
																														// matches when performing effects

	protected List<ItemStack> findItemsToMatch(T event) {
		ItemStack item = getItem(event);
		return item == null ? null : CollectionUtils.asList(item);
	}

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event, Player eventPlayer) {
		// get items
		List<ItemStack> eventItems = findItemsToMatch(event);
		if (eventItems == null || eventItems.isEmpty()) {
			return false;
		}
		// find matching items
		ElementItemObjectiveList items = object.getElementAs("goals");
		Map<ElementItemObjective, List<ItemStack>> matching = matchingItems.compute(event, (__, ___) -> new HashMap<>());
		for (ItemStack eventItem : eventItems) {
			ElementItemObjective match = items.values().stream().filter(it -> it.match(eventItem, call)).findFirst().orElse(null);
			if (match != null) {
				matching.computeIfAbsent(match, __ -> new ArrayList<>()).add(match.getTake().parse(call).orElse(false) ? eventItem.clone() : eventItem); // #2203,
																																							// clone
																																							// the
																																							// item
																																							// if
																																							// must
																																							// take
																																							// ;
																																							// our
																																							// algorithm
																																							// below
																																							// will
																																							// get
																																							// confused
																																							// when
																																							// taking,
																																							// since
																																							// it's
																																							// the
																																							// same
																																							// item
																																							// object
																																							// apparently...
			}
		}
		if (matching.isEmpty()) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> no matching item found for " + StringUtils.toTextString(", ", eventItems.stream().map(item -> Mat.fromItem(item).orAir())));
			return false;
		}
		// done
		return true;
	}

	protected Integer forceAmount(T event) {
		return null;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event,
			Player eventPlayer) {
		Map<ElementItemObjective, List<ItemStack>> matching = matchingItems.remove(event);
		if (matching != null) {
			matching.forEach((matchingItem, eventItems) -> {
				Integer forceAmount = forceAmount(event);
				int amount = forceAmount != null ? forceAmount : eventItems.stream().mapToInt(ev -> ev.getAmount()).sum();

				// alter progression
				int remaining = (int) (progression.getPart(matchingItem.getId()).getB() - progression.getPart(matchingItem.getId()).getA());
				progression.alterPart(matchingItem.getId(), (double) amount);

				// take items
				if (matchingItem.getTake().parse(call).orElse(false)) {
					takeItem(eventItems.get(0), remaining < amount ? remaining : amount, event, eventPlayer);
				}
			});
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching items for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

	protected void takeItem(ItemStack item, int amount, T event, Player eventPlayer) {
		QuestCreator.inst().operateSyncLater(() -> takeItemLater(item, amount, event, eventPlayer), null, 1);
	}

	protected void takeItemLater(ItemStack item, int amount, T event, Player eventPlayer) {
		throw new UnsupportedOperationException();
	}

}
