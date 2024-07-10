package com.guillaumevdn.questcreator.integration.mythicmobs.v5.object;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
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

import io.lumine.mythic.api.MythicProvider;

/**
 * @author GuillaumeVDN
 */
public class TypeServerMythicMobsMobsKillLinked extends QuestObjectTypeTimerAction {

	public TypeServerMythicMobsMobsKillLinked(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		kill(object.directParseOrNull("position", call), call.getQuest());
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		if (fromQuest != null) {
			kill(object.directParseOrNull("position", replacer), fromQuest);
		} else {
			throw new UnsupportedOperationException();
		}
	}

	private void kill(Position position, AbstractQuest quest) {
		quest.getLinkedMobs().stream().filter(ent -> position == null || position.match(ent.getLocation()))
				.map(ent -> MythicProvider.get().getMobManager().getActiveMobs().stream()
						.filter(a -> a.getEntity().getBukkitEntity().getUniqueId().equals(ent.getUniqueId())).findFirst().orElse(null))
				.filter(mob -> mob != null).forEach(mob -> mob.getEntity().remove());
	}

}
