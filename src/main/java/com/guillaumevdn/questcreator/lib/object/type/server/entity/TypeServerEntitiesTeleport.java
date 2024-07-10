package com.guillaumevdn.questcreator.lib.object.type.server.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementEntityObjective;
import com.guillaumevdn.questcreator.lib.element.list.ElementEntityObjectiveList;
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

/**
 * @author GuillaumeVDN
 */
public class TypeServerEntitiesTeleport extends QuestObjectTypeTimerAction {

	public TypeServerEntitiesTeleport(String id) {
		super(id, CommonMats.MINECART, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementEntityObjectiveList(object, "goals", false, Need.required(),
				TextEditorQC.descriptionObjectTypeServerEntitiesKillEntitiesObjectives));
		object.addPosition("teleport_position", Need.required(), TextEditorQC.descriptionObjectTypeServerEntitiesTeleportTeleportPosition);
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
				object.directParseAndIfPresentDo("teleport_position", call, (Position teleportPosition) -> {
					if (teleportPosition.canFindRandom()) {
						teleport(position, teleportPosition, object.getElementAs("goals"), world, call);
					} else {
						WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> invalid teleport position, can't find random");
					}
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
				object.directParseAndIfPresentDo("teleport_position", replacer, (Position teleportPosition) -> {
					if (teleportPosition.canFindRandom()) {
						teleport(position, teleportPosition, object.getElementAs("goals"), world, replacer);
					} else {
						WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid teleport position, can't find random");
					}
				});
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, no world found");
			}
		});
	}

	private void teleport(Position position, Position teleportPosition, ElementEntityObjectiveList entities, World world, Replacer replacer) {
		Map<ElementEntityObjective, Double> targets = new HashMap<>();
		entities.values().forEach(target -> targets.put(target, target.getGoal().parse(replacer).orElse(Double.MAX_VALUE)));
		for (Entity entity : CollectionUtils.asList(world.getEntities())) {
			if (position.match(entity.getLocation())) {
				for (ElementEntityObjective target : targets.keySet()) {
					if (target.match(entity, replacer)) {
						entity.teleport(teleportPosition.findRandom());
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
