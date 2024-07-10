package com.guillaumevdn.questcreator.lib.gui.element.item.type;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.data.DataBackEnd;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.IconNeed;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolderElementGUIItemCommon;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.element.basic.ElementPointsCategory;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

/**
 * @author GuillaumeVDN
 */
public class TypePointsRanking extends GUIItemType {

	public TypePointsRanking(String id) {
		super(id, IconNeed.USELESS, CommonMats.NETHER_STAR);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGUIItem item) {
		super.doFillTypeSpecificElements(item);
		item.add(new ElementPointsCategory(item, "category", Need.required(), TextEditorQC.descriptionGuiItemPointsRankingCategory));
	}

	@Override
	public ActiveItemHolder newActive(ActiveGUI instance, ItemHolder holder, ElementGUIItem element) {
		return new ActiveItemHolderElementGUIItemCommon(instance, holder, element) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {

				PointsCategory category = element.directParseNoCatchOrThrowParsingNull("category", instance.getReplacer());

				BoardStatistics.inst().fetchValuesByPrimary(StatisticsQC.points(category), map -> {
					Replacer replacer = instance.getReplacer().cloneReplacer();
					Player player = replacer.getReplacerData().getPlayer();

					// build name/lore
					double points = map.getOrDefault(player.getUniqueId(), 0d);
					String name;
					List<String> lore;
					Set<String> placeholders;
					if (points > 0d) {
						replacer.with("{points}", () -> points).with("{plural}", () -> StringUtils.pluralize((int) Math.floor(points)))
								.with("{player}", () -> player.getName()).with("{rank}", () -> {
									List<UUID> sorted = map.entrySet().stream().map(e -> e.getKey()).sorted((a, b) -> map.get(a).compareTo(map.get(b)))
											.collect(Collectors.toList());
									return sorted.indexOf(player.getUniqueId()) + 1;
								});

						name = ConfigQC.guiRanking.getItemRankedName().directParseOrNull(replacer);
						lore = ConfigQC.guiRanking.getItemRankedLore().directParseOrNull(replacer);
						placeholders = CollectionUtils.asSetMultiple(String.class,
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemRankedName().parseGeneric().orNull()),
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemRankedLore().parseGeneric().orNull()));
					} else {
						replacer.with("{player}", () -> player.getName());

						name = ConfigQC.guiRanking.getItemUnrankedName().directParseOrNull(replacer);
						lore = ConfigQC.guiRanking.getItemUnrankedLore().directParseOrNull(replacer);
						placeholders = CollectionUtils.asSetMultiple(String.class,
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemUnrankedName().parseGeneric().orNull()),
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemUnrankedLore().parseGeneric().orNull()));
					}

					// build player head
					WorkerGCore.inst().buildPlayerHead(player, name, lore, headItem -> {
						callback.accept(headItem, placeholders, -1, null);
					});
				}, !BoardStatistics.inst().getBackEnd().equals(DataBackEnd.JSON), true);
			}

		};
	}

}
