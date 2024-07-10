package com.guillaumevdn.questcreator.lib.object.type.server.item;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.list.ItemMatch;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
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
public class TypeServerItemsTake extends QuestObjectTypeTimerAction {

	public TypeServerItemsTake(String id) {
		super(id, CommonMats.APPLE, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addItemMatchList("items", Need.required(), true, TextEditorQC.descriptionObjectTypeServerItemsTakeItems);
		object.addInteger("count", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsTakeCount);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("items", call, (List<ItemMatch> items) -> {
			Integer count = object.directParseOrElse("count", call, null);
			take(playersOnline, items, count);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("items", replacer, (List<ItemMatch> items) -> {
			Integer count = object.directParseOrElse("count", replacer, null);
			take(players, items, count);
		});
	}

	private void take(List<Player> players, List<ItemMatch> items, Integer count) {
		if (count == null || count == items.size()) {
			players.forEach(player -> {
				items.forEach(item -> ItemUtils.take(player, item.getReference(), item.getGoal(), item.getCheck(), false));
				player.updateInventory();
			});
		} else if (count != null && count < items.size()) {
			players.forEach(player -> {
				List<ItemMatch> plItems = CollectionUtils.asList(items);
				int c = count + 1;
				while (!plItems.isEmpty() && --c > 0) {
					ItemMatch item = plItems.remove(NumberUtils.random(0, plItems.size() - 1));
					if (ItemUtils.take(player, item.getReference(), item.getGoal(), item.getCheck(), false) != 0) {
						++c; // if we failed to take that item, keep trying for others
					}
				}
				player.updateInventory();
			});
		} else if (count != null && count > items.size()) {
			players.forEach(player -> {
				int c = count + 1;
				while (--c > 0) {
					ItemMatch item = CollectionUtils.random(items);
					ItemUtils.take(player, item.getReference(), item.getGoal(), item.getCheck(), false);
				}
				player.updateInventory();
			});
		}
	}

}
