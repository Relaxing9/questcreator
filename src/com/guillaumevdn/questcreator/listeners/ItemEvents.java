package com.guillaumevdn.questcreator.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.event.PlayerCraftedItemsEvent;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ItemEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerPickupItemEvent event) {
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getItem().getItemStack())) {
			event.setCancelled(true);
			event.getItem().remove();
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void eventMonitor(PlayerPickupItemEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerDropItemEvent event) {
		// quest journal
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getItemDrop().getItemStack())) {
			event.setCancelled(true);
			return;
		}

		// linked quest item
		// TODO : add an option that allows the item to be dropped if there's a certain quest object active ?
		Player player = event.getPlayer();
		ItemStack item = event.getItemDrop().getItemStack();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.isItemLinked(item)) {
				event.setCancelled(true);
				player.updateInventory();
				QCLocale.MSG_QUESTCREATOR_CANTABANDONITEM.send(player);
				return;
			}
		}

		// progress quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void event(PlayerCraftedItemsEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EnchantItemEvent event) {
		// linked quest item
		// TODO : add an option that allows the item to be dropped if there's a certain quest object active ?
		Player player = event.getEnchanter();
		ItemStack item = event.getItem();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.isItemLinked(item)) {
				event.setCancelled(true);
				player.updateInventory();
				QCLocale.MSG_QUESTCREATOR_CANTMODIFYITEM.send(player);
				return;
			}
		}

		// progress quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getEnchanter(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(FurnaceExtractEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerItemConsumeEvent event) {
		// linked quest item
		// TODO : add an option that allows the item to be dropped if there's a certain quest object active ?
		Player player = event.getPlayer();
		ItemStack item = event.getItem();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.isItemLinked(item)) {
				event.setCancelled(true);
				player.updateInventory();
				QCLocale.MSG_QUESTCREATOR_CANTMODIFYITEM.send(player);
				return;
			}
		}

		// progress quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

}
