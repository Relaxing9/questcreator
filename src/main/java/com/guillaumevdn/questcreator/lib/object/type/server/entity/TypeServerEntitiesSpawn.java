package com.guillaumevdn.questcreator.lib.object.type.server.entity;

import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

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
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeServerEntitiesSpawn extends QuestObjectTypeTimerAction {

	public TypeServerEntitiesSpawn(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementEntityObjectiveList(object, "goals", false, Need.required(),
				TextEditorQC.descriptionObjectTypeServerEntitiesSpawnEntitiesObjectives));
		object.addBoolean("link_to_quest", Need.optional(false), TextEditorQC.descriptionObjectTypeServerEntitiesSpawnLinkToQuest);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("position", call, (Position position) -> {
			if (position.canFindRandom()) {
				Boolean linkToQuest = object.directParseOrElse("link_to_quest", call, false);
				spawn(position, object.getElementAs("goals"), linkToQuest ? call.getQuest() : null, call);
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
				spawn(position, object.getElementAs("goals"), null, replacer);
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, no world found");
			}
		});
	}

	private void spawn(Position position, ElementEntityObjectiveList entities, AbstractQuest questLink, Replacer replacer) {
		entities.values().forEach(entity -> {
			int count = entity.getGoal().parse(replacer).orElse(1d).intValue();
			for (int i = 0; i < count; ++i) {
				doSpawn(position.findMaybeSafeRandom(2, 15), entity, replacer, questLink);
			}
		});
	}

	private void doSpawn(Location location, ElementEntityObjective entity, Replacer replacer, AbstractQuest questLink) {
		Entity ent = entity.spawn(location, replacer);
		if (ent != null && questLink != null) {
			QuestUtils.linkMobToQuest(questLink, ent);
		}
	}

}
