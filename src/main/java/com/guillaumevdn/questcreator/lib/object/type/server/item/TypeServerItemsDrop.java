package com.guillaumevdn.questcreator.lib.object.type.server.item;

import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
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
public class TypeServerItemsDrop extends QuestObjectTypeTimerAction {

	public TypeServerItemsDrop(String id) {
		super(id, CommonMats.APPLE, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addItemList("items", Need.required(), ElementItemMode.BUILDABLE, TextEditorQC.descriptionObjectTypeServerItemsDropItems);
		object.addInteger("count", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsDropCount);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("position", call, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("items", call, (List<ItemStack> items) -> {
					Integer count = object.directParseOrElse("count", call, null);
					drop(position, items, count, call);
				});
			} else {
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> invalid position, can't find random");
			}
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("items", replacer, (List<ItemStack> items) -> {
					Integer count = object.directParseOrElse("count", replacer, null);
					drop(position, items, count, null);
				});
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, can't find random");
			}
		});
	}

	private void drop(Position position, List<ItemStack> items, Integer count, Replacer replacer) {
		if (count == null || count == items.size()) {
			items.forEach(item -> {
				Location loc = position.findRandom();
				loc.getWorld().dropItem(loc, replacer == null ? item : replacer.parse(item));
			});
		} else if (count != null && count < items.size()) {
			items = CollectionUtils.asList(items);
			while (!items.isEmpty() && --count >= 0) {
				ItemStack item = items.remove(NumberUtils.random(0, items.size() - 1));
				Location loc = position.findRandom();
				loc.getWorld().dropItem(loc, replacer == null ? item : replacer.parse(item));
			}
		} else if (count != null && count > items.size()) {
			while (--count >= 0) {
				ItemStack item = CollectionUtils.random(items);
				Location loc = position.findRandom();
				loc.getWorld().dropItem(loc, replacer == null ? item : replacer.parse(item));
			}
		}
	}

}
