package com.guillaumevdn.questcreator.util;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.BookMeta.Generation;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;

public class JournalUtils {

	// static fields
	private static final int MAX_CHARACTERS_PER_LINE = 18;
	private static final int MAX_LINES = 10;

	// base
	private String itemName;
	private List<String> itemLore;

	public JournalUtils() {
		this.itemName = QCLocale.MISC_QUESTCREATOR_JOURNALITEM.getLine();
		this.itemLore = QCLocale.MISC_QUESTCREATOR_JOURNALITEMLORE.getLines();
	}

	// methods
	public boolean isJournal(ItemStack item) {
		return item != null && Mat.from(item).equals(Mat.WRITTEN_BOOK) && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(itemName);
	}

	public boolean has(Player player) {
		return isJournal(player.getInventory().getItem(QuestCreator.inst().getQuestJournalHotbarSlot()));
	}

	public void remove(Player player) {
		ItemStack it = player.getInventory().getItem(QuestCreator.inst().getQuestJournalHotbarSlot());
		if (isJournal(it)) {
			player.getInventory().setItem(QuestCreator.inst().getQuestJournalHotbarSlot(), null);
			player.updateInventory();
		}
	}

	public void give(Player player) {
		// build item
		ItemStack journal = Mat.WRITTEN_BOOK.getNewCurrentStack();
		BookMeta meta = (BookMeta) journal.getItemMeta();
		meta.setTitle(Utils.unformat(itemName));
		meta.setAuthor(player.getName());
		meta.setPages(buildJournalPages(player));
		meta.setGeneration(Generation.ORIGINAL);
		meta.setDisplayName(itemName);
		meta.setLore(itemLore);
		journal.setItemMeta(meta);
		// copy or drop item on slot if not a quest journal
		ItemStack it = player.getInventory().getItem(QuestCreator.inst().getQuestJournalHotbarSlot());
		if (it != null && !Mat.from(it).isAir() && !isJournal(it)) {
			if (player.getInventory().firstEmpty() == -1) {
				player.getWorld().dropItem(player.getEyeLocation(), it);
			} else {
				player.getInventory().setItem(player.getInventory().firstEmpty(), it);
			}
		}
		// give book
		player.getInventory().setItem(QuestCreator.inst().getQuestJournalHotbarSlot(), journal);
		player.updateInventory();
	}

	// build utils
	private List<String> currentPages = null;
	private List<String> currentPage = null;

	public List<String> buildJournalPages(Player player) {
		currentPages = new ArrayList<String>();
		currentPage = new ArrayList<String>();
		List<JournalEntry> entries = QCUser.get(player).getJournal();
		if (entries.isEmpty()) {
			write(QCLocale.MSG_QUESTCREATOR_JOURNALEMPTY.getLine());
		} else {
			for (JournalEntry entry : entries) {
				// no detail, just write the title
				if (entry.getDetail() == null || entry.getDetail().isEmpty()) {
					write(entry.getTitle() + "\n ");
				}
				// has detail
				else {
					// don't left a single title at the bottom of the page
					if (currentPages.size() + 1 == MAX_LINES) {
						buildPage();
					}
					// write title and detail
					write(entry.getTitle());
					write(entry.getDetail() + "\n ");
				}
			}
		}
		buildPage();
		// copy
		List<String> pages = Utils.asList(currentPages);
		// clear current
		currentPages = null;
		currentPage = null;
		// return
		return pages;
	}

	private void write(String text) {
		for (String line : Utils.separateSentence(text, MAX_CHARACTERS_PER_LINE, "")) {
			// cleanup lines
			for (String l : Utils.asList(currentPage)) {
				if (Utils.unformat(l).replace("\n", "").isEmpty()) {
					currentPage.remove(l);
				}
			}
			// max lines : build and add current page
			if (currentPage.size() == MAX_LINES) {
				buildPage();
			}
			// add line to current page
			currentPage.add(line);
		}
	}

	private void buildPage() {
		if (!currentPage.isEmpty()) {
			// build
			String page = "";
			for (String pageLine : currentPage) {
				page += pageLine + "\n";
			}
			currentPages.add(page);
			currentPage.clear();
		}
	}

}
