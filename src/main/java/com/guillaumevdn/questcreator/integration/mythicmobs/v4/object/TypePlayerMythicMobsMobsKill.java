package com.guillaumevdn.questcreator.integration.mythicmobs.v4.object;

import java.util.HashMap;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.IntegrationInstanceMythicMobsV4;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.element.ElementMythicMobsObjective;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.element.ElementMythicMobsObjectiveList;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerMythicMobsMobsKill extends QuestObjectTypeEvent<MythicMobDeathEvent> {

	public TypePlayerMythicMobsMobsKill(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				IntegrationInstanceMythicMobsV4.EVENT_MOB_DEATH);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementMythicMobsObjectiveList(object, "goals", true, Need.required(), TextEditorQC.descriptionIntegrationMythicMobsObjectives));
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementMythicMobsObjectiveList items = object.getElementAs("goals");
		if (items.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no items are configured
		} else {
			items.values().forEach(
					item -> progression.setPart(item.getId(), item.getInitialProgression().parse(quest).orElse(0d), item.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	private RWWeakHashMap<MythicMobDeathEvent, ElementMythicMobsObjective> matchingMobs = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this avoids the need
																														// of re-checking which mob matches when
																														// performing effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, MythicMobDeathEvent event,
			Player eventPlayer) {
		// find matching mob
		ElementMythicMobsObjectiveList mobs = object.getElementAs("goals");
		ElementMythicMobsObjective match = mobs.values().stream().filter(mob -> mob.match(event.getMob(), call)).findFirst().orElse(null);
		if (match == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer, () -> ">>>> no matching mob found for " + event.getMob().getType().getInternalName()
					+ " (" + event.getMob().getType().getDisplayName() + ")");
			return false;
		}
		// done
		matchingMobs.put(event, match);
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			MythicMobDeathEvent event, Player eventPlayer) {
		ElementMythicMobsObjective matching = matchingMobs.remove(event);
		if (matching != null) {
			progression.alterPart(matching.getId(), 1d);
		} else {
			QuestCreator.inst().getMainLogger().error(
					"Found null matching mob for quest " + call.getQuest().getModelId() + " at object " + call.getBranch().getBranchId() + "/" + object.getId(),
					new Error());
		}
	}

}
