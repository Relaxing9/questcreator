package com.guillaumevdn.questcreator.lib.gui.element.item.type.quests;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.function.ParsingThrowableBiFunction;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.ConfirmGUI;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolderElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.IntegerPair;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.tuple.Triple;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.DetailedProgressionMode;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsText;

public class ActiveItemHolderQuests extends ActiveItemHolderElementGUIItem {

	private static final List<IntegerPair> EMPTY_LOCATIONS = new ArrayList<>();

	private List<QuestStatus> allowStatus;
	private boolean orderQuests;
	private boolean sortQuestsByStatus;
	private boolean closeGUIAfterStartingQuest;

	private ClickType clickTypeInfo;
	private ClickType clickTypeStart;
	private ClickType clickTypeStartCoop;
	private ClickType clickTypeStop;
	private ClickType clickTypeLeave;

	public ActiveItemHolderQuests(ActiveGUI instance, ItemHolder holder, ElementGUIItem element, List<QuestStatus> allowStatus, boolean orderQuests,
			boolean sortQuestsByStatus, boolean closeGUIAfterStartingQuest, ClickType clickTypeInfo, ClickType clickTypeStart, ClickType clickTypeStartCoop,
			ClickType clickTypeStop, ClickType clickTypeLeave) {
		super(instance, holder, element);
		this.allowStatus = allowStatus;
		this.orderQuests = orderQuests;
		this.sortQuestsByStatus = sortQuestsByStatus;
		this.closeGUIAfterStartingQuest = closeGUIAfterStartingQuest;
		this.clickTypeInfo = clickTypeInfo;
		this.clickTypeStart = clickTypeStart;
		this.clickTypeStartCoop = clickTypeStartCoop;
		this.clickTypeStop = clickTypeStop;
		this.clickTypeLeave = clickTypeLeave;
	}

	// ----- build
	@Override
	protected void buildItems(List<IntegerPair> locations, ItemStack itemIcon, Sound clickSound, Map<ClickType, Consumer<ClickCall>> overrideClicks,
			TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
		// user not loaded
		Player player = getInstance().getReplacer().getReplacerData().getPlayer();
		UserQC user = player == null ? null : UserQC.cachedOrNull(player);
		if (user == null) {
			return;
		}

		// parse settings
		LocationsMode mode = getElement().parseElementAs("mode", LocationsMode.class, getInstance().getReplacer())
				.orElse(LocationsMode.SAME_ITEM_ON_ALL_LOCATIONS);
		List<ElementModel> models = getElement().directParseNoCatchOrThrowParsingNull("quests", getInstance().getReplacer());

		// maybe shuffle quests
		if (!orderQuests) {
			models = CollectionUtils.asList(models);
			Collections.shuffle(models);
		}

		// determine count, to not look for too many items in the best cases
		int c = 1;
		if (mode.equals(LocationsMode.ONE_ITEM_PER_LOCATION)) {
			c = locations.size();
			if (models.size() < c) {
				c = models.size();
			}
		}
		final int count = c;

		// start searching
		List<GUIItemQuest> result = new ArrayList<>();
		Set<String> placeholders = new HashSet<>();
		WrapperInteger lowestDelay = WrapperInteger.of(ConfigQC.guiItemRefreshSecondsQuest * 20);

		ParsingThrowableBiFunction<ElementModel, QuestStatus, Boolean> process = (model, status) -> {
			Triple<GUIItemQuest, Set<String>, Integer> item = buildQuestItem(getHolder().getId() + "_" + model.getId(), model, status, EMPTY_LOCATIONS,
					clickSound, overrideClicks, itemIcon, user);
			if (item != null) {
				// add item
				result.add(item.getA());
				placeholders.addAll(item.getB());

				// has delay
				if (item.getC() > 0 && item.getC() < lowestDelay.get()) {
					lowestDelay.set(item.getC());
				}
			}
			return result.size() >= count;
		};

		// -- must sort quests by status
		if (sortQuestsByStatus) {
			List<Pair<ElementModel, QuestStatus>> awaiting = new ArrayList<>();

			// look for available quests first, and keep the calculation of other statuses for later if we don't have enough
			for (ElementModel model : models) {
				QuestStatus status = user.getQuestStatus(model, player, getInstance().getReplacer());
				if (allowStatus.contains(status)) { // ensure it can be shown in this GUI
					if (status.equals(QuestStatus.AVAILABLE)) {
						if (process.apply(model, status))
							break; // done
					} else {
						awaiting.add(Pair.of(model, status));
					}
				}
			}

			// maybe we don't have enough available quests ; sort others depending on their status, and then add missing
			if (result.size() < count) {
				awaiting.sort((a, b) -> a.getB().ordinal() - b.getB().ordinal());
				for (Pair<ElementModel, QuestStatus> other : awaiting) {
					if (process.apply(other.getA(), other.getB()))
						break; // done
				}
			}
		}
		// -- if musn't sort quests by status, just process them in order until we have enough
		else {
			for (ElementModel model : models) {
				QuestStatus status = user.getQuestStatus(model, player, getInstance().getReplacer());
				if (allowStatus.contains(status)) { // ensure it can be shown in this GUI
					if (process.apply(model, status))
						break; // done
				}
			}
		}

		// determine locations
		if (mode.equals(LocationsMode.SAME_ITEM_ON_ALL_LOCATIONS)) {
			for (GUIItemQuest item : result) {
				item.setPreferredLocations(locations);
			}
		} else if (mode.equals(LocationsMode.ONE_ITEM_PER_LOCATION)) {
			List<IntegerPair> remaining = CollectionUtils.asList(locations);
			for (GUIItemQuest item : result) {
				item.setPreferredLocations(CollectionUtils.asList(remaining.remove(0))); // won't be empty at this point, because we fixed the count related to
																							// the configured locations length
			}
		}

		// done
		callback.accept(result, placeholders, lowestDelay.get());
	}

