package com.guillaumevdn.questcreator.lib.object.type.server.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Compat;
import com.guillaumevdn.gcore.lib.compatibility.Version;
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
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypeServerItemsModify extends QuestObjectTypeTimerAction {

	public TypeServerItemsModify(String id) {
		super(id, CommonMats.APPLE, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addItemMatchList("items", Need.required(), true, TextEditorQC.descriptionObjectTypeServerItemsModifyItems);
		object.addInteger("count", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyCount);
		object.addBoolean("quest_unlink", Need.optional(false), TextEditorQC.descriptionObjectTypeServerItemsModifyUnlinkQuest);
		object.addInteger("durability_set", Need.optional(), 0, TextEditorQC.descriptionObjectTypeServerItemsModifyDurabilitySet);
		object.addInteger("custom_model_data_set", Need.optional(), 0, TextEditorQC.descriptionObjectTypeServerItemsModifyCustomModelDataSet);
		object.addString("name_set", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyNameSet);
		object.addString("name_remove", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyNameRemove);
		object.addStringList("lore_set", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyLoreSet);
		object.addStringList("lore_add", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyLoreAdd);
		object.addStringList("lore_remove", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyLoreRemove);
		object.addEnchantmentLevelMap("enchantments_add", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyEnchantmentsAdd);
		object.addEnchantmentList("enchantments_remove", Need.optional(), TextEditorQC.descriptionObjectTypeServerItemsModifyEnchantmentsRemove);
	}

	// ----- call
	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		object.directParseAndIfPresentDo("items", call, (List<ItemMatch> items) -> {
			Integer count = object.directParseOrElse("count", call, null);
			boolean unlinkQuest = object.directParseOrElse("quest_unlink", call, false);
			Integer durabilitySet = object.directParseOrNull("durability_set", call);
			Integer customModelDataSet = object.directParseOrNull("custom_model_data_set", call);
			String nameSet = object.directParseOrNull("name_set", call);
			String nameRemove = object.directParseOrNull("name_remove", call);
			List<String> loreSet = object.directParseOrNull("lore_set", call);
			List<String> loreAdd = object.directParseOrNull("lore_add", call);
			List<String> loreRemove = object.directParseOrNull("lore_remove", call);
			Map<Enchantment, Integer> enchantmentsAdd = object.directParseOrNull("enchantments_add", call);
			List<Enchantment> enchantmentsRemove = object.directParseOrNull("enchantments_remove", call);
			modify(playersOnline, items, count, call, unlinkQuest, durabilitySet, customModelDataSet, nameSet, nameRemove, loreSet, loreAdd, loreRemove,
					enchantmentsAdd, enchantmentsRemove);
		});
		progression.completeDefault();
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("items", replacer, (List<ItemMatch> items) -> {
			Integer count = object.directParseOrElse("count", replacer, null);
			boolean unlinkQuest = object.directParseOrElse("quest_unlink", replacer, false);
			Integer durabilitySet = object.directParseOrNull("durability_set", replacer);
			Integer customModelDataSet = object.directParseOrNull("custom_model_data_set", replacer);
			String nameSet = object.directParseOrNull("name_set", replacer);
			String nameRemove = object.directParseOrNull("name_remove", replacer);
			List<String> loreSet = object.directParseOrNull("lore_set", replacer);
			List<String> loreAdd = object.directParseOrNull("lore_add", replacer);
			List<String> loreRemove = object.directParseOrNull("lore_remove", replacer);
			Map<Enchantment, Integer> enchantmentsAdd = object.directParseOrNull("enchantments_add", replacer);
			List<Enchantment> enchantmentsRemove = object.directParseOrNull("enchantments_remove", replacer);
			modify(players, items, count, null, unlinkQuest, durabilitySet, customModelDataSet, nameSet, nameRemove, loreSet, loreAdd, loreRemove,
					enchantmentsAdd, enchantmentsRemove);
		});
	}

	private void modify(List<Player> players, List<ItemMatch> items, Integer count, Replacer replacer, boolean unlinkQuest, Integer durabilitySet,
			Integer customModelDataSet, String nameSet, String nameRemove, List<String> loreSet, List<String> loreAdd, List<String> loreRemove,
			Map<Enchantment, Integer> enchantmentsAdd, List<Enchantment> enchantmentsRemove) {
		if (count == null || count == items.size()) {
			players.forEach(player -> {
				items.forEach(item -> modify(player, item, unlinkQuest, durabilitySet, customModelDataSet, nameSet, nameRemove, loreSet, loreAdd, loreRemove,
						enchantmentsAdd, enchantmentsRemove));
				player.updateInventory();
			});
		} else if (count != null && count < items.size()) {
			players.forEach(player -> {
				List<ItemMatch> plItems = CollectionUtils.asList(items);
				int c = count + 1;
				while (!plItems.isEmpty() && --c > 0) {
					ItemMatch item = plItems.remove(NumberUtils.random(0, plItems.size() - 1));
					if (modify(player, item, unlinkQuest, durabilitySet, customModelDataSet, nameSet, nameRemove, loreSet, loreAdd, loreRemove, enchantmentsAdd,
							enchantmentsRemove) == 0) {
						++c; // if we failed to take that item, keep trying for others
					}
				}
				player.updateInventory();
			});
		} else if (count != null && count > items.size()) {
			players.forEach(player -> {
				int c = count + 1;
				while (--c > 0) {
					modify(player, CollectionUtils.random(items), unlinkQuest, durabilitySet, customModelDataSet, nameSet, nameRemove, loreSet, loreAdd,
							loreRemove, enchantmentsAdd, enchantmentsRemove);
				}
				player.updateInventory();
			});
		}
	}

	private int modify(Player player, ItemMatch match, boolean unlinkQuest, Integer durabilitySet, Integer customModelDataSet, String nameSet,
			String nameRemove, List<String> loreSet, List<String> loreAdd, List<String> loreRemove, Map<Enchantment, Integer> enchantmentsAdd,
			List<Enchantment> enchantmentsRemove) {
		int modifiedCount = 0;
		for (int slot : ItemUtils.findMatchingLocations(player.getInventory(), match.getReference(), match.getCheck())) {
			ItemStack item = player.getInventory().getItem(slot);
			// unlink quest
			if (unlinkQuest) {
				item = QuestUtils.removedLinkeQuest(item);
			}
			// durability
			ItemMeta meta = item.getItemMeta();
			if (durabilitySet != null) {
				item = Compat.setDurability(item, durabilitySet);
				++modifiedCount;
			}
			// custom model data
			if (customModelDataSet != null && Version.ATLEAST_1_14) {
				meta.setCustomModelData(customModelDataSet);
				++modifiedCount;
			}
			// name
			if (nameSet != null) {
				meta.setDisplayName(nameSet.trim().isEmpty() ? null : nameSet);
				++modifiedCount;
			} else if (nameRemove != null) {
				String newName = meta.hasDisplayName() ? meta.getDisplayName().replace(nameRemove, "").trim() : null;
				meta.setDisplayName(newName.trim().isEmpty() ? null : newName);
				++modifiedCount;
			}
			// lore
			if (loreSet != null) {
				meta.setLore(loreSet.isEmpty() ? null : loreSet);
				++modifiedCount;
			} else {
				if (loreAdd != null) {
					List<String> newLore = meta.hasLore() ? CollectionUtils.asList(meta.getLore()) : new ArrayList<>();
					newLore.addAll(loreAdd);
					meta.setLore(newLore.isEmpty() ? null : newLore);
					++modifiedCount;
				} else if (loreRemove != null) {
					if (meta.hasLore()) {
						List<String> newLore = meta.getLore().stream().filter(line -> !loreRemove.stream().anyMatch(verbotten -> line.contains(verbotten)))
								.collect(Collectors.toList());
						meta.setLore(newLore.isEmpty() ? null : newLore);
						++modifiedCount;
					}
				}
			}
			// enchantments
			if (enchantmentsAdd != null) {
				enchantmentsAdd.forEach((enchantment, level) -> meta.addEnchant(enchantment, level, true /* ignore level restriction */));
			}
			if (enchantmentsRemove != null) {
				enchantmentsRemove.forEach(enchantment -> meta.removeEnchant(enchantment));
			}
			// replace item
			item.setItemMeta(meta);
			player.getInventory().setItem(slot, item);
		}
		return modifiedCount;
	}

}
