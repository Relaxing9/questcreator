package com.guillaumevdn.questcreator.integration.mythicmobs.v4.object;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.World;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.element.ElementMythicMobsObjective;
import com.guillaumevdn.questcreator.integration.mythicmobs.v4.element.ElementMythicMobsObjectiveList;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import io.lumine.xikage.mythicmobs.MythicMobs;
import io.lumine.xikage.mythicmobs.mobs.ActiveMob;

/**
 * @author GuillaumeVDN
 */
public class TypeServerMythicMobsMobsSignal extends QuestObjectTypeTimerAction {

	public TypeServerMythicMobsMobsSignal(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementMythicMobsObjectiveList(object, "goals", false, Need.required(), TextEditorQC.descriptionIntegrationMythicMobsObjectives));
		object.addString("signal", Need.required(), TextEditorQC.descriptionIntegrationMythicMobsSignal);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("position", call, (Position position) -> {
			World world = position.getWorld();
			if (world == null && !players.isEmpty())
				playersOnline.get(0).getWorld();
			if (world != null) {
				object.directParseAndIfPresentDo("signal", call, (String signal) -> {
					signal(position, signal, object.getElementAs("goals"), world, call);
				});
			} else {
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> invalid position, no world found");
			}
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			World world = position.getWorld();
			if (world == null && !players.isEmpty())
				players.get(0).getWorld();
			if (world != null) {
				object.directParseAndIfPresentDo("signal", replacer, (String signal) -> {
					signal(position, signal, object.getElementAs("goals"), world, replacer);
				});
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, no world found");
			}
		});
	}

	private void signal(Position position, String signal, ElementMythicMobsObjectiveList mobs, World world, Replacer replacer) {
		Map<ElementMythicMobsObjective, Double> targets = new HashMap<>();
		mobs.values().forEach(target -> targets.put(target, target.getGoal().parse(replacer).orElse(Double.MAX_VALUE)));
		for (ActiveMob mob : CollectionUtils.asList(MythicMobs.inst().getMobManager().getActiveMobs())) {
			if (mob.getEntity().getBukkitEntity() != null && position.match(mob.getEntity().getBukkitEntity().getLocation())) {
				for (ElementMythicMobsObjective target : targets.keySet()) {
					if (target.match(mob, replacer)) {
						mob.signalMob(mob.getEntity(), signal);
						double limit = targets.get(target) - 1d;
						if (limit < 0) {
							targets.remove(target);
						} else {
							targets.put(target, limit);
						}
						break;
					}
				}
			}
		}
	}

}
