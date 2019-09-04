package com.guillaumevdn.questcreator.module.gui;

import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.ClickeableItem;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.Wrapper;
import com.guillaumevdn.gcore.lib.util.collection.SortedMap;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;

public class RankingGUI extends GUI {

	// fields and constructor
	public RankingGUI(final Player who, final String pointsCategory) {
		super(QuestCreator.inst(),
				QuestCreator.inst().getConfiguration().getString("gui.ranking_gui.name", "Ranking").replace("{category}", QuestCreator.inst().getConfiguration().getString("quest_points_category_names." + pointsCategory, pointsCategory)),
				QuestCreator.inst().getConfiguration().getInt("gui.ranking.size", 54), GUI.SLOTS_0_TO_44);

		// get stats
		final SortedMap<UUID, Integer> points = new SortedMap<>(SortedMap.Type.VALUE_SORTED, SortedMap.Order.NATURAL);
		String statName = "questcreator_points_" + pointsCategory;
		Map<String, Integer> raw = GCore.inst().getData().getStatistics().getAll(statName);
		raw.forEach((rawPlayer, amount) -> {
			UserInfo user = UserInfo.fromString(rawPlayer);
			if (user.isCurrentProfile()) {
				points.put(user.getUniqueId(), amount);
			}
		});

		// add self
		if (!points.containsKey(who.getUniqueId())) {
			points.put(who.getUniqueId(), GCore.inst().getData().getStatistics().get(statName, new UserInfo(who)));
		}

		// get self ranking
		final int whoRanking = points.indexOf(who.getUniqueId()) + 1;
		Wrapper<Integer> whoPageIndex = new Wrapper<Integer>(-1);

		// add icons
		Wrapper<Integer> index = new Wrapper<Integer>(0);
		points.forEach((uuid, amount) -> {
			index.setValue(index.getValue() + 1);
			OfflinePlayer player = Utils.getOfflinePlayer(uuid);
			String name = player == null ? null : player.getName();
			if (name != null && !name.equals("null")) {
				ClickeableItem item = new ClickeableItem(GUI.getPlayerHead(-1, "player_" + name, uuid.equals(who.getUniqueId()) ? "§6§l" : "§6", name, QCLocale.GUI_QUESTCREATOR_RANKINGITEMLORE.getLines("{ranking}", index, "{points}", amount)));
				setRegularItem(item);
				if (uuid.equals(who.getUniqueId())) {
					whoPageIndex.setValue(item.getPageIndex());
				}
			}
		});

		// add who page item
		ItemData item = QuestCreator.inst().getConfiguration().getItem("gui.ranking_gui.item_self_page");
		if (item != null && item.getType() != null && item.getType().exists() && whoRanking != -1 && whoPageIndex.getValue() != -1 && getPages().size() > 1) {
			setPersistentItem(new ClickeableItem(new ItemData(item.getId(), item.getSlot(), item.getItemStack("{ranking}", whoRanking))) {
				@Override
				public void onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
					if (pageIndex != whoPageIndex.getValue()) {
						open(player, whoPageIndex.getValue());
					}
				}
			});
		}
	}

}
