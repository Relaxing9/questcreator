package com.guillaumevdn.questcreator.lib.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.BooleanPair;
import com.guillaumevdn.gcore.lib.tuple.ImmutableBooleanPair;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.api.ObjectCompleteEvent;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.BranchUtilsProgress;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalBranch;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalQuestObject;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEvent;
import com.guillaumevdn.questcreator.lib.quest.call.ProgressLockMainThreadError;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall.QuestCallType;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultBranch;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultType;
import com.guillaumevdn.questcreator.lib.time.ElementTimeLimitGoto;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsProgress {

	// ----------------------------------------------------------------------------------------------------
	// Progress lock
	// ----------------------------------------------------------------------------------------------------

	// thread locking
	private static <R> R progressLock(AbstractQuest quest, Supplier<R> onLockFail, Supplier<R> runner) {
		try {
			quest.progressLock.tryLock();
		} catch (ProgressLockMainThreadError exception) {
			if (exception.getFailedAttempts() % 5 == 0) {
				QuestCreator.inst().getMainLogger()
						.error("Couldn't acquire quest progress lock on thread " + Thread.currentThread().getName() + ", " + exception.getFailedAttempts()
								+ " failed attempts" + " (" + quest.getModelId() + ", " + quest.getState() + ", regular " + (quest instanceof Quest) + ")");
			}
			return onLockFail.get();
		} catch (InterruptedException exception) {
			QuestCreator.inst().getMainLogger().error("Couldn't acquire quest progress lock on thread " + Thread.currentThread().getName() + " ("
					+ quest.getModelId() + ", " + quest.getState() + ", regular " + (quest instanceof Quest) + ")", exception);
			return onLockFail.get();
		}
		try {
			return runner.get();
		} finally {
			quest.progressLock.unlock();
		}
	}

	private static void progressLock(AbstractQuest quest, Runnable runner) {
		progressLock(quest, () -> {
			return null;
		}, () -> {
			runner.run();
			return null;
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// Progress attempt : event
	// ----------------------------------------------------------------------------------------------------

	/**
	 * @return two booleans ; the first one is true if the checks should stop for this event, and the second one is true if
	 *         progress was made to the quest
	 */
	public static <E extends Event> BooleanPair progressAttemptQuest(AbstractQuest quest, QuestObjectEvent<E> objectEvent, E event, Player eventPlayer) {
		return progressLock(quest, () -> ERROR_LOCK, () -> {
			Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);

			try {
				WorkerQC.inst().logSpam(quest, event, eventPlayer, () -> "Progressing quest " + quest.getModelId() + " (event)");

				// world isn't allowed
				if (!quest.isWorldAllowed(eventPlayer.getWorld())) {
					WorkerQC.inst().logSpam(quest, event, eventPlayer,
							() -> "World isn't allowed (world " + eventPlayer.getWorld().getName() + ", config " + quest.logspamWorldConfig() + ")");
					return BooleanPair.of(false, false);
				}

				// progress
				QuestCallResultQuest result = progressAttempt(new QuestCallProgress(quest, event, objectEvent, eventPlayer));
				WorkerQC.inst().logSpam(quest, event, eventPlayer, () -> "Progress result " + result + " (" + result.getType() + ")");

				// affected successfully : update users and scoreboard
				if (result.getType().isSuccessfullyAffected()
						&& regularQuest != null /* && shouldNotUpdateVisualsNow.remove(quest) == null /* avoids spamming visuals for 1-tick sync timer calls */) {
					// update last progressed quests
					regularQuest.getPlayers().forEach(questPlayer -> UserQC.process(questPlayer, user -> {
						user.setLastProgressedQuest(regularQuest.getUniqueId());
						// bungee ; update instances that might be cached on another server
						BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserLastProgressedQuest(user.getUniqueId(), regularQuest.getUniqueId()));
					}));
					// progress notifier and scoreboard
					regularQuest.getOnlinePlayers().forEach(questPlayer -> {
						QuestUtilsFlow.sendProgressNotify(regularQuest);
						WorkerQC.inst().getScoreboardManager().update(questPlayer);
					});
				}

				// update players invisibility
				if (regularQuest != null) {
					if (regularQuest.branchesStreamResult(
							s -> s.anyMatch(branch -> ((ElementQuestObject) branch.getObject(regularQuest)).getHidePlayers().parse(quest).orElse(false)))) {
						QuestUtilsFlow.updateVisibility(regularQuest, false);
					} else if (regularQuest.affectedPlayersVisibility.get()) {
						QuestUtilsFlow.updateVisibility(regularQuest, true);
					}
				}

				// affected in any way
				if (!result.getType().equals(QuestCallResultType.NONE)) {
					quest.setToSave();
					WorkerQC.inst().logSpam(quest, null, null, () -> "Set to save");
					if (!ConfigQC.concurrentEventProgression) { // don't check other quests with that event
						return BooleanPair.of(true, true);
					}
					return BooleanPair.of(false, true);
				}
			} catch (IllegalStateException stateException) {
				if (stateException.getMessage() != null && stateException.getMessage().contains("async")) {
					quest.nextProgressSync.set(true);
					return ERROR_SYNC;
				} else {
					throw stateException;
				}
			} catch (Throwable otherError) {
				OfflinePlayer leader = Bukkit.getOfflinePlayer(quest.getLeader());
				throw new QuestError(
						"An error occured while progressing quest " + leader.getName() + "/" + quest.getModelId() + " with event " + event.getClass(),
						otherError);
			}
			return BooleanPair.of(false, false);
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// Progress attempt : timer
	// ----------------------------------------------------------------------------------------------------

	public static void progressAttemptTimer(AbstractQuest quest, long timerTicks, long elapsedTicks) {
		// invalid thread ; retry later
		// we can check this boolean here because it's an atomic ref, and it's better to check this before locking progress and
		// then realising we're on the wrong thread
		if (quest.nextProgressSync.get() && !Bukkit.isPrimaryThread()) {
			return;
		} else if (!quest.nextProgressSync.get() && Bukkit.isPrimaryThread()) {
			return;
		}

		// correct thread ; lock
		progressLock(quest, () -> {
			final Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);

			// invalid thread ; retry later
			// double-check this here, just in case nextProgressSync was not in sync somehow outside of the lock (giga failsafe)
			if (quest.nextProgressSync.get() && !Bukkit.isPrimaryThread()) {
				return;
			} else if (!quest.nextProgressSync.get() && Bukkit.isPrimaryThread()) {
				return;
			}
			WorkerQC.inst().logSpam(quest, null, null, () -> "Progressing quest " + quest.getModelId() + " (timer)");

			// world isn't allowed
			for (Player player : quest.getOnlinePlayers()) {
				if (!quest.isWorldAllowed(player.getWorld())) {
					WorkerQC.inst().logSpam(quest, null, null, () -> "World isn't allowed (player " + player.getName() + ", world "
							+ player.getWorld().getName() + ", config " + quest.logspamWorldConfig() + ")");
					return;
				}
			}

			try {
				// eventually restore checkpoint with conditions
				if (quest.getCheckpoint() != null) {
					ElementCheckpoint checkpoint = regularQuest != null ? quest.getCheckpoint().getElement(regularQuest)
							: quest.getCheckpoint().getElement((FunctionalQuest) quest);
					// restore all
					List<Player> online = quest.getOnlinePlayers();
					if (checkpoint.getRestoreConditions().getConditions().size() != 0
							&& checkpoint.getRestoreConditions().match(online, quest, quest, false).isValid()) {
						quest.getCheckpoint().restoreAll(quest);
					}
					// restore individual
					else if (regularQuest != null && checkpoint.getIndividualRestoreConditions().getConditions().size() != 0) {
						online.forEach(player -> {
							if (checkpoint.getIndividualRestoreConditions().match(player, quest, quest, false).isValid()) {
								regularQuest.getCheckpoint().restoreIndividual(regularQuest, player.getUniqueId());
							}
						});
					}
				}

				// progress
				QuestCallResultQuest result = progressAttempt(new QuestCallProgress(quest, timerTicks, elapsedTicks));
				WorkerQC.inst().logSpam(quest, null, null, () -> "Progress result " + result + " (" + result.getType() + ")");

				// invalid thread : force resync
				if (result.equals(QuestCallResultQuest.INVALID_TIMER_THREAD)) {
					quest.nextProgressSync.set(!quest.nextProgressSync.get());
				} else {
					// update users and scoreboard
					if (result.getType().isSuccessfullyAffected() && regularQuest != null
							&& shouldNotUpdateVisualsNow.remove(quest) == null /* avoids spamming visuals for 1-tick sync timer calls */) {
						// update last progressed quests
						regularQuest.getPlayers().forEach(questPlayer -> UserQC.process(questPlayer, user -> {
							user.setLastProgressedQuest(regularQuest.getUniqueId());
							// bungee ; update instances that might be cached on another server
							BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserLastProgressedQuest(user.getUniqueId(), regularQuest.getUniqueId()));
						}));
						// progress notifier and scoreboard
						regularQuest.getOnlinePlayers().forEach(questPlayer -> {
							QuestUtilsFlow.sendProgressNotify(regularQuest);
							WorkerQC.inst().getScoreboardManager().update(questPlayer);
						});
					}
					// update players invisibility
					if (regularQuest != null) {
						if (regularQuest.branchesStreamResult(
								s -> s.anyMatch(branch -> ((ElementQuestObject) branch.getObject(regularQuest)).getHidePlayers().parse(quest).orElse(false)))) {
							QuestUtilsFlow.updateVisibility(regularQuest, false);
						} else if (regularQuest.affectedPlayersVisibility.get()) {
							QuestUtilsFlow.updateVisibility(regularQuest, true);
						}
					}
				}

				// affected in any way
				if (!result.getType().equals(QuestCallResultType.NONE)) {
					quest.setToSave();
					WorkerQC.inst().logSpam(quest, null, null, () -> "Set to save");
				}
			} catch (IllegalStateException stateException) {
				if (stateException.getMessage() != null && stateException.getMessage().contains("async")) {
					quest.nextProgressSync.set(true);
				} else {
					throw stateException;
				}
			} catch (Throwable otherError) {
				OfflinePlayer leader = Bukkit.getOfflinePlayer(quest.getLeader());
				throw new QuestError("An error occured while progressing quest " + leader.getName() + "/" + quest.getModelId() + " with timer", otherError);
			}
		});
	}

	// ----------------------------------------------------------------------------------------------------
	// Progress attempt : generic call
	// ----------------------------------------------------------------------------------------------------

	private static QuestCallResultQuest progressAttempt(QuestCallProgress call) throws IllegalStateException {
		Quest regularQuest = ObjectUtils.castOrNull(call.getQuest(), Quest.class);
		WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Progressing, call type is " + call.getType());

		// quest is not active, for some reason
		if (!call.getQuest().getState().isRunning() || call.getQuest().isStopping()) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Quest isn't active");
			return QuestCallResultQuest.NONE;
		}

		// time limit for quest
		if (regularQuest != null) {
			ElementTimeLimitGoto timeLimit = regularQuest.getModel().getTimeLimit();
			Long timeLimitMillis = !timeLimit.readContains() ? null : timeLimit.getDuration().parse(call).orNull();
			if (timeLimitMillis != null && timeLimitMillis > 0L) {
				// no more time left, fail quest
				long uptime = regularQuest.getUptime();
				if (uptime > timeLimitMillis) {
					WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Took too much time");
					Goto failGoto = timeLimit.getFailGoto().parse(call).orNull();
					if (failGoto == null
							|| !QuestUtilsFlow.applyGoto(regularQuest, null, call.getEvent(), failGoto, null, QuestStopCause.TIME_LIMIT_REACHED).getA()) {
						QuestUtilsFlowStop.stopQuest(regularQuest, QuestStopCause.TIME_LIMIT_REACHED, QuestEndType.FAIL, null);
					}
					return QuestCallResultQuest.COMPLETED;
				}
				// notify of the remaining time
				else if (call.getType().equals(QuestCallType.PROGRESS_TIMER) && call.getTimerTicks() % 20 == 0
						&& ConfigQC.timeLimitReminderSeconds.contains((int) ((timeLimitMillis - uptime) / 1000L))) {
					timeLimit.getReminder().sendAll(regularQuest.getOnlinePlayers(),
							Replacer.of("{time}", () -> StringUtils.formatDurationMillis(timeLimitMillis - uptime)));
				}
			}
		}

		// progress branches
		int affectedBranches = 0;
		boolean invalidTimerThread = false;
		Pair<Object, Boolean> res = progressBranches(call, call.getQuest().shallowCopyBranches(), null);
		WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Progress branches result " + res);
		if (res.getA() instanceof Boolean) {
			return QuestCallResultQuest.COMPLETED;
		} else {
			affectedBranches += (int) res.getA();
			if (res.getB()) {
				invalidTimerThread = true;
			}
		}

		// check individual event if event, or all other individuals
		if (regularQuest != null) {
			if (call.getType().equals(QuestCallType.PROGRESS_EVENT)) {
				List<Branch> individualBranches = call.getEventPlayer() == null ? null
						: regularQuest.shallowCopyIndividualBranches(call.getEventPlayer().getUniqueId());
				if (individualBranches != null && !individualBranches.isEmpty()) {
					Pair<Object, Boolean> res2 = progressBranches(call, individualBranches, call.getEventPlayer().getUniqueId());
					WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Progress individual branches result " + res2);
					if (res2.getA() instanceof Boolean) {
						return QuestCallResultQuest.COMPLETED;
					} else {
						affectedBranches += (int) res2.getA();
						if (res2.getB()) {
							invalidTimerThread = true;
						}
					}
				}
			} else {
				for (UUID individual : regularQuest.copyIndividuals()) {
					List<Branch> branches = regularQuest.shallowCopyIndividualBranches(individual);
					if (branches != null) {
						Pair<Object, Boolean> res2 = progressBranches(call, branches, individual);
						WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Progress individual branches result " + res2);
						if (res2.getA() instanceof Boolean) {
							return QuestCallResultQuest.COMPLETED;
						} else {
							affectedBranches += (int) res2.getA();
							if (res2.getB()) {
								invalidTimerThread = true;
							}
						}
					}
				}
			}
		}

		// end if no running branches
		if (call.getQuest().countBranches() == 0 && (regularQuest == null || regularQuest.countIndividualBranches() == 0)) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "No running branches, stopping");
			try {
				call.getQuest().fastFail(QuestStopCause.INVALID_NO_BRANCHES, "no running branches");
			} catch (Throwable ignored) {
				ignored.printStackTrace();
			}
			return QuestCallResultQuest.COMPLETED;
		}

		// invalid thread and no progression ?
		if (invalidTimerThread && affectedBranches == 0) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "Invalid timer thread");
			return QuestCallResultQuest.INVALID_TIMER_THREAD;
		}

		// done
		return affectedBranches != 0 ? QuestCallResultQuest.PROGRESSED : QuestCallResultQuest.NONE;
	}

	private static Pair<Object, Boolean> progressBranches(QuestCallProgress call, List<Branch> branchesToProgress, UUID individual) {
		WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
				() -> "Progressing branches " + branchesToProgress.stream().map(Branch::getBranchId).collect(Collectors.toList()));

		int affectedBranches = 0;
		WrapperInteger branchIndex = WrapperInteger.of(-1);
		boolean invalidTimerThread = false;

		while (branchIndex.alter(1) < branchesToProgress.size()) {
			Branch branch = branchesToProgress.get(branchIndex.get());

			// progress branch
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "- Branch " + branch.getBranchId());
			Pair<QuestCallResultBranch, Goto> branchResult = BranchUtilsProgress.progressAttempt(call.cloneWithBranch(branch));
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> "> result " + branchResult);

			// affected
			if (branchResult.getA().getType().isAtLeast(QuestCallResultType.AFFECTED)) {
				++affectedBranches;
			}

			// branch is over
			if (branchResult.getA().getType().equals(QuestCallResultType.COMPLETE)) {
				callOnBranchComplete(call.getQuest(), branch, call.getEventPlayer(), individual, branchIndex, branchesToProgress);
			}
			// invalid timer call
			else if (branchResult.getA().equals(QuestCallResultBranch.INVALID_TIMER_THREAD)) {
				invalidTimerThread = true;
			}

			// apply goto eventually
			boolean completed = branchResult.getA().getType().equals(QuestCallResultType.COMPLETE);
			if (callApplyGotoEventually(call.getQuest(), branch, completed, branchResult.getB(), call.getEvent(), call.getEventPlayer(), individual, call,
					branchIndex, branchesToProgress)) {
				return Pair.of(true, false); // quest end
			}
		}

		return Pair.of(affectedBranches, invalidTimerThread);
	}

	static void callOnBranchComplete(AbstractQuest quest, Branch branch, Player eventPlayer, UUID individual, WrapperInteger branchIndex,
			List<Branch> branchesToProgress) { // used for dynamic progression update
		Bukkit.getPluginManager().callEvent(new ObjectCompleteEvent(quest, branch, branch.getObject(quest)));
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);

		List<String> gotoStopBranchesIds = null;

		// regular quest
		if (regularQuest != null) {
			// send complete notify
			ElementQuestObject branchObject = regularQuest.getModelBranchObject(branch.getBranchId(), branch.getObjectId()).getActualValue();
			branchObject.getCompleteNotify().sendAll(regularQuest, branch, branchObject, quest);
			// stop compass
			QuestUtilsFlow.stopGPSCompass(regularQuest, false);
			// goto start branches
			if (branchObject.getGotoStartBranches() != null) { // might not have, if global for instance
				for (ElementBranch gotoStartBranch : branchObject.getGotoStartBranches().parse(quest).orEmptyList()) {
					branchesToProgress.add(QuestUtilsFlowStart.startBranch(regularQuest, gotoStartBranch, branch.getIndividual())); // new branch, progress it
																																	// next ; if there's already
																																	// an individual, continue
																																	// on individual branches
				}
			}
			// goto start individual branches
			if (branchObject.getGotoStartIndividualBranches() != null) { // might not have, if global for instance
				List<ElementBranch> gotoStartIndividualBranches = branchObject.getGotoStartIndividualBranches().parse(quest).orNull();
				if (gotoStartIndividualBranches != null && !gotoStartIndividualBranches.isEmpty()) {
					UUID newIndividual = eventPlayer != null ? eventPlayer.getUniqueId() : individual; // if there's already an individual, it will be the same
																										// as the event
					for (ElementBranch gotoStartIndividualBranch : gotoStartIndividualBranches) {
						if (newIndividual == null) {
							LogUtils.log(LogType.BRANCH_START_INVALID_INDIVIDUAL, regularQuest, gotoStartIndividualBranch);
						} else {
							branchesToProgress.add(QuestUtilsFlowStart.startBranch(regularQuest, gotoStartIndividualBranch, newIndividual)); // new branch,
																																				// progress it
																																				// next
						}
					}
				}
			}
			// goto stop branches
			if (branchObject.getGotoStopBranches() != null) { // might not have, if global for instance
				List<ElementBranch> gotoStopBranches = branchObject.getGotoStopBranches().parse(quest).orEmptyList();
				gotoStopBranchesIds = new ArrayList<>(gotoStopBranches.size());
				for (ElementBranch b : gotoStopBranches) {
					gotoStopBranchesIds.add(b.getId());
				}
			}
		}
		// functional quest
		else {
			FunctionalQuest functionalQuest = (FunctionalQuest) quest;
			ElementFunctionalQuestObject branchObject = functionalQuest.getModelBranchObject(branch.getBranchId(), branch.getObjectId());
			// send complete notify
			branchObject.getCompleteNotify().sendAll(functionalQuest, branch, branchObject, quest);
			// goto start branches
			if (branchObject.getGotoStartBranches() != null) { // might not have, if global for instance
				for (ElementFunctionalBranch gotoStartBranch : branchObject.getGotoStartBranches().parse(quest).orEmptyList()) {
					branchesToProgress.add(QuestUtilsFlowStart.startBranch(functionalQuest, gotoStartBranch)); // new branch, progress it next ; if there's
																												// already an individual, continue on individual
																												// branches
				}
			}
			// goto stop branches
			if (branchObject.getGotoStopBranches() != null) { // might not have, if global for instance
				List<ElementFunctionalBranch> gotoStopBranches = branchObject.getGotoStopBranches().parse(quest).orEmptyList();
				gotoStopBranchesIds = new ArrayList<>(gotoStopBranches.size());
				for (ElementFunctionalBranch b : gotoStopBranches) {
					gotoStopBranchesIds.add(b.getId());
				}
			}
		}
		// goto stop branches
		if (gotoStopBranchesIds != null) {
			for (String gotoStopBranchId : gotoStopBranchesIds) {
				Branch toStop = branch.getIndividual() != null ? regularQuest.getIndividualBranch(branch.getIndividual(), gotoStopBranchId)
						: (Branch) quest.getBranch(gotoStopBranchId);
				if (toStop != null) {
					QuestUtilsFlowStop.stopBranch(quest, toStop);
					// don't progress branch if it should be progressed
					if (branchesToProgress.remove(toStop)) {
						branchIndex.alter(-1); // adapt index to not skip the branch after this one (we might have removed a branch that was processed before
												// this one)
					}
				}
			}
		}
	}

	/** @return true if goto is quest end */
	static boolean callApplyGotoEventually(AbstractQuest quest, Branch branch, boolean completed, Goto customGoto, Event event, Player eventPlayer,
			UUID individual, @Nullable QuestCallProgress call, WrapperInteger branchIndex, List<Branch> branchesToProgress) {
		Goto goto_ = customGoto;
		WorkerQC.inst().logSpam(quest, event, eventPlayer, () -> "> Must apply goto " + customGoto);

		if ((goto_ == null || goto_.getType().equals(GotoType.NONE)) && completed) {
			goto_ = branch.parseGoto(quest);
			WorkerQC.inst().logSpam(quest, event, eventPlayer, () -> "> Replaced goto by " + branch.parseGoto(quest));
		}
		if (completed || (goto_ != null && !goto_.getType().equals(GotoType.NONE))) { // if completed, apply goto in all cases ; a null goto will stop the
																						// branch

			// new Error("[QCDBG] Applying goto " + goto_ + ", thread " + Thread.currentThread().getName() + ", from call " +
			// call.getType() + ", event " + (event == null ? null : event.getClass().getSimpleName()) + ", object result was " +
			// branchResult + ", affected branches " + affectedBranches).printStackTrace();

			Pair<Boolean, Branch> gotoResult = QuestUtilsFlow.applyGoto(quest, branch, event, goto_, individual, null);
			if (gotoResult.getA()) {
				// quest end, return
				if (goto_.getType().isQuestEnd()) {
					return true;
				}
				// new branch, eventually progress it next
				else if (gotoResult.getB() != null) {
					if (!shouldWaitToProgress(call, gotoResult.getB().getObject(quest))) {
						branchesToProgress.add(branchIndex.get() + 1, gotoResult.getB());
					}
				}
				// new object, eventually progress this branch again next
				else if (goto_.getType().equals(GotoType.OBJECT)) {
					AbstractElementQuestObject next = branch.getObject(quest);
					if (call != null && !shouldWaitToProgress(call, next)) {
						branchIndex.alter(-1);
					}
				}
			}
		}

		return false;
	}

	// ----------------------------------------------------------------------------------------------------
	// Utils
	// ----------------------------------------------------------------------------------------------------

	public static final RWWeakHashMap<AbstractQuest, Object> shouldNotUpdateVisualsNow = new RWWeakHashMap<>(5, 1f); // used after all branches are progressed
	public static final ImmutableBooleanPair ERROR_SYNC = ImmutableBooleanPair.of(false, false);
	public static final ImmutableBooleanPair ERROR_LOCK = ImmutableBooleanPair.of(false, false);

	private static boolean shouldWaitToProgress(QuestCallProgress call, AbstractElementQuestObject next) {
		// if two event objects follow each other, don't progress it instantly
		// this prevents progression to count twice (and avoids any complications)
		if (call.getEvent() != null) {
			if (next.getType() instanceof QuestObjectTypeEvent) {
				return true;
			}
			if (next.getType() instanceof QuestObjectTypeDelegate) {
				return ((QuestObjectTypeDelegate) next.getType()).parseDelegates((ElementQuestObject) next, call).stream()
						.anyMatch(obj -> obj.getType() instanceof QuestObjectTypeEvent);
			}
		}
		return false;

		// previously only for diverge. comment :
		// if two diverge events follow each other, wait to progress it (don't progress it in the same event call)
		// --> in the case where we want to restart the choice in the same call (eventually after a few objects of progression
		// in this call and then looping back),
		// the event stored in the call will still contain a choice, therefore causing an infinite loop at worst, or an unwanted
		// choice at best
		// no worries for the choices to be sent, they'll be sent (on "branch/object start")
		// #1165
		// return call.getEvent() != null && call.getEvent().getClass().getName().toLowerCase().contains("diverge") &&
		// next.getType().getClass().getName().toLowerCase().contains("diverge");
	}

}
