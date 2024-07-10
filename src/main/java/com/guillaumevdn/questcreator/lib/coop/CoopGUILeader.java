package com.guillaumevdn.questcreator.lib.coop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;

/**
 * @author GuillaumeVDN
 */
public class CoopGUILeader extends ActiveExtraElementGUI {

	private Coop coop;

	public CoopGUILeader(Coop coop) {
		super(ConfigQC.guiCoopLeader, coop, null, Option.DONT_UNREGISTER_ON_CLOSE);
		this.coop = coop;

		addItem(new ExtraElementGUIItemHolder(ConfigQC.guiCoopLeader.getItemDisband()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					CoopUtils.quitCoop(coop.getParty().getLeader(), null);
				});
			}

		});

		addItem(new ExtraElementGUIItemHolder(ConfigQC.guiCoopLeader.getItemInvite()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					WorkerGCore.inst().awaitChat(call.getClicker(), TextQC.messageCoopInvite, msg -> {
						Player pl = Bukkit.getPlayer(msg);
						if (pl == null) {
							TextGeneric.messageInvalidPlayer.replace("{value}", () -> msg).send(coop.getParty().getLeader());
						} else {
							if (coop.getParty().getCoop().contains(pl) || !coop.getInvited().add(pl.getUniqueId())) {
								TextQC.messageCoopInviteAlreadyThereLeader.replace("{player}", () -> pl.getName()).send(coop.getParty().getLeader());
							} else {
								TextQC.messageCoopInvited.replace("{leader}", () -> coop.getParty().getLeader().getName())
										.replace("{quest}", () -> coop.getModel().getDisplayName().parse(coop).orNull()).send(pl);
								TextQC.messageCoopInvitedLeader.replace("{player}", () -> pl.getName()).send(coop.getParty().getLeader());
							}
						}
						openFor(call.getClicker(), call);
					}, () -> openFor(call.getClicker(), call));
				});
			}

		});

		addItem(new ExtraElementGUIItemHolder(ConfigQC.guiCoopLeader.getItemStart()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					CoopUtils.attemptToStart(coop);
				});
			}

		});
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();
		addPlayersHolders(coop, this, more);
		return more;
	}

	public static void addPlayersHolders(Coop coop, ActiveExtraElementGUI gui, Collection<ItemHolder> contents) {
		// leader
		Player leader = coop.getParty().getLeader();
		contents.add(new ItemHolder("player_" + leader.getName()) {

			@Override
			public ActiveItemHolder newActive(ActiveGUI instance) {
				return new ActiveItemHolder(instance, this) {

					@Override
					protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
						Replacer replacer = instance.getReplacer().cloneReplacer().with("{player}", () -> leader.getName());
						String itemName = ConfigQC.guiCoopCoop.getItemPlayerLeaderName().parse(replacer).orNull();
						List<String> itemLore = ConfigQC.guiCoopCoop.getItemPlayerLeaderLore().parse(replacer).orNull();

						Set<String> placeholders = CollectionUtils.asSetMultiple(String.class, StringUtils.getPlaceholders(itemName),
								StringUtils.getPlaceholders(itemLore));

						WorkerGCore.inst().buildPlayerHead(leader, itemName, itemLore, headItem -> {
							GUIItem item = new GUIItem(getId(), headItem, null);
							callback.accept(CollectionUtils.asList(item), placeholders, -1);
						});
					}

				};
			}

		});

		// coop players
		coop.getParty().getCoop().forEach(pl -> {
			contents.add(new ItemHolder("player_" + pl.getName()) {

				@Override
				public ActiveItemHolder newActive(ActiveGUI instance) {
					return new ActiveItemHolder(instance, this) {

						@Override
						protected void buildItems(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
							Replacer replacer = instance.getReplacer().cloneReplacer().with("{player}", () -> pl.getName());
							String itemName = ConfigQC.guiCoopCoop.getItemPlayerCoopName().parse(replacer).orNull();
							List<String> itemLore = ConfigQC.guiCoopCoop.getItemPlayerCoopLore().parse(replacer).orNull();

							Set<String> placeholders = CollectionUtils.asSetMultiple(String.class, StringUtils.getPlaceholders(itemName),
									StringUtils.getPlaceholders(itemLore));

							WorkerGCore.inst().buildPlayerHead(leader, itemName, itemLore, headItem -> {
								GUIItem item = new GUIItem(getId(), headItem, call -> {
									CoopUtils.attemptToKickCoop(coop, pl);
									gui.refill();
								});
								callback.accept(CollectionUtils.asList(item), placeholders, -1);
							});
						}

					};
				}

			});
		});
	}

}
