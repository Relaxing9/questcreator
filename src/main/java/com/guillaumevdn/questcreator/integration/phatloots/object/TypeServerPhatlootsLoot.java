package com.guillaumevdn.questcreator.integration.phatloots.object;

import java.util.List;
import java.util.UUID;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.codisimus.plugins.phatloots.PhatLootsAPI;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypeServerPhatlootsLoot extends QuestObjectTypeTimerAction {

	public TypeServerPhatlootsLoot(String id) {
		super(id, CommonMats.CHEST, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		if (!playersOnline.isEmpty()) {
			object.directParseAndIfPresentDo("position", call, (Position position) -> {
				if (position.canFindRandom()) {
					loot(position.findRandom().getBlock(), CollectionUtils.random(playersOnline));
				} else {
					WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> invalid position, can't find random");
				}
			});
		}
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		if (!players.isEmpty()) {
			object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
				if (position.canFindRandom()) {
					loot(position.findRandom().getBlock(), CollectionUtils.random(players));
				} else {
					WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, can't find random");
				}
			});
		}
	}

	private void loot(Block block, Player player) {
		if (PhatLootsAPI.isPhatLootChest(block)) {
			PhatLootsAPI.loot(block, player);
		}
	}

}
