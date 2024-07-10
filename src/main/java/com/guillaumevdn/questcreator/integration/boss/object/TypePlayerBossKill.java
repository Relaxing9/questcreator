package com.guillaumevdn.questcreator.integration.boss.object;

import java.util.HashMap;

import org.bukkit.entity.Player;
import org.mineacademy.boss.api.event.BossDeathEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.boss.element.ElementBossObjective;
import com.guillaumevdn.questcreator.integration.boss.element.ElementBossObjectiveList;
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

/**
 * @author GuillaumeVDN
 */
public class TypePlayerBossKill extends QuestObjectTypeEvent<BossDeathEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(BossDeathEvent.class, "getEntity", "getKiller");

	public TypePlayerBossKill(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		object.add(new ElementBossObjectiveList(object, "goals", true, Need.required(), TextEditorQC.descriptionIntegrationBossObjectives));
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		ObjectProgression progression = new ObjectProgression(new HashMap<>());
		ElementBossObjectiveList bosses = object.getElementAs("goals");
		if (bosses.isEmpty()) {
			progression.setDefault(1d, 1d); // skip object if no bosses are configured
		} else {
			bosses.values().forEach(
					boss -> progression.setPart(boss.getId(), boss.getInitialProgression().parse(quest).orElse(0d), boss.getGoal().parse(quest).orElse(0d)));
		}
		return progression;
	}

	// ----- call
	private RWWeakHashMap<BossDeathEvent, ElementBossObjective> matchingBosses = new RWWeakHashMap<>(1, 1f); // kind of dirty, but this avoids the need of
																												// re-checking which boss matches when
																												// performing effects

	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, BossDeathEvent event,
			Player eventPlayer) {
		// find matching boss
		ElementBossObjectiveList bosses = object.getElementAs("goals");
		ElementBossObjective match = bosses.values().stream()
				.filter(boss -> !boss.getBosses().readContains()
						|| boss.getBosses().parse(call).orEmptyList().stream().anyMatch(b -> b.getName().equals(event.getBoss().getName())))
				.findFirst().orElse(null);
		if (match == null) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> no matching boss found for " + event.getBoss().getName() + " (" + event.getBoss().getFileName() + ")");
			return false;
		}
		// done
		matchingBosses.put(event, match);
		return true;
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			BossDeathEvent event, Player eventPlayer) {
		ElementBossObjective matching = matchingBosses.remove(event);
		if (matching != null) {
			progression.alterPart(matching.getId(), 1d);
		} else {
			QuestCreator.inst().getMainLogger().error("Found null matching boss for quest " + call.getQuest().getModelId() + " at object "
					+ call.getBranch().getBranchId() + "/" + object.getId(), new Error());
		}
	}

}
