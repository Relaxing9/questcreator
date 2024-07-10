package com.guillaumevdn.questcreator.lib.object.type.player.entity;

import java.util.HashMap;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.reflection.ReflectionObject;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypeEntities;
import com.guillaumevdn.questcreator.lib.element.container.ElementEntityObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementEntityObjectiveList;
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
public abstract class AbstractTypePlayerEntities<T extends Event> extends QuestObjectTypeEvent<T> {

	private final String getEntityMethod;
	private final List<Class<?>> activatorClasses = CollectionUtils.asList(TypePlayerEntitiesBreed.class, TypePlayerEntitiesDamage.class,
			TypePlayerEntitiesInteract.class, TypePlayerEntitiesShear.class, TypePlayerEntitiesTame.class);

	public AbstractTypePlayerEntities(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression,
			AllowItemsNeeded allowItemsNeeded, AllowProgressConditions allowProgressConditions, QuestObjectEvent<T> objectEvent, String getEntityMethod) {
		super(id, icon, positionNeed, allowDynamicProgression, allowItemsNeeded, allowProgressConditions, objectEvent);
		this.getEntityMethod = getEntityMethod;
		getEvent().setPreProcessor((event, player) -> {
			Entity entity = getEntity(event);
			if (entity == null) {
				return false;
			}
			// prevent progressing the quest if the entity is linked but player isn't from the quest
			if (!QuestUtils.canInteractWithPotentiallyLinkedEntity(entity, player)) {
				cancel(event);
				return false;
			}
			// progress quests
			return true;
		});
		getEvent().setPostProcessor((event, player, progressed) -> {
			if (!progressed) {
				// try to interact with the activator if it's a correct event type
				Entity entity = getEntity(event);
				Replacer replacer = Replacer.justPlayer(player);
				if (entity != null && ObjectUtils.instanceOfOne(getClass(), activatorClasses)) {
					for (ElementActivator activator : ConfigQC.activatorsByType.get(ActivatorTypes.inst().ENTITIES).values()) {
						if (!activator.getLoadErrors().isEmpty()) {
							cancel(event);
							return;
						}
						ActivatorTypeEntities type = (ActivatorTypeEntities) activator.getType();
						if (type.match(activator, entity, replacer)) {
							PhysicalClickType click = ObjectUtils.instanceOfOne(getClass(), TypePlayerEntitiesDamage.class, TypePlayerEntitiesKill.class)
									? PhysicalClickType.LEFT_CLICK
									: PhysicalClickType.RIGHT_CLICK;
							if (type.onClick(activator, click, player)) {
								cancel(event);
								return;
							}
							return;
						}
					}
				}
				// prevent doing anything with quest-linked entities if no progression was made
				if (!QuestUtils.canInteractWithPotentiallyLinkedEntity(getEntity(event), player)) {
					cancel(event);
				}
			}
		}, getEvent().isCancellable() /* only needs sync if event can actually be cancelled */);
	}

	private static void cancel(Event event) {
		Cancellable cancellable = ObjectUtils.castOrNull(event, Cancellable.class);
		if (cancellable != null) {
			cancellable.setCancelled(true);
		}
	}

	private Entity getEntity(Event event) {
		try {
			return ReflectionObject.of(event).invokeMethod(getEntityMethod).orNull();
		} catch (Throwable ignored) {
			return null;
		}
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementEntityObjectiveList(object, "goals", true, Need.required(), TextEditorQC.descriptionObjectTypeGenericEntityObjectives));
		object.addBoolean("allow_spawner_entities", Need.optional(true), TextEditorQC.descriptionObjectTypeGenericEntityAllowSpawnerEntities);
		object.addText("allow_spawner_entities_error_message", Need.optional(),
				TextEditorQC.descriptionObjectTypeGenericEntityAllowSpawnerEntitiesErrorMessage);
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementEntityObjectiveList entities = object.getElementAs("goals");
		if (entities.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no entities are configured
		} else {
			entities.values().forEach(entity -> progression.setPart(entity.getId(), entity.getInitialProgression().parse(quest).orElse(0d),
					entity.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	private RWWeakHashMap<T, ElementEntityObjective> matchingEntities = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this avoids the need of re-checking
																									// which entity matches when performing effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event, Player eventPlayer) {
		// get entity
		Entity eventEntity = getEntity(event);
		if (eventEntity == null) {
			return false;
		}
		// find matching entity
		ElementEntityObjectiveList entities = object.getElementAs("goals");
		ElementEntityObjective match = entities.values().stream().filter(ent -> ent.match(eventEntity, call)).findFirst().orElse(null);
		if (match == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> no matching entity found for " + eventEntity.getType() + " (" + eventEntity.getCustomName() + ")");
			return false;
		}
		// spawner mob
		if (!object.directParseOrElse("allow_spawner_entities", call, false) && BoardLocalQC.inst().wasSpawnedBySpawner(eventEntity)) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> entity was spawned by spawner");
			object.directParseAndIfPresentDo("allow_spawner_entities_error_message", call, (Text text) -> text.send(eventPlayer));
			return false;
		}
		// done
		matchingEntities.put(event, match);
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, T event, Player eventPlayer) {
		return getEntity(event).getLocation(); // entity can't be null, match() is called before this
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event,
			Player eventPlayer) {
		progressMatchingEntity(object, call, progression, event, eventPlayer, 1d);
	}

	protected void progressMatchingEntity(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, T event,
			Player eventPlayer, double progressAmount) {
		ElementEntityObjective matching = matchingEntities.remove(event);
		if (matching != null) {
			// Bukkit.getLogger().info("progressing " + matching.getId() + " with amount " + progressAmount);
			progression.alterPart(matching.getId(), progressAmount);
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching entity for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
