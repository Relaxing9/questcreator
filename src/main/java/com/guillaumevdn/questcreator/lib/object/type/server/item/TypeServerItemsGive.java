package com.guillaumevdn.questcreator.lib.object.type.server.item;

import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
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
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeServerItemsGive extends QuestObjectTypeTimerAction {

	public TypeServerItemsGive(String id) {
		super(id, CommonMats.APPLE, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addItemList("items", Need.required(), ElementItemMode.BUILDABLE, TextEditorQC.descriptionObjectTypeServerItemsGiveItems);
		object.addInteger("count", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsGiveCount);
		object.addBoolean("link_to_quest", Need.optional(false), TextEditorQC.descriptionObjectTypeServerItemsGiveLinkToQuest);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("items", call, (List<ItemStack> items) -> {
			Integer count = object.directParseOrElse("count", call, null);
			Boolean linkToQuest = object.directParseOrElse("link_to_quest", call, false);
			give(playersOnline, items, count, linkToQuest ? call.getQuest() : null, call);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("items", replacer, (List<ItemStack> items) -> {
			Integer count = object.directParseOrElse("count", replacer, null);
			give(players, items, count, null, null);
		});
	}

	private void give(List<Player> players, List<ItemStack> items, Integer count, AbstractQuest questLink, Replacer replacer) {
		if (count == null || count == items.size()) {
			players.forEach(player -> {
				items.forEach(item -> ItemUtils.give(player,
						QuestUtils.linkItemToQuest(questLink /* no null check needed */, replacer == null ? item : replacer.parse(item)), false));
				player.updateInventory();
			});
		} else if (count != null && count < items.size()) {
			players.forEach(player -> {
				List<ItemStack> plItems = CollectionUtils.asList(items);
				int c = count + 1;
				while (!plItems.isEmpty() && --c > 0) {
					ItemStack item = plItems.remove(NumberUtils.random(0, plItems.size() - 1));
					ItemUtils.give(player, QuestUtils.linkItemToQuest(questLink /* no null check needed */, replacer == null ? item : replacer.parse(item)),
							false);
				}
				player.updateInventory();
			});
		} else if (count != null && count > items.size()) {
			players.forEach(player -> {
				int c = count + 1;
				while (--c > 0) {
					ItemStack item = CollectionUtils.random(items);
					ItemUtils.give(player, QuestUtils.linkItemToQuest(questLink /* no null check needed */, replacer == null ? item : replacer.parse(item)),
							false);
				}
				player.updateInventory();
			});
		}
	}

}
