package com.guillaumevdn.questcreator.lib.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.api.BranchStartEvent;
import com.guillaumevdn.questcreator.api.QuestStartEvent;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchUtilsFlow;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.coop.Coop;
import com.guillaumevdn.questcreator.lib.coop.CoopUtils;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalBranch;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalModel;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalQuestObject;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsFlowStart {

	// ----------------------------------------------------------------------------------------------------
	// ----- Can start
	// ----------------------------------------------------------------------------------------------------

	public static boolean canStartSolo(Player player, ElementModel model) {
		if (!PermissionQC.inst().questcreatorGuiStart.has(player)) { // check permission
			return false;
		}
		if (!QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, model, new Party(player)).isValid()) { // check if he can actually
																																	// start it
			return false;
		}
		return true;
	}

	public static boolean canStartCoop(Player player, ElementModel model) {
		Party party = PartyUtils.getPartyOrSolo(player); // either get the existing party (guild or whatever), and if there's none, still allow trying in a solo
															// party !
		if (party == null || !party.isLeader(player) || WorkerQC.inst().getCoop(player) != null) { // check party, make sure he's leader and not in a coop
																									// already
			return false;
		}
		if (!PermissionQC.inst().questcreatorGuiStart.has(player) || model.getMaxPlayers().parse(party).orElse(1) == 1) { // check permission and coop quest
			return false;
		}
		if (!QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_INIT_COOP, model, party).isValid()) { // check if he can actually start it
			return false;
		}
		return true;
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- Auto start
	// ----------------------------------------------------------------------------------------------------

	private static RWWeakHashMap<Player, RWWeakHashMap<ElementActivator, Long>> autoActivatorsDelays = new RWWeakHashMap<>(5, 1f);

	public static void autoStartQuests(Player player) {
		UserQC.forCached(player, user -> {
			Replacer replacer = Replacer.justPlayer(player);
			Map<ElementActivator, Set<ElementModel>> cache = WorkerQC.inst().getAutoActivatorsCache(player);
			if (cache != null) {
				cache.forEach((activator, models) -> {
					WorkerQC.inst().logSpam(null, null, player, () -> "Checking auto activator " + activator.getId() + ", models " + models);
					try {
						// delay
						Long delay = activator.getElementAs("delay", ElementDuration.class).parse(replacer).orNull();
						if (delay != null) {
							long last = autoActivatorsDelays.computeIfAbsent(player, __ -> new RWWeakHashMap<>(5, 1f)).computeIfAbsent(activator,
									__ -> System.currentTimeMillis());
							if (System.currentTimeMillis() - last < delay) {
								WorkerQC.inst().logSpam(null, null, player,
										() -> "> Invalid delay (" + (System.currentTimeMillis() - last) + " < " + delay + ")");
								return;
							}
							autoActivatorsDelays.get(player).put(activator, System.currentTimeMillis());
						}
						// check models
						models.forEach(model -> {
							WorkerQC.inst().logSpam(null, null, player, () -> "> Checking model " + model.getId());
							// already active
							if (user.getActiveQuest(model.getId()) != null) {
								WorkerQC.inst().logSpam(null, null, player, () -> ">> Already active");
								return;
							}
							// auto
							if (activator.getType().equals(ActivatorTypes.inst().AUTO)) {
								WorkerQC.inst().logSpam(null, null, player, () -> ">> Attempting AUTO");
								attemptAutoStartQuest(model, activator, player);
							}
							// position
							else if (activator.getType().equals(ActivatorTypes.inst().POSITION)) {
								WorkerQC.inst().logSpam(null, null, player, () -> ">> Attempting POSITION");
								activator.directParseAndIfPresentDo("position", replacer, (Position position) -> {
									if (position.match(player)) {
										attemptAutoStartQuest(model, activator, player);
									}
								});
							}
						});
					} catch (Throwable error) {
						if (error.getMessage() == null || !error.getMessage().toLowerCase().contains("async")) {
							error.printStackTrace(); // ignore async catchers for POSITION activators
							WorkerQC.inst().logSpam(null, null, player, () -> "> Error : " + error.getClass().getName() + ", " + error.getMessage());
						}
					}
				});
			}
		});
	}

	private static void attemptAutoStartQuest(ElementModel model, ElementActivator activator, Player player) {
		QuestCreator.inst().operateSync(() -> {
			Party party = new Party(player);
			PreconditionsCheckResult r = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_ACTIVATOR_AUTO_START, model, party);
			WorkerQC.inst().logSpam(null, null, player,
					() -> "Attempting auto-start " + model.getId() + " from activator " + activator.getId() + ", result " + r.getResult());
			if (r.getResult().equals(PreconditionsCheckResult.Result.VALID)) {
				doStartQuest(model, party, QuestStartCause.ACTIVATOR_AUTO);
			}
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- Attempt start
	// ----------------------------------------------------------------------------------------------------

	public static boolean attemptStartOrNotifyErrors(ElementModel model, Party party, PreconditionsContext preconditionsContext, QuestStartCause cause) {
		PreconditionsCheckResult result = QuestUtilsPreconditions.check(preconditionsContext, model, party);
		if (result.isValid()) {
			QuestUtilsFlowStart.doStartOrQueueQuest(model, party, cause);
			return true;
		} else {
			WorkerQC.inst().logSpam(null, null, party.getLeader(), () -> "Attempted to start " + model.getId() + ", result " + result.getResult()
					+ (result.getParty().isCoop() ? ", at fault " + result.getAtFault() : "") + ", errors : " + result.buildErrors());
			result.sendErrors(false);
			return false;
		}
	}

	public static boolean attemptInitCoopOrNotifyErrors(ElementModel model, Party party, QuestStartCause cause) {
		// already a coop with all those players
		Coop coop = WorkerQC.inst().getCoop(party);
		if (coop != null) {
			coop.getGuiLeader().openFor(party.getLeader(), null);
			return false;
		}
		// check if can init coop
		PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_INIT_COOP, model, party);
		if (result.isValid()) {
			// one of the players is already in a coop
			for (Player player : party.getAllPlayers()) {
				coop = WorkerQC.inst().getCoop(player);
				if (coop != null) {
					TextQC.messageCoopCreateAlreadyCoop.replace("{player}", () -> player.getName()).send(party.getAllPlayers());
					return false;
				}
			}
			// create coop
			WorkerQC.inst().createCoop(party, model, cause);
			return true;
		} else {
			result.sendErrors(false);
			return false;
		}
	}

	// ----------------------------------------------------------------------------------------------------
	// ----- Do start
	// ----------------------------------------------------------------------------------------------------

	public static void doStartOrQueueQuest(ElementModel model, Party party, QuestStartCause cause) {
		PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_MUST_START_OR_QUEUE, model, party);
		if (result.getResult().equals(PreconditionsCheckResult.Result.VALID)) {
			doStartQuest(model, party, cause);
		} else if (result.getResult().equals(PreconditionsCheckResult.Result.VALID_FOR_QUEUE)) {
			// there's already a queue with all those players
			QueuedQuest quest = WorkerQC.inst().getQueuedQuest(party);
			if (quest != null) {
				if (!quest.getModel().equals(model)) {
					TextQC.messageQueueCreateCantMultiple.send(party.getAllPlayers());
				} else {
					quest.remindPosition();
				}
				return;
			}
			// one of the players is already in a queue
			for (Player player : party.getAllPlayers()) {
				quest = WorkerQC.inst().getQueuedQuest(player);
				if (quest != null) {
					TextQC.messageQueueCreateAlreadyCoop.replace("{player}", () -> player.getName()).send(party.getAllPlayers());
					return;
				}
			}
			// queue quest
			WorkerQC.inst().queueQuest(quest = new QueuedQuest(model, party, cause, 0));
			quest.remindPosition();
		} else {
			throw new IllegalStateException("Start/queue preconditions check returned illegal result " + result);
		}
	}

	public static Quest doStartQuest(ElementModel model, Party party, QuestStartCause cause) {
		CoopUtils.quitCoop(party, model);
		return doStartQuest(model, new Quest(model.getId(), party.getLeader().getUniqueId(), PlayerUtils.getUniqueIds(party.getCoop()), cause));
	}

	public static Quest doStartQuest(ElementModel model, OfflinePlayer player, QuestStartCause cause) {
		if (player.isOnline()) {
			return doStartQuest(model, new Party(player.getPlayer()), cause);
		}
		return doStartQuest(model, new Quest(model.getId(), player.getUniqueId(), new ArrayList<>(), cause));
	}

	private static Quest doStartQuest(ElementModel model, Quest quest) {
		// init and register quest
		BoardQuests.inst().putValue(quest.getUniqueId(), quest, null, true);
		LogUtils.log(LogType.QUEST_STARTED, quest);

		// init model variables with their default values
		model.getModelVariables().parse(quest).orEmptyMap().forEach((var, value) -> quest.setModelVariable(var, value));

		// start notify
		model.getStartNotify().sendAll(quest.getOnlinePlayers(), quest);

		// init and start branches
		for (ElementBranch branchElement : model.getBranches().getActualValues()) {
			if (branchElement.getStartsDirectly().parse(quest).orElse(false)) {
				QuestUtilsFlowStart.startBranch(quest, branchElement, null);
			}
		}

		// take start conditions
		List<Player> online = quest.getOnlinePlayers();
		model.getConditionsStartRestriction().takeIfNeededAndSupported(online, quest, quest);

		// take group start conditions
		Map<ElementModel, Set<ElementGroup>> cache = WorkerQC.inst().getModelsGroupsCache(quest.getReplacerData().getPlayer());
		Set<ElementGroup> groups = cache == null ? null : cache.get(quest.getModel());
		if (groups != null) {
			groups.forEach(group -> group.getConditionsStartRestriction().takeIfNeededAndSupported(online, quest, quest));
		}

		// process users
		quest.getPlayers().forEach(player -> {
			UserQC.process(player, user -> { // won't be unloaded if already present
				// set active quest
				if (player.equals(quest.getLeader())) {
					user.setActiveQuestLeader(model.getId(), quest.getUniqueId());
				} else {
					user.setActiveQuestCoop(quest.getUniqueId(), model.getId());
				}
				// alter tokens
				user.getQuestPools().alterActualTokens(user, model.getId(), -1);
			});
		});

		// done
		Bukkit.getPluginManager().callEvent(new QuestStartEvent(quest));
		return quest;
	}

	public static FunctionalQuest doStartQuest(Player player, ElementFunctionalModel model) {
		// init and register quest
		FunctionalQuest quest = new FunctionalQuest(player, model);
		WorkerQC.inst().addFunctionalQuest(quest);
		LogUtils.log(LogType.QUEST_FUNCTIONAL_STARTED, quest);
		// init and start branches
		for (ElementFunctionalBranch branchElement : model.getBranches().values()) {
			if (branchElement.getStartsDirectly().parse(quest).orElse(false)) {
				QuestUtilsFlowStart.startBranch(quest, branchElement);
			}
		}
		// done
		Bukkit.getPluginManager().callEvent(new QuestStartEvent(quest));
		return quest;
	}

	public static Branch startBranch(Quest quest, ElementBranch branchElement, UUID individual) {
		QuestObjectNode firstObject = branchElement.getStartsAt().parse(quest).orNull();
		if (firstObject == null) {
			quest.fastFail(QuestStopCause.INVALID_BRANCH,
					"couldn't find start object for branch '" + branchElement.getId() + "' in model '" + quest.getModelId() + "'");
		}
		return startBranch(quest, branchElement.getId(), firstObject.getActualValue(), individual);
	}

	public static Branch startBranch(FunctionalQuest quest, ElementFunctionalBranch branchElement) {
		ElementFunctionalQuestObject firstObject = branchElement.getStartsAt().parse(quest).orNull();
		if (firstObject == null) {
			quest.fastFail(QuestStopCause.FUNCTIONAL_ERROR,
					"couldn't find start object for branch '" + branchElement.getId() + "' in functional model '" + quest.getModelId() + "'");
		}
		return startBranch(quest, branchElement.getId(), firstObject, null);
	}

	public static Branch startBranch(AbstractQuest quest, String branchId, AbstractElementQuestObject firstObject, UUID individual) {
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (regularQuest == null && individual != null) {
			quest.fastFail(QuestStopCause.FUNCTIONAL_ERROR, "functional quests can't have individual branches");
		}
		Branch branch = new Branch(branchId, individual);
		BranchUtilsFlow.initializeBranchAndMaybeNotify(quest, branch, firstObject);
		if (branch.isIndividual()) {
			regularQuest.setIndividualBranch(branch);
		} else {
			quest.setBranch(branch);
		}
		WorkerQC.inst().refreshQuestToProcess(quest);
		LogUtils.log(LogType.BRANCH_STARTED, quest, branch);
		Bukkit.getPluginManager().callEvent(new BranchStartEvent(regularQuest, branch));
		return branch;
	}

}
