package com.guillaumevdn.questcreator.lib.journal;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.PlaceholderReplacer;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.citizens.object.TypePlayerCitizensNPCDialog;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.ServerAction;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.ServerActionType;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.TypeServerActions;

/**
 * @author GuillaumeVDN
 */
public class JournalBuilder {

	private static final int MAX_CHARACTERS_PER_LINE = 22;
	private static final int MAX_LINES = 12;
	public static final Mat ITEM_TYPE = CommonMats.WRITTEN_BOOK;
	public static final String NBT_TAG_JOURNAL = "questcreator_journal";

	private Player player;
	private Replacer replacer;
	private UserQC user;
	private List<String> pages = new ArrayList<>();
	private List<String> currentPage = new ArrayList<>();

	public JournalBuilder(Player player, UserQC user) {
		this.player = player;
		this.replacer = Replacer.of(player);
		this.user = user;
	}

	// ----- do
	public List<String> buildPages() {
		// get entries in order
		List<ElementQuestObject> objects = new ArrayList<>();
		user.getQuestHistory().iterateElements(element -> { // first element of list is always the most recent element
			ElementModel model = ConfigQC.models.getElement(element.getModelId()).orNull();
			if (model != null) {
				element.getFollowedPath().forEach(path -> {
					ElementBranch branch = model.getBranches().getActualValue(path.getBranchId()).orNull();
					ElementQuestObject object = branch == null ? null : branch.getObjects().getActualElementValue(path.getObjectId()).orNull();
					if (object != null && object.getCompleteJournalEntry().readContains()
							&& object.getCompleteJournalEntry().getEndTypes().parse(replacer).orEmptyList().contains(element.getEndType())) {
						objects.add(object);
					}
				});
			}
		});
		// write pages
		if (objects.isEmpty()) {
			write(TextQC.textJournalEmpty.parseLine());
		} else {
			for (ElementQuestObject object : objects) {
				object.getCompleteJournalEntry().getEntryTitle().directParseAndIfPresentDo(replacer, title -> {
					String detail = object.getCompleteJournalEntry().getEntryDetail().parse(replacer).orNull();
					// no detail, just write the title
					if (detail == null || detail.isEmpty()) {
						write(title + "\n ");
					}
					// has detail
					else {
						// don't left a single title at the bottom of the page
						if (pages.size() + 1 == MAX_LINES) {
							buildPage();
						}
						// write title and detail
						replacer.with("{messages}", () -> {
							List<String> messages = new ArrayList<>();
							if (object.getType() instanceof TypeServerActions && object.directParseOrElse("complete_journal_entry_messages", replacer, false)) {
								object.parseElementAsList("actions", ServerAction.class, replacer).orEmptyList().stream()
										.filter(action -> action.getType().equals(ServerActionType.SEND_MESSAGE))
										.forEach(action -> messages.add(PlaceholderReplacer.parseAll(action.getValidArguments(), player)));
							} else if (object.getType() instanceof TypePlayerCitizensNPCDialog
									&& object.directParseOrElse("complete_journal_entry_messages", replacer, false)) {
								object.parseElementAsList("messages", String.class, replacer).orEmptyList().stream()
										.forEach(message -> messages.add(PlaceholderReplacer.parseAll(message, player)));
							}
							return messages;
						});
						write(title);
						write(replacer.parse(detail) + "\n ");
					}
				});
			}
		}
		buildPage();
		// copy
		return pages;
	}

	public ItemStack buildItem() throws Throwable {
		OfflinePlayer player = Bukkit.getOfflinePlayer(user.getUniqueId());
		Replacer replacer = Replacer.of("{player}", () -> player.getName());
		ItemStack item = ITEM_TYPE.newStack();
		BookMeta meta = (BookMeta) item.getItemMeta();
		meta.setTitle(replacer.parse(ConfigQC.journalTitle));
		meta.setAuthor(replacer.parse(ConfigQC.journalAuthor));
		meta.setPages(buildPages());
		meta.setDisplayName(replacer.parse(ConfigQC.journalName));
		meta.setLore(replacer.parse(ConfigQC.journalLore));
		item.setItemMeta(meta);
		NBTItem nbt = new NBTItem(item);
		nbt.setBoolean(NBT_TAG_JOURNAL, true);
		return nbt.getModifiedItem();
	}

	private void write(String text) {
		for (String line : StringUtils.splitLongTextMaxLength(text, MAX_CHARACTERS_PER_LINE, null)) {
			// cleanup lines
			for (String l : CollectionUtils.asList(currentPage)) {
				if (StringUtils.unformat(l).replace("\n", "").trim().isEmpty()) {
					currentPage.remove(l);
				}
			}
			// max lines : build and add current page
			if (currentPage.size() >= MAX_LINES) {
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
			pages.add(page);
			currentPage.clear();
		}
	}

}