	private Triple<GUIItemQuest, Set<String>, Integer> buildQuestItem(String itemId, ElementModel model, QuestStatus modelStatus, List<IntegerPair> locations,
			Sound clickSound, Map<ClickType, Consumer<ClickCall>> overrideClicks, ItemStack defaultItemIcon, UserQC user) throws ParsingError {

		Player player = user.getPlayer();
		if (player == null) {
			return null;
		}

		// find icon
		ItemStack itemIcon = null;

		Optional<ElementItem> specificStatusItem = model.getStatusItems().getElement(modelStatus);
		if (specificStatusItem.isPresent()) {
			itemIcon = specificStatusItem.orNull().parse(Replacer.GENERIC).orNull();
			if (itemIcon == null) {
				return null; // parsing error
			}
		}

		if (itemIcon == null && model.getAllStatusItem().readContains()) {
			itemIcon = model.getAllStatusItem().parse(Replacer.GENERIC).orNull();
			if (itemIcon == null) {
				return null; // parsing error
			}
		}

		if (itemIcon == null) {
			itemIcon = defaultItemIcon;
		}

		if (itemIcon == null) {
			// throw new ParsingError(null, "no icon found for model " + model.getId() + " in state " + modelStatus);
			// - actually just silently return null, otherwise it spams and it's annoying ; this might be the wanted behavior
			return null;
		}

		// init replacer and stuff
		Quest activeQuest = user.getCachedActiveQuest(model.getId());
		final boolean hasInformationMessage = model.getInformationMessage().readContains() && !ClickType.NONE.equals(clickTypeInfo);
		final Party soloParty = new Party(player);

		final Consumer<ClickCall> performer;
		final List<String> controls = hasInformationMessage ? CollectionUtils.asList(TextQC.guiQuestControlsInfo.parseLines()) : new ArrayList<>();
		int refreshDelay = -1;

		final Replacer replacer = getInstance().getReplacer().cloneReplacer()
				.with("{quest}", () -> model.getDisplayName().parse(soloParty).orElse(model.getId()))
				.with("{name}", () -> model.getDisplayName().parse(soloParty).orElse(model.getId()))
				.with("{description}", () -> model.getDescription().parse(soloParty).orEmptyText().parseLines())
				.with("{controls}", () -> controls.isEmpty() ? "" : TextQC.guiQuestControls.replace("{controls}", () -> controls).parseLines())
				.with("{completions}", () -> {
					int count = user.getQuestHistory().countElements(model.getId(), CollectionUtils.asList(QuestEndType.SUCCESS));
					if (count != 0) {
						int max = model.getCompletion().getMaxCompletions().parse(soloParty).orElse(-1);
						return (max <= 1 ? TextQC.guiQuestCompletionCount : TextQC.guiQuestCompletionCountGoal).replace("{count}", () -> count)
								.replace("{plural}", () -> StringUtils.pluralize(count)).replace("{max}", () -> max).parseLines();
					}
					return "";
				}).with("{last_completion}", () -> {
					QuestHistoryElement last = user.getQuestHistory().getLatestElement(model.getId(), CollectionUtils.asList(QuestEndType.SUCCESS));
					return last == null ? "" : TextQC.guiQuestCompleted.replace("{date}", () -> ConfigGCore.formatDate(last.getEnded())).parseLines();
				}).with("{cooldown}", () -> {
					Long cooldownEnd = user.getCooldownEnd(model, player, soloParty);
					if (cooldownEnd != null) {
						if (user.getQuestPools().getTokens(model, player) == 0) {
							return TextQC.guiQuestCooldownPool
									.replace("{time}", () -> StringUtils.formatDurationMillis(cooldownEnd - System.currentTimeMillis())).parseLines();
						} else {
							return TextQC.guiQuestCooldown.replace("{time}", () -> StringUtils.formatDurationMillis(cooldownEnd - System.currentTimeMillis()))
									.parseLines();
						}
					}
					return "";
				}).with("{detailed_progression}", () -> {
					if (activeQuest == null) {
						return "";
					}
					List<String> detailedProgression = QuestUtilsText.buildBranchesProgression(DetailedProgressionMode.VERBOSE, false, activeQuest);
					if (detailedProgression.isEmpty()) {
						return "";
					}
					return TextQC.guiQuestDetailedProgression.replace("{detailed_progression}", () -> detailedProgression).parseLines();
				}).with("{detailed_errors}", () -> {
					if (!modelStatus.equals(QuestStatus.UNAVAILABLE)) {
						return "";
					}
					return TextQC.guiQuestDetailedErrors.replace("{detailed_errors}", () -> {
						PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, model, soloParty);
						return result.isValid() ? "" /* #1649 */ : StringUtils.splitLongText(result.buildErrors(), 75);
					}).parseLines();
				});

