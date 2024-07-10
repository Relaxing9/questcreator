package com.guillaumevdn.questcreator.lib.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.data.BoardStatistics;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.data.DataBackEnd;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.statistic.StatisticsQC;

/**
 * @author GuillaumeVDN
 */
public class RankingGUIInstance extends ActiveExtraElementGUI {

	private PointsCategory category;
	private Map<UUID, Double> stats;

	public RankingGUIInstance(PointsCategory category, Map<UUID, Double> stats, Replacer replacer) {
		super(ConfigQC.guiRanking, replacer, Option.DONT_UNREGISTER_ON_CLOSE);
		this.category = category;
		this.stats = stats;
		setAsyncInit();
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();

		WrapperInteger rankWrapper = WrapperInteger.of(0);
		WrapperInteger pageWrapper = WrapperInteger.of(0);
		WrapperInteger slotWrapper = WrapperInteger.of(-1);

		List<Integer> takenSlots = getElement().getContents().stream().filter(item -> item.getPersistent().parse(getReplacer()).orElse(false))
				.flatMap(item -> item.parseLocations(getReplacer()).stream().map(loc -> loc.getB())).collect(Collectors.toList());
		List<Integer> freeSlots = NumberUtils.rangeStream(0, getType().getRegularItemSlotsEnd()).filter(slot -> !takenSlots.contains(slot)).sorted()
				.collect(Collectors.toList());

		if (!freeSlots.isEmpty()) {
			stats.entrySet().stream().map(entry -> Pair.of(Bukkit.getOfflinePlayer(entry.getKey()), entry.getValue()))
					.filter(pair -> pair.getA() != null && pair.getB() > 0d).sorted((a, b) -> -a.getB().compareTo(b.getB())).collect(Collectors.toList())
					.forEach(pair -> {
						int rank = rankWrapper.alter(1);

						// calculate position
						for (;;) {
							slotWrapper.alter(1);

							if (slotWrapper.get() > 44) {
								slotWrapper.set(0);
								pageWrapper.alter(1);
								break;
							}

							if (freeSlots.contains(slotWrapper.get())) {
								break;
							}
						}

						int page = pageWrapper.get();
						int slot = slotWrapper.get();

						// build name/lore
						Replacer replacer = Replacer.of("{points}", () -> pair.getB())
								.with("{plural}", () -> StringUtils.pluralize((int) Math.floor(pair.getB())))
								.with("{player}", () -> pair.getA().getName() == null ? "Some dude" : pair.getA().getName()).with("{rank}", () -> rank)
								.with("{category}", () -> category.getName());

						String name = ConfigQC.guiRanking.getItemRankedName().directParseOrNull(replacer);
						List<String> lore = ConfigQC.guiRanking.getItemRankedLore().directParseOrNull(replacer);
						Set<String> placeholders = CollectionUtils.asSetMultiple(String.class,
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemRankedName().parseGeneric().orNull()),
								StringUtils.getPlaceholders(ConfigQC.guiRanking.getItemRankedLore().parseGeneric().orNull()));

						// build player head
						more.add(new ItemHolder("player_" + pair.getA().getUniqueId()) {

							@Override
							public ActiveItemHolder newActive(ActiveGUI instance) {
								return new ActiveItemHolder(instance, this) {

									@Override
									protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
										WorkerGCore.inst().buildPlayerHead(pair.getA(), name, lore, headItem -> {
											GUIItem item = new GUIItem(getId(), CollectionUtils.asList(IntegerPair.of(page, slot)), headItem);
											callback.accept(CollectionUtils.asList(item), placeholders, null);
										});
									}

								};
							}

						});
					});
		}

		return more;
	}

	// ----- valuesCache
	private static RWWeakHashMap<PointsCategory, RankingGUIInstance> cache = new RWWeakHashMap<>(1, 1f);

	public static void open(PointsCategory category, Player player, ClickCall fromCall) {
		// cached
		RankingGUIInstance instance = cache.get(category);
		if (instance != null) {
			instance.openFor(player, fromCall);
		}
		// create new
		else {
			BoardStatistics.inst().fetchValuesByPrimary(StatisticsQC.points(category), map -> {
				QuestCreator.inst().operateSync(() -> {
					RankingGUIInstance inst = new RankingGUIInstance(category, map, Replacer.of(player));
					cache.put(category, inst);
					inst.openFor(player, fromCall);
				});
			}, !BoardStatistics.inst().getBackEnd().equals(DataBackEnd.JSON), true);
		}
	}

	public static void refreshAll() {
		cache.forEach((__, gui) -> gui.deactivate(true));
		cache.clear();
	}

}
