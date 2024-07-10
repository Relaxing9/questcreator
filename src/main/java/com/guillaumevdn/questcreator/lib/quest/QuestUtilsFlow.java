package com.guillaumevdn.questcreator.lib.quest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Compat;
import com.guillaumevdn.gcore.lib.compatibility.bossbar.BossbarColor;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.api.QuestAppliedGotoEvent;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.gps.IntegrationInstanceGPS;
import com.guillaumevdn.questcreator.integration.gps.object.GPSMode;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchUtilsFlow;
import com.guillaumevdn.questcreator.lib.checkpoint.CheckpointRestoreType;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgressionList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.TypeDivergeChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.TypeDivergeObjects;
import com.guillaumevdn.questcreator.task.quest.CameraModeTask;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsFlow {

	// ----- goto
	public static Pair<Boolean, Branch> applyGoto(AbstractQuest quest, Branch fromBranch, Event fromEvent, Goto goto_, UUID individual,
			QuestStopCause overrideStopCause) {
		LogUtils.log(LogType.GOTO, quest, goto_);
		WorkerQC.inst().logSpam(quest, fromEvent, individual != null ? Bukkit.getPlayer(individual) : null, () -> "Applying goto " + goto_
				+ " (override stop cause " + overrideStopCause + ", coming from branch " + (fromBranch != null ? fromBranch.getBranchId() : "/") + ")");

		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		// no type
		if (goto_ == null || goto_.getType() == null || goto_.getType().equals(GotoType.NONE)) {
			// maybe stop old branch
			if (fromBranch != null) {
				QuestUtilsFlowStop.stopBranch(quest, fromBranch); // this will refresh the quest in the worker
			}
		}
		// has type
		else {
			// quest stop
			if (goto_.getType().isQuestEnd()) {
				if (regularQuest != null) {
					QuestUtilsFlowStop.stopQuest(regularQuest, overrideStopCause != null ? overrideStopCause : QuestStopCause.GOTO,
							goto_.getType().getQuestEndType(), goto_);
				} else {
					QuestUtilsFlowStop.stopQuest((FunctionalQuest) quest, true);
				}
				WorkerQC.inst().refreshQuestToProcess(quest);

				// event
				Bukkit.getPluginManager().callEvent(new QuestAppliedGotoEvent(quest, fromBranch, goto_, individual));
			}
			// quest leave (or stop)
			else if (goto_.getType().equals(GotoType.QUEST_COOP_LEAVE) || goto_.getType().equals(GotoType.QUEST_COOP_LEAVE_OR_STOP)) {
				// invalid call type
				if (regularQuest == null || fromBranch == null || individual == null) {
					LogUtils.log(LogType.GOTO_INVALID_BRANCH, quest, goto_);
					return Pair.of(false, null);
				}
				// stop or leave
				if (individual.equals(quest.getLeader())) {
					if (goto_.getType().equals(GotoType.QUEST_COOP_LEAVE_OR_STOP)) {
						QuestUtilsFlowStop.stopQuest(regularQuest, overrideStopCause != null ? overrideStopCause : QuestStopCause.GOTO,
								goto_.getType().getQuestEndType(), goto_);
					}
				} else {
					QuestUtilsFlowStop.leaveQuest(regularQuest, individual, true);
				}
				WorkerQC.inst().refreshQuestToProcess(quest);
				// event
				Bukkit.getPluginManager().callEvent(new QuestAppliedGotoEvent(quest, fromBranch, goto_, individual));
			}
			// start object
			else if (goto_.getType().equals(GotoType.OBJECT)) {
				// invalid call type
				if (fromBranch == null) {
					LogUtils.log(LogType.GOTO_INVALID_BRANCH, quest, goto_);
					return Pair.of(false, null);
				}
				// maybe skip if no chance
				Replacer replacer = quest;
				AbstractElementQuestObject nextObject = regularQuest != null
						? regularQuest.getModelBranchObject(fromBranch.getBranchId(), goto_.getValidArgument(0)).getActualValue()
						: ((FunctionalQuest) quest).getModelBranchObject(fromBranch.getBranchId(), goto_.getValidArgument(0));
				double chance = nextObject.getExecutionChance().parse(replacer).orElse(100d);
				if (chance >= 0d && chance < 100d && NumberUtils.random(0d, 100d) > chance) {
					LogUtils.log(LogType.GOOT_SKIP_CHANCE, quest, goto_);
					// get next goto and apply it (might be none or null, which will stop the branch, config error)
					Goto nextGoto = nextObject.getExecutionChanceFailGoto().parse(replacer).orNull();
					return applyGoto(quest, fromBranch, fromEvent, nextGoto, individual, overrideStopCause);
				}
				// start object
				BranchUtilsFlow.initializeBranchAndMaybeNotify(quest, fromBranch, nextObject);
				WorkerQC.inst().refreshQuestToProcess(quest);
				// event
				Bukkit.getPluginManager().callEvent(new QuestAppliedGotoEvent(quest, fromBranch, goto_, individual));
			}
			// start branch
			else if (goto_.getType().equals(GotoType.BRANCH)) {
				// start new branch
				Branch newBranch;
				if (regularQuest != null) {
					newBranch = QuestUtilsFlowStart.startBranch(regularQuest, regularQuest.getModelBranch(goto_.getValidArgument(0)), individual);
				} else {
					FunctionalQuest functionalQuest = (FunctionalQuest) quest;
					newBranch = QuestUtilsFlowStart.startBranch(functionalQuest, functionalQuest.getModelBranch(goto_.getValidArgument(0)));
				}
				// stop previous branch if not the same
				if (fromBranch != null && !newBranch.getBranchId().equals(fromBranch.getBranchId())) {
					QuestUtilsFlowStop.stopBranch(quest, fromBranch, false);
				}
				// refresh to process
				WorkerQC.inst().refreshQuestToProcess(quest);
				// event
				Bukkit.getPluginManager().callEvent(new QuestAppliedGotoEvent(quest, fromBranch, goto_, individual));
				// done
				return Pair.of(true, newBranch);
			}
		}
		// we good
		return Pair.of(true, null);
	}

	// ----- camera mode
	public static void updateCameraMode(AbstractQuest quest) {
		QuestCreator.inst().operateSync(() -> {
			if (quest.isCameraMode()) {
				for (Player player : quest.getOnlinePlayers()) {
					quest.getPreCameraModeData().computeIfAbsent(player.getUniqueId(), u -> new PreCameraModeData(player));
					player.setAllowFlight(true);
					player.setFlying(true);
					player.setFlySpeed(0.001f);
					player.setWalkSpeed(0.001f);
					for (Player pl : PlayerUtils.getOnline()) {
						player.hidePlayer(pl);
						pl.hidePlayer(player);
					}
				}
			} else {
				if (quest.getPreCameraModeData() != null) {
					for (Player player : quest.getOnlinePlayers()) {
						CameraModeTask.clearPlayer(player.getUniqueId());
						PreCameraModeData data = (PreCameraModeData) quest.getPreCameraModeData().remove(player.getUniqueId());
						if (data != null) {
							player.setAllowFlight(data.getAllowFlight());
							player.setFlying(data.getFlying());
							player.setFlySpeed(data.getFlySpeed());
							player.setWalkSpeed(data.getWalkSpeed());
							for (Player pl : PlayerUtils.getOnline()) {
								player.showPlayer(pl);
								pl.showPlayer(player);
							}
						}
					}
				}
			}
		});
	}

	public static void setCameraMode(AbstractQuest quest, boolean cameraMode) {
		if (quest.isCameraMode() != cameraMode) {
			LogUtils.log(LogType.CAMERA_MODE_TOGGLE, quest);
			quest.setCameraMode(cameraMode);
			updateCameraMode(quest);
		}
	}

	public static void stopCameraModeEffects(AbstractQuest quest) {
		boolean cameraMode = quest.isCameraMode();
		quest.setCameraMode(false);
		updateCameraMode(quest);
		quest.setCameraMode(cameraMode);
	}

	// ----- players visibility
	public static void updateVisibility(Quest quest, boolean show) {
		List<Player> others = PlayerUtils.getOnline().stream().filter(pl -> !quest.isPlayer(pl)).collect(Collectors.toList());
		QuestCreator.inst().operateSync(() -> {
			quest.getOnlinePlayers().forEach(pl -> {
				others.forEach(other -> {
					if (show) {
						other.showPlayer(pl);
						pl.showPlayer(other);
					} else {
						other.hidePlayer(pl);
						pl.hidePlayer(other);
					}
				});
			});
		});
		quest.affectedPlayersVisibility.set(!show);
	}

	// ----- pause
	public static void pauseQuest(Quest quest) {
		// is paused
		if (quest.getState().equals(QuestState.PAUSED)) {
			return;
		}

		// change quest
		quest.setState(QuestState.PAUSED);
		quest.setLastUpdate(System.currentTimeMillis());
		quest.setToSave();

		// remove from worker
		WorkerQC.inst().refreshQuestToProcess(quest);

		// reset camera mode for players
		stopCameraModeEffects(quest);

		// stop GPS
		stopGPSCompass(quest, true);

		// log
		LogUtils.log(LogType.QUEST_PAUSED, quest);
	}

	public static void resumeQuest(Quest quest) {
		// isn't paused
		if (!quest.getState().equals(QuestState.PAUSED)) {
			return;
		}

		// change quest
		quest.setPauseTime(System.currentTimeMillis() - quest.getLastUpdate());
		quest.setState(QuestState.RUNNING);
		quest.setLastUpdate(System.currentTimeMillis());
		quest.setToSave();

		// add to worker
		WorkerQC.inst().refreshQuestToProcess(quest);

		// reset camera mode for players
		updateCameraMode(quest);

		// restore checkpoint
		if (quest.getCheckpoint() != null) {
			ElementCheckpoint checkpoint = quest.getCheckpoint().getElement(quest);
			CheckpointRestoreType restoreType = checkpoint.getRestoreOnResume().parse(quest).orNull();
			if (restoreType != null) {
				quest.getCheckpoint().restore(quest, restoreType);
			}
		}

		// update sync progress
		quest.updateNextProgressSync();

		// if a diverge object is active and there are no divergences, reinitialize it (could happen after data conversion)
		quest.iterateBranches((__, branch) -> {
			ElementQuestObject object = (ElementQuestObject) branch.getObject(quest);
			if ((object.getType() instanceof TypeDivergeChat || object.getType() instanceof TypeDivergeObjects) && branch.getDivergeChoices().isEmpty()) {
				BranchUtilsFlow.initializeBranchAndMaybeNotify(quest, branch, object);
			}
		});
		quest.iterateIndividualBranches((individual, branchId, branch) -> {
			ElementQuestObject object = (ElementQuestObject) branch.getObject(quest);
			if ((object.getType() instanceof TypeDivergeChat || object.getType() instanceof TypeDivergeObjects) && branch.getDivergeChoices().isEmpty()) {
				BranchUtilsFlow.initializeBranchAndMaybeNotify(quest, branch, object);
			}
		});

		// dynamically update goals for active objects

		// #2042, call gotos after iterating on branches ; a goto stopping the branch was called in the reloadBranchGoals
		// method, which :
		// - was causing the current thread to wait for a write lock while it had a read lock due to iterateBranches (so,
		// deadlock, because you can't upgrade a read lock to a write lock)
		// - was causing other threads (such as the main thread) to be prevented to acquire a read lock due to a write lock
		// currently waiting to be acquired!
		List<Pair<Branch, AbstractElementQuestObject>> mustCallGoto = new ArrayList<>();

		quest.iterateBranches((__, branch) -> reloadBranchGoals(quest, branch, mustCallGoto));
		quest.iterateIndividualBranches((__, ___, branch) -> reloadBranchGoals(quest, branch, mustCallGoto));

		mustCallGoto.forEach(pair -> {
			Branch branch = pair.getA();
			AbstractElementQuestObject object = pair.getB();
			QuestUtilsProgress.callOnBranchComplete(quest, branch, null, branch.getIndividual(), WrapperInteger.of(-1), new ArrayList<>(0));
			if (QuestUtilsProgress.callApplyGotoEventually(quest, branch, true, object.getGoto().parse(quest).orNull(), null, null, branch.getIndividual(),
					null, WrapperInteger.of(-1), new ArrayList<>(0))) {
				return; // quest end
			}
		});

		// restart GPS
		updateGPSCompass(quest);

		// log
		LogUtils.log(LogType.QUEST_RESUMED, quest);
	}

	private static void reloadBranchGoals(AbstractQuest quest, Branch branch, List<Pair<Branch, AbstractElementQuestObject>> mustCallGoto) {
		List<AbstractElementQuestObject> objects = branch.getObjects(quest);
		for (AbstractElementQuestObject object : objects) {
			ObjectProgression current = branch.getObjectProgression(object.getId());
			if (current != null) {
				ObjectProgression newGoals = object.getType().buildGoals(object, quest);
				ElementDynamicProgressionList dynamic = object.getElementAs("dynamic_progression", ElementDynamicProgressionList.class);

				// update existing parts (if not dynamic) and remove unused parts
				for (String currentPartId : current.copyKeys()) {
					RWDoublePair newPart = newGoals.getPart(currentPartId);
					if (newPart != null) {
						RWDoublePair currentPart = current.getPart(currentPartId);

						if (dynamic != null && !dynamic.values().stream().anyMatch(dyn -> dyn.getPartId().parseGeneric().orElse("").equals(currentPartId))) { // force
																																								// refresh
																																								// goal
																																								// only
																																								// if
																																								// there's
																																								// no
																																								// dynamic
																																								// progression
																																								// ;
																																								// otherwise
																																								// it
																																								// might
																																								// reset
																																								// to
																																								// goal
																																								// 1
																																								// and
																																								// complete
																																								// the
																																								// objective
																																								// even
																																								// though
																																								// it's
																																								// not
																																								// complete
							currentPart.setB(newPart.getB());
						}

						if (currentPart.getA() > currentPart.getB()) {
							currentPart.setA(currentPart.getB());
						}
					} else {
						current.removePart(currentPartId);
					}
				}

				// add new parts
				for (String newPartId : newGoals.copyKeys()) {
					RWDoublePair currentPart = current.getPart(newPartId);
					if (currentPart == null) {
						RWDoublePair newPart = newGoals.getPart(newPartId);
						current.setPart(newPartId, newPart.getA(), newPart.getB());
					}
				}

				// all complete now due to change ? complete and apply goto
				if (current.isComplete()) {
					mustCallGoto.add(Pair.of(branch, object));
				}
			}
		}
	}

	// ----- GPS
	public static boolean updateGPSCompass(Quest quest) {
		return updateGPSCompass(quest, true);
	}

	public static boolean updateGPSCompass(Quest quest, boolean refreshOtherQuestsIfStop) {
		Integration<IntegrationInstanceGPS> gps = QuestCreator.inst().getIntegration("GPS");
		if (gps.isActivated()) {
			// find a branch and maybe start a GPS for this quest
			for (Branch branch : quest.getBranches(false, true)) {
				if (branch.getWaitTicks() > 0) {
					continue;
				}
				ElementQuestObject object = (ElementQuestObject) branch.getObject(quest);
				GPSMode mode = object.getType().getGPSMode(object, quest);
				List<Player> players = object.getMatchingActorsOnline(quest, branch);

				// custom point ?
				com.live.bemmamin.gps.logic.Point customPoint = object.getGPS().getCustomPoint().parse(quest).orNull();
				if (customPoint != null) {
					players.forEach(player -> gps.getInstance().setGPS(player, quest, customPoint.getName(), mode));
					return true;
				}
				// find location
				else {
					Map<Player, Location> points = object.getType().findGPSCompassLocations(object, players, quest);
					if (points != null) {
						points.forEach((player, target) -> gps.getInstance().setGPS(player, quest, target, mode));
						return true;
					}
				}
			}

			// stop current compass and refresh other quests' compass maybe
			if (refreshOtherQuestsIfStop) {
				Set<Quest> alreadyCheckedOtherQuests = new HashSet<>();
				quest.getOnlinePlayers().forEach(player -> {
					gps.getInstance().stopGPS(player);
					UserQC.forCached(player, user -> {
						user.forEachCachedActiveQuest(otherQuest -> {
							if (alreadyCheckedOtherQuests.add(otherQuest)) {
								updateGPSCompass(quest, false);
							}
						});
					});
				});
			}
		}
		return false;
	}

	public static boolean updateGPSCompass(Player player) {
		Integration<IntegrationInstanceGPS> gps = QuestCreator.inst().getIntegration("GPS");
		if (gps.isActivated()) {

			UserQC.forCached(player, user -> {
				// try to set GPS for one quest
				for (Quest quest : user.getDisplaySortedCachedActiveQuestsForGPS(player)) {
					if (updateGPSCompass(quest, false)) {
						return;
					}
				}
				// otherwise, stop it, if there are none!
				gps.getInstance().stopGPS(player);
			});
		}
		return false;
	}

	public static void stopGPSCompass(Quest quest, boolean refreshOtherQuests) {
		Integration<IntegrationInstanceGPS> gps = QuestCreator.inst().getIntegration("GPS");
		if (gps != null && gps.isActivated()) {
			quest.getOnlinePlayers().forEach(player -> gps.getInstance().stopGPS(player));
			// stop current compass and refresh other quests' compass maybe
			if (refreshOtherQuests) {
				Set<Quest> alreadyCheckedOtherQuests = new HashSet<>();
				quest.getOnlinePlayers().forEach(player -> {
					gps.getInstance().stopGPS(player);
					UserQC.forCached(player, user -> {
						user.forEachCachedActiveQuest(otherQuest -> {
							if (alreadyCheckedOtherQuests.add(otherQuest)) {
								updateGPSCompass(quest, false);
							}
						});
					});
				});
			}
		}
	}

	// ----- progress notifier
	private static RWHashMap<Player, Pair<String, Long>> lastProgressActionbar = new RWHashMap<>(10, 1f);
	private static RWHashMap<Player, Pair<String, Long>> lastProgressBossbar = new RWHashMap<>(10, 1f);
	private static RWHashMap<Player, Pair<String, Long>> lastProgressTitle = new RWHashMap<>(10, 1f);

	public static void sendProgressNotify(Quest quest) {
		if (!quest.hasActiveBranch(true, false)) { /* don't send if we have nothing to say */
			return;
		}
		ElementNotify notify = quest.getModel().getProgressNotify();
		List<Player> players = quest.getOnlinePlayers();
		notify.sendMessage(players, quest);
		notify.playSound(players, quest);
		if (ConfigQC.progressNotifyLoopActionbar) {
			players.forEach(pl -> sendActionbarLoop(pl, quest));
		} else {
			notify.sendActionbar(filterUsers(players, user -> user.isActionbarToggle()), quest);
		}
		if (ConfigQC.progressNotifyLoopBossbar) {
			players.forEach(pl -> sendBossbarLoop(pl, quest));
		} else {
			sendNotifyBossbarMaybeDynamic(notify, quest, null, null, filterUsers(players, user -> user.isBossbarToggle()));
		}
		if (ConfigQC.progressNotifyLoopTitle) {
			players.forEach(pl -> sendTitleLoop(pl, quest));
		} else {
			notify.sendTitle(filterUsers(players, user -> user.isTitleToggle()), quest);
		}
	}

	private static List<Player> filterUsers(List<Player> players, Predicate<UserQC> pred) {
		return players.stream().filter(pl -> UserQC.forCached(pl, user -> pred.test(user), false)).collect(Collectors.toList());
	}

	private static void sendNotifyBossbarMaybeDynamic(ElementNotify notify, Quest quest, Long forceDurationMillis, Double forceProgressIfNotDynamic,
			List<Player> players) {
		if (players.isEmpty()) {
			return;
		}
		if (ConfigQC.questProgressNotifyBossbarsDynamicEnabled) {
			Branch branch = quest.getFirstBranch(true, false);
			double ratio = branch.createMergedProgression().getTotalRatio();
			BossbarColor color = ConfigQC.questProgressNotifyBossbarsDynamicColors.stream().filter(c -> ratio >= c.getA() && ratio <= c.getB()).findFirst()
					.map(c -> c.getC()).orElse(BossbarColor.WHITE);
			notify.sendBossbar(players, quest, forceDurationMillis, ratio, color);
		} else {
			notify.sendBossbar(players, quest, forceDurationMillis, forceProgressIfNotDynamic, null);
		}
	}

	public static void sendActionbarLoop(Player player, Quest forceIfQuest) {
		UserQC.forCached(player, user -> {
			if (user.isActionbarToggle()) {
				Pair<String, Long> last = lastProgressActionbar.computeIfAbsent(player, __ -> Pair.of(null, 0L));
				Quest quest = user.getDisplaySortedCachedActiveQuestForActionbar(player);
				if (quest != null) {
					// another quest than the previous one, or same quest but force it
					if (!quest.getModelId().equals(last.getA()) || (forceIfQuest != null && quest.getModelId().equals(forceIfQuest.getModelId()))) {
						last.setA(quest.getModelId());
						last.setB(System.currentTimeMillis());
						quest.getModel().getProgressNotify().sendActionbar(CollectionUtils.asList(player), quest, ConfigQC.progressNotifyActionbarLoopTicks,
								false);
					}
					// same quest but we need to update it now
					else if (System.currentTimeMillis() - last.getB() + (ConfigQC.progressNotifyActionbarLoopMillis
							/ 2L /* lenient if slightly lagging */) >= ConfigQC.progressNotifyActionbarLoopMillis) {
						last.setB(System.currentTimeMillis());
						quest.getModel().getProgressNotify().sendActionbar(CollectionUtils.asList(player), quest, ConfigQC.progressNotifyActionbarLoopTicks,
								false);
					}
				}
				// no quest should be displayed but we sent one too recently, clear actionbar
				else if (System.currentTimeMillis() - last.getB() <= ConfigQC.progressNotifyActionbarLoopMillis) {
					stopLastProgressActionbar(player);
				}
			}
		});
	}

	public static void stopLastProgressActionbar(Player player) {
		Pair<String, Long> last = lastProgressActionbar.computeIfAbsent(player, __ -> Pair.of(null, 0L));
		last.setB(0L);
		ElementModel model = ConfigQC.models.getElement(last.getA()).orNull();
		if (model != null) {
			model.getProgressNotify().stopLastActionbar(player);
		}
		Compat.sendActionbar(player, "");
		last.setA(null);
	}

	public static void sendBossbarLoop(Player player, Quest forceIfQuest) {
		UserQC.forCached(player, user -> {
			if (user.isBossbarToggle()) {
				Pair<String, Long> last = lastProgressBossbar.computeIfAbsent(player, __ -> Pair.of(null, 0L));
				Quest quest = user.getDisplaySortedCachedActiveQuestForBossbar(player);
				if (quest != null) {
					// clear bossbar if it's not the same as last or has no progress to display
					if (!quest.getModelId().equals(last.getA())) {
						stopLastProgressBossbar(player);
					}
					// another quest than the previous one, or same quest but force it
					if (!quest.getModelId().equals(last.getA()) || (forceIfQuest != null && quest.getModelId().equals(forceIfQuest.getModelId()))) {
						last.setA(quest.getModelId());
						last.setB(System.currentTimeMillis());
						sendNotifyBossbarMaybeDynamic(quest.getModel().getProgressNotify(), quest, /* ConfigQC.progressNotifyBossbarLoopMillis */ null, 1d,
								CollectionUtils.asList(player));
					}
					// same quest but we need to update it now
					else if (System.currentTimeMillis() - last.getB()
							+ (ConfigQC.progressNotifyBossbarLoopMillis / 2L /* lenient if slightly lagging */) > ConfigQC.progressNotifyBossbarLoopMillis) {
						last.setB(System.currentTimeMillis());
						sendNotifyBossbarMaybeDynamic(quest.getModel().getProgressNotify(), quest, /* ConfigQC.progressNotifyBossbarLoopMillis */ null, null,
								CollectionUtils.asList(player));
					}
				}
				// no quest should be displayed but there is one, clear
				else if (last.getA() != null) {
					stopLastProgressBossbar(player);
				}
			}
		});
	}

	public static void stopLastProgressBossbar(Player player) {
		Pair<String, Long> last = lastProgressBossbar.computeIfAbsent(player, __ -> Pair.of(null, 0L));
		last.setB(0L);
		ElementModel model = ConfigQC.models.getElement(last.getA()).orNull();
		if (model != null) {
			model.getProgressNotify().stopLastBossbar(player);
		}
		last.setA(null);
	}

	public static void sendTitleLoop(Player player, Quest forceIfQuest) {
		UserQC.forCached(player, user -> {
			if (user.isTitleToggle()) {
				Pair<String, Long> last = lastProgressTitle.computeIfAbsent(player, __ -> Pair.of(null, 0L));
				Quest quest = user.getDisplaySortedCachedActiveQuestForTitle(player);
				if (quest != null) {
					// another quest than the previous one, or same quest but force it
					if (!quest.getModelId().equals(last.getA()) || (forceIfQuest != null && quest.getModelId().equals(forceIfQuest.getModelId()))) {
						last.setA(quest.getModelId());
						last.setB(System.currentTimeMillis());
						quest.getModel().getProgressNotify().sendTitle(CollectionUtils.asList(player), quest, 0, ConfigQC.progressNotifyTitleLoopTicks, 0);
					}
					// same quest but we need to update it now
					else if (System.currentTimeMillis() - last.getB()
							+ (ConfigQC.progressNotifyTitleLoopMillis / 2L /* lenient if slightly lagging */) > ConfigQC.progressNotifyTitleLoopMillis) {
						last.setB(System.currentTimeMillis());
						quest.getModel().getProgressNotify().sendTitle(CollectionUtils.asList(player), quest, 0, ConfigQC.progressNotifyTitleLoopTicks, 0);
					}
				}
				// no quest should be displayed but we sent one too recently, clear title
				else if (System.currentTimeMillis() - last.getB() <= ConfigQC.progressNotifyTitleLoopMillis) {
					stopLastProgressTitle(player);
				}
			}
		});
	}

	public static void stopLastProgressTitle(Player player) {
		Pair<String, Long> last = lastProgressTitle.computeIfAbsent(player, __ -> Pair.of(null, 0L));
		last.setB(0L);
		Compat.sendTitle(player, "", "", 0, 1, 0);
		last.setA(null);
	}

}