		// -------------------- progress

		if (modelStatus.equals(QuestStatus.PROGRESS)) {

			boolean canStop = !ClickType.NONE.equals(clickTypeStop) && activeQuest.getLeader().equals(player.getUniqueId())
					&& PermissionQC.inst().questcreatorGuiStop.has(player) && PermissionQC.inst().questcreatorQuestStop.has(player)
					&& activeQuest.getModel().getAllowLeaderStop().parse(activeQuest).orElse(false);
			boolean canLeave = !ClickType.NONE.equals(clickTypeLeave) && !activeQuest.getLeader().equals(player.getUniqueId())
					&& PermissionQC.inst().questcreatorQuestLeave.has(player) && activeQuest.getPlayers().size() > activeQuest.getModel().getMinActivePlayers()
							.parse(activeQuest).orElse(activeQuest.getPlayers().size());

			// replace quest placeholders
			replacer.with(activeQuest);

			// replace players
			replacer.with("{players}", () -> {
				if (activeQuest.getPlayers().size() == 1) {
					return "";
				}
				return TextQC.guiQuestCoopPlayers
						.replace("{players}", () -> activeQuest.getPlayers().stream().filter(pl -> !pl.equals(activeQuest.getLeader()))
								.map(pl -> Bukkit.getOfflinePlayer(pl).getName()).collect(Collectors.toList()))
						.replace("{leader}",
								() -> player.getUniqueId().equals(activeQuest.getLeader()) ? TextQC.guiQuestCoopLeader.parseLine()
										: TextQC.guiQuestCoopNotLeader.replace("{leader}", () -> Bukkit.getOfflinePlayer(activeQuest.getLeader()).getName())
												.parseLine())
						.parseLines();
			});

			// replace controls
			if (canStop)
				controls.addAll(TextQC.guiQuestControlsStop.parseLines());
			if (canLeave)
				controls.addAll(TextQC.guiQuestControlsLeave.parseLines());

			// set performer
			performer = call -> {
				if (hasInformationMessage && call.getType().equals(clickTypeInfo)) {
					model.getInformationMessage().parse(activeQuest).ifPresentDo(text -> text.replace(activeQuest).send(player));
				}
				// stop click
				else if (canStop && call.getType().equals(clickTypeStop)) {
					Runnable goBack = () -> call.getGUI().refillAndOpenFor(call.getClicker(), call);
					ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmStopQuest, player, TextQC.guiConfirmLoreStopQuest,
							Replacer.of("{quest}", () -> model.getDisplayName().parse(activeQuest)), () -> {
								QuestUtilsFlowStop.attemptStop(activeQuest, QuestStopCause.GUI);
								goBack.run();
							}, goBack);
				}
				// leave click
				else if (canLeave && call.getType().equals(clickTypeLeave)) {
					Runnable goBack = () -> call.getGUI().refillAndOpenFor(call.getClicker(), call);
					if (activeQuest.getPlayers().size() > activeQuest.getModel().getMinActivePlayers().parse(activeQuest)
							.orElse(activeQuest.getPlayers().size())) { // just recheck the players here
						ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmLeaveCoopQuest, player, TextQC.guiConfirmLoreLeaveCoopQuest,
								Replacer.of("{quest}", () -> model.getDisplayName().parse(activeQuest)), () -> {
									QuestUtilsFlowStop.attemptLeave(activeQuest, player.getUniqueId());
									goBack.run();
								}, goBack);
					}
				}
			};
		}

		// -------------------- available

		else if (modelStatus.equals(QuestStatus.AVAILABLE)) {

			// replace controls
			if (PermissionQC.inst().questcreatorGuiStart.has(player)) {
				if (!ClickType.NONE.equals(clickTypeStart) && QuestUtilsFlowStart.canStartSolo(player, model))
					controls.addAll(TextQC.guiQuestControlsStart.parseLines());
				if (!ClickType.NONE.equals(clickTypeStartCoop) && QuestUtilsFlowStart.canStartCoop(player, model))
					controls.addAll(TextQC.guiQuestControlsStartCoop.parseLines());
			}

			// set performer
			performer = call -> {
				// information click
				if (hasInformationMessage && call.getType().equals(clickTypeInfo)) {
					model.getInformationMessage().parse(replacer).ifPresentDo(text -> text.send(call.getClicker()));
				}
				// start click
				else if (call.getType().equals(clickTypeStart)) {
					if (!QuestUtilsFlowStart.canStartSolo(player, model)) {
						return;
					}
					Runnable goBack = () -> call.getGUI().refillAndOpenFor(call.getClicker(), call);
					ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmStartQuest, player, TextQC.guiConfirmLoreStartQuest,
							Replacer.of("{quest}", () -> model.getDisplayName().parse(replacer)), () -> {
								boolean started = QuestUtilsFlowStart.attemptStartOrNotifyErrors(model, soloParty,
										PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, QuestStartCause.GUI);
								if (started && closeGUIAfterStartingQuest) {
									player.closeInventory();
								} else {
									goBack.run();
								}
							}, goBack);
				}
				// coop start click
				else if (model.getMaxPlayers().parse(replacer).orElse(1) > 1 && call.getType().equals(clickTypeStartCoop)) {
					if (!QuestUtilsFlowStart.canStartCoop(player, model)) {
						return;
					}
					Runnable goBack = () -> call.getGUI().refillAndOpenFor(call.getClicker(), call);
					ConfirmGUI.performOrConfirm(QuestCreator.inst(), ConfigQC.guiConfirmStartCoopQuest, player, TextQC.guiConfirmLoreStartCoopQuest,
							Replacer.of("{quest}", () -> model.getDisplayName().parse(replacer)), () -> {
								boolean started = QuestUtilsFlowStart.attemptInitCoopOrNotifyErrors(model, PartyUtils.getPartyOrSolo(player),
										QuestStartCause.GUI);
								if (!started) {
									goBack.run(); // reopen GUI if couldn't start (no coop GUI will open then)
								}
							}, goBack);
				}
			};
		}

		// -------------------- cooldown

		else if (modelStatus.equals(QuestStatus.COOLDOWN)) {

			// build performer
			refreshDelay = ConfigQC.guiItemRefreshSecondsQuestCooldown * 20;
			performer = call -> {
				if (hasInformationMessage && call.getType().equals(clickTypeInfo)) {
					model.getInformationMessage().parse(replacer).ifPresentDo(text -> text.send(replacer));
				}
			};
		}

		// -------------------- unavailable

		else if (modelStatus.equals(QuestStatus.UNAVAILABLE)) {

			// build performer
			performer = call -> {
				if (hasInformationMessage && call.getType().equals(clickTypeInfo)) {
					model.getInformationMessage().parse(replacer).ifPresentDo(text -> text.send(replacer));
				}
			};
		}

		// -------------------- complete

		else if (modelStatus.equals(QuestStatus.COMPLETED)) {

			// build performer
			performer = call -> {
				if (hasInformationMessage && call.getType().equals(clickTypeInfo)) {
					model.getInformationMessage().parse(replacer).ifPresentDo(text -> text.send(replacer));
				}
			};

		}

		// --------------------

		else {
			throw new IllegalStateException("invalid status " + modelStatus); // never happening :inspepector:
		}

		// done
		Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
		itemIcon = replacer.parse(itemIcon);

		return Triple.of(new GUIItemQuest(model, modelStatus, itemId, locations, itemIcon, clickSound, overrideClicks, performer), placeholders, refreshDelay);
	}

}
