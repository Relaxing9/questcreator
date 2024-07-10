package com.guillaumevdn.questcreator.lib.branch;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;

import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScript;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.element.container.ElementPositionStay;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeDelegate;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.TypeDivergeChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.TypeDivergeGUI;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.ElementDivergenceObjects;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.ElementDivergenceObjectsList;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.TypeDivergeObjects;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall.QuestCallType;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultBranch;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultObject;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultType;
import com.guillaumevdn.questcreator.task.display.ParticlesUpdateTask;

/**
 * @author GuillaumeVDN
 */
public final class BranchUtilsProgress {

	public static final RWWeakHashMap<ObjectProgression, Long> lastAsyncUpdates = new RWWeakHashMap<>(5, 1f);
	private static final RWWeakHashMap<ObjectProgression, Long> lastObjectProgress = new RWWeakHashMap<>(5, 1f);
	private static final RWWeakHashMap<ObjectProgression, Integer> positionStayRemainingDelay = new RWWeakHashMap<>(5, 1f);

	public static Pair<QuestCallResultBranch, Goto> progressAttempt(QuestCallBranchProgress call) {
		/*
		 * // we don't have the lock somehow ; invalid call if (!call.getQuest().progressLock.isHeldByCurrentThread()) { throw
		 * new IllegalStateException("current thread doesn't hold the progress lock"); }
		 */

		// quest is not active
		if (!call.getQuest().getState().isRunning() || call.getQuest().isStopping()) {
			return Pair.of(QuestCallResultBranch.NONE, null);
		}
		WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
				() -> ">> Progressing " + call.getBranch().getBranchId() + "/" + call.getBranch().getObjectId());

		// must wait
		AbstractElementQuestObject mainObject = call.getBranch().getObject(call.getQuest());
		ElementQuestObject regularMainObject = ObjectUtils.castOrNull(mainObject, ElementQuestObject.class);
		if (call.getBranch().getWaitTicks() > 0) {
			// not a timer call
			if (!call.getType().equals(QuestCallType.PROGRESS_TIMER)) {
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">> Must wait, invalid call type");
				return Pair.of(QuestCallResultBranch.INVALID_WAITING_TIME_NOT_TIMER_CALL, null);
			}
			// still have to wait
			call.getBranch().setWaitTicks(call.getBranch().getWaitTicks() - call.getElapsedTicks().intValue());
			if (call.getBranch().getWaitTicks() > 0) {
				WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
						() -> ">> Must wait, remaining " + call.getBranch().getWaitTicks());
				return Pair.of(QuestCallResultBranch.INVALID_WAITING_TIME, null);
			}
			// waiting time is over so notify start
			LogUtils.log(LogType.BRANCH_START_DELAY_DONE, call.getQuest(), call.getBranch());
			if (call.getQuest() instanceof Quest) {
				BranchUtilsFlow.notifyStart((Quest) call.getQuest(), call.getBranch());
				// refresh to process, since now that the waiting time is over we might no longer need a timer call
				WorkerQC.inst().refreshQuestToProcess(call.getQuest());
			}
		}

		// time limit
		if (call.getType().equals(QuestCallType.PROGRESS_TIMER)) {
			if (call.getBranch().getTimeLimitTicks() > 0) {
				// limit is passed
				call.getBranch().setTimeLimitTicks(call.getBranch().getTimeLimitTicks() - call.getElapsedTicks().intValue());
				call.getQuest().setToSave();
				if (call.getBranch().getTimeLimitTicks() <= 0) {
					LogUtils.log(LogType.BRANCH_TIME_LIMIT_REACHED, call.getQuest(), call.getBranch());
					return Pair.of(QuestCallResultBranch.TIME_LIMIT_REACHED, mainObject.getTimeLimit().getFailGoto().parse(call).orNull());
				}
				// notify of time limit
				else if (call.getBranch().getTimeLimitTicks() % 20 == 0 && ConfigQC.timeLimitReminderSeconds.contains(call.getBranch().getTimeLimitTicks() / 20)
						&& regularMainObject != null) {
					regularMainObject.getTimeLimit().getReminder().sendAll(regularMainObject.getMatchingActorsOnline(call.getQuest(), call.getBranch()),
							Replacer.of("{time}", () -> StringUtils.formatDurationTicks(call.getBranch().getTimeLimitTicks())));
				}
			}
		}

		// get objects
		List<AbstractElementQuestObject> objects = new ArrayList<>();
		boolean objectsExecuteInOrder = false;
		int objectsRequired = 1;
		QuestObjectTypeDelegate delegate = ObjectUtils.castOrNull(mainObject.getType(), QuestObjectTypeDelegate.class);
		if (delegate != null) {
			objects.addAll(delegate.parseDelegates(regularMainObject, call));
			objectsExecuteInOrder = delegate.parseOrderedDelegates(regularMainObject, call).orElse(false);
			objectsRequired = delegate.parseRequiredDelegates(regularMainObject, call).orElse(objects.size());
			if (objectsRequired > objects.size())
				objectsRequired = objects.size();
		} else {
			objects.add(mainObject);
		}
		WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
				() -> ">> Found objects " + objects.stream().map(AbstractElementQuestObject::getId).collect(Collectors.toList()));

		// check objects
		List<AbstractElementQuestObject> completed = new ArrayList<>();
		List<AbstractElementQuestObject> justProgressed = new ArrayList<>();
		List<AbstractElementQuestObject> justCompleted = new ArrayList<>();
		boolean invalidTimerThread = false;
		for (AbstractElementQuestObject objectElement : objects) {
			ElementQuestObject regularObjectElement = ObjectUtils.castOrNull(objectElement, ElementQuestObject.class);
			ObjectProgression progression = call.getBranch().getObjectProgression().get(objectElement.getId());

			// already completed, just mark it as such (to avoid re-sending complete notify and such, but to still count it in
			// DIVERGE_OBJECTS and such)
			// at this point, we're sure that if it's complete, it's not due to some kind of thread error (because of the quest
			// progress lock), so we can safely do this again
			if (progression.isComplete()) {
				completed.add(objectElement);
				continue;
			}

			// do not progress more objects than we need
			if (completed.size() >= objectsRequired) {
				break;
			}

			// progress
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
					() -> ">>> Object " + objectElement.getId() + ", progression " + progression.serializeParts());
			Pair<QuestCallResultObject, Goto> objectResult = objectElement.getType().call(objectElement, call);
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
					() -> ">>> result " + objectResult + ", custom goto is " + objectResult.getB());

			// find out wether we should do all visual updates (scoreboard, progress notify, progress paticles, ...) if we're in an
			// async timer call
			// exception : if we have dynamic progression and dynamically progressed this quest, then force update (usually dynamic
			// progression will be on "NONE" objects so in async timers)
			boolean shouldUpdateVisualsAndMisc = true;
			if (objectResult.getA().equals(QuestCallResultObject.PROGRESSED_DYNAMIC)
					|| objectResult.getA().equals(QuestCallResultObject.PROGRESSED_DYNAMIC_CANCELLED_EVENT)) {
				QuestUtilsProgress.shouldNotUpdateVisualsNow.remove(call.getQuest());
			} else if (call.getType().equals(QuestCallType.PROGRESS_TIMER) && !Bukkit.isPrimaryThread()) {
				if (System.currentTimeMillis() - lastAsyncUpdates.computeIfAbsent(progression, __ -> 0L) <= 990L) {
					shouldUpdateVisualsAndMisc = false;
					QuestUtilsProgress.shouldNotUpdateVisualsNow.put(call.getQuest(), new Object());
				} else {
					lastAsyncUpdates.put(progression, System.currentTimeMillis());
				}
			}

			// completed
			if (objectResult.getA().getType().equals(QuestCallResultType.COMPLETE)) {
				completed.add(objectElement);
				justCompleted.add(objectElement);
				call.getBranch().setLastObjectProgression(System.currentTimeMillis());
				if (objectElement.getAddToHistory().directParseOrElse(call, true)) {
					call.getQuest().getPath().getFollowedPath().add(new QuestPathObject(call.getBranch().getBranchId(), objectElement.getId(),
							regularObjectElement == null ? null : objectElement.getType().getCompletionExtra(regularObjectElement, call)));
				}
				call.getQuest().getPath().setLastObject(call.getBranch().getBranchId(), objectElement.getId());
				call.getQuest().setLastUpdate(System.currentTimeMillis());
				lastObjectProgress.remove(progression);

				// if this is a delegate object, send the complete notify for the sub object that was just completed
				if (delegate != null) {
					objectElement.getCompleteNotify().sendAll(call.getQuest(), call.getBranch(), objectElement, call.getQuest());
					if (regularObjectElement != null) {
						ParticleScript completeScript = regularObjectElement.getCompleteNotifyParticleScript().parse(call).orNull();
						Position completeScriptPosition = completeScript == null ? null : regularObjectElement.directParseOrNull("position", call);
						if (completeScriptPosition != null && completeScriptPosition.canFindRandom()) {
							ParticlesUpdateTask.startOther(completeScript, regularObjectElement.getMatchingActorsOnline(call.getQuest(), call.getBranch()),
									() -> completeScriptPosition.findRandom(), false);
						}
					}
				}
			}
			// affected
			else if (objectResult.getA().getType().equals(QuestCallResultType.AFFECTED)) {
				justProgressed.add(objectElement);
				call.getBranch().setLastObjectProgression(System.currentTimeMillis());
				call.getQuest().getPath().setLastObject(call.getBranch().getBranchId(), objectElement.getId());
				call.getQuest().setLastUpdate(System.currentTimeMillis());
				lastObjectProgress.put(progression, System.currentTimeMillis());
				// progress notify
				// if (shouldUpdateVisualsAndMisc && regularObjectElement != null && ((Quest) call.getQuest()).hasActiveBranch(true,
				// false) /* don't send if we have nothing to say */) {
				if (shouldUpdateVisualsAndMisc && regularObjectElement != null && regularObjectElement.getProgressNotify().readContains()) {
					regularObjectElement.getProgressNotify().sendAll((Quest) call.getQuest(), call.getBranch(), regularObjectElement, call.getQuest());
				}
				// must execute objects in order and this one isn't done ; so return or at least break
				if (objectsExecuteInOrder) {
					// has a custom goto, return anyway
					if (objectResult.getB() != null) {
						return Pair.of(QuestCallResultBranch.COMPLETED, objectResult.getB());
					} else {
						WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
								() -> ">>> Objects must progress in order and this one isn't over");
						break;
					}
				}
			}
			// invalid timer thread
			else if (objectResult.getA().equals(QuestCallResultObject.INVALID_TIMER_THREAD)) {
				invalidTimerThread = true;
			}
			// not affected at all
			else {
				// position stay ?
				if (call.getTimerTicks() != null && objectElement.getType().asEvent() != null) {
					ElementPositionStay positionStay = objectElement.getElementAs("position_stay");
					if (positionStay != null && positionStay.readContains()) {
						// no match position, or invalid call type (-> check the position here)
						if (objectResult.getA().equals(QuestCallResultObject.NO_MATCH_POSITION)
								|| (objectResult.getA().equals(QuestCallResultObject.INVALID_CALL_NOT_EVENT)
										&& !objectElement.getType().asEvent().positionMatch(regularMainObject, call))) {
							// delay
							Long warningDelay = positionStay.getWarningDelay().parse(call).orNull();
							if (warningDelay != null) {
								int remainingTicks = positionStayRemainingDelay.compute(progression,
										(__, curr) -> curr == null ? (int) (warningDelay / 50L) : curr - call.getElapsedTicks().intValue());
								if (remainingTicks > 0) {
									// still time ; maybe send notify
									if (regularObjectElement != null && call.getTimerTicks() % 20L == 0L
											&& ConfigQC.timeLimitReminderSeconds.contains((int) Math.floor(((double) remainingTicks) / 20d))) {
										positionStay.getWarningNotify().sendAll((Quest) call.getQuest(), call.getBranch(), regularObjectElement,
												call.getQuest().cloneReplacer().with("{time}", () -> StringUtils.formatDurationTicks(remainingTicks, false)));
									}
								}
								// le délai accordé est écoulé ! veuillez rembourser les intérêts !
								else {
									Goto failGoto = positionStay.getFailGoto().parse(call).orNull();
									if (failGoto != null) {
										return Pair.of(QuestCallResultBranch.TIME_LIMIT_REACHED, failGoto);
									}
								}
							}
							// no delay, maybe instantly fail goto
							else {
								Goto failGoto = positionStay.getFailGoto().parse(call).orNull();
								if (failGoto != null) {
									return Pair.of(QuestCallResultBranch.TIME_LIMIT_REACHED, failGoto);
								}
							}
						}
						// position matches ; reset delay
						else {
							positionStayRemainingDelay.remove(progression);
						}
					}
				}
				// send update notify
				if (shouldUpdateVisualsAndMisc && regularObjectElement != null
						&& (!regularObjectElement.getUpdateNotify().isNotifyEmpty() || !regularObjectElement.getUpdateNotifyParticleScript().readContains())) {
					long repeat = regularObjectElement.getUpdateNotifyDelay().parse(call).orElse(30000L);
					if (System.currentTimeMillis() - lastObjectProgress.computeIfAbsent(progression,
							__ -> System.currentTimeMillis() /* not progressed yet ; don't send update now */) >= repeat) {
						lastObjectProgress.put(progression, System.currentTimeMillis());
						// notify
						regularObjectElement.getUpdateNotify().sendAll((Quest) call.getQuest(), call.getBranch(), regularObjectElement, call.getQuest());
						// particle script
						ParticleScript notifyScript = regularObjectElement.getUpdateNotifyParticleScript().parse(call).orNull();
						if (notifyScript != null) {
							Position notifyScriptPosition = regularObjectElement.directParseOrNull("update_notify_particle_script_position", call);
							if (notifyScriptPosition == null || !notifyScriptPosition.canFindRandom())
								notifyScriptPosition = regularObjectElement.directParseOrNull("position", call);
							if (notifyScriptPosition != null && notifyScriptPosition.canFindRandom()) {
								final Position p = notifyScriptPosition; // pepega
								ParticlesUpdateTask.startOther(notifyScript, regularObjectElement.getMatchingActorsOnline(call.getQuest(), call.getBranch()),
										() -> p.findRandom(), false);
							}
						}
					}
				}
				// resend diverge choices
				Quest regularQuest = ObjectUtils.castOrNull(call.getQuest(), Quest.class);
				if (shouldUpdateVisualsAndMisc) {
					// chat
					TypeDivergeChat divergeChat = ObjectUtils.castOrNull(objectElement.getType(), TypeDivergeChat.class);
					if (divergeChat != null && System.currentTimeMillis() - divergeChat.getLastSendChoice(call.getQuest()) >= objectElement
							.directParseOrElse("repeat_delay", call, 30000L)) {
						if (regularObjectElement != null) {
							regularObjectElement.getStartNotify().sendAll(call.getQuest(), call.getBranch(), regularObjectElement, call.getQuest());
							divergeChat.sendChoices(call.getQuest(), call.getBranch(), regularObjectElement,
									call.getBranch().getObjectProgression(regularObjectElement.getId()));
						}
					}
					// gui
					if (regularQuest != null) {
						TypeDivergeGUI divergeGUI = ObjectUtils.castOrNull(objectElement.getType(), TypeDivergeGUI.class);
						if (divergeGUI != null && System.currentTimeMillis() - divergeGUI.getLastOpenedGUI(regularQuest) >= objectElement
								.directParseOrElse("reopen_delay", call, 30000L)) {
							if (regularObjectElement != null) {
								regularObjectElement.getStartNotify().sendAll(regularQuest, call.getBranch(), regularObjectElement, call.getQuest());
								divergeGUI.openChoiceSelector(regularQuest, call.getBranch(), regularObjectElement);
							}
						}
					}
				}
			}

			// has a custom goto, return anyway
			if (objectResult.getB() != null && !objectResult.getB().getType().equals(GotoType.NONE)) {
				return Pair.of(QuestCallResultBranch.COMPLETED, objectResult.getB());
			}
		}

		// invalid timer thread and no other progress
		if (invalidTimerThread && justCompleted.isEmpty() && justProgressed.isEmpty()) {
			WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(), () -> ">> Invalid timer thread");
			return Pair.of(QuestCallResultBranch.INVALID_TIMER_THREAD, null);
		}

		// objects diverge
		TypeDivergeObjects diverge = ObjectUtils.castOrNull(mainObject.getType(), TypeDivergeObjects.class);
		if (diverge != null) {
			// completed an object
			for (AbstractElementQuestObject completedObject : completed) {
				ElementDivergenceObjects divergence = mainObject.getElementAs("choices", ElementDivergenceObjectsList.class).values().stream()
						.filter(div -> completedObject.getId().equalsIgnoreCase(div.getObject().parse(call).ifPresentMap(QuestObjectNode::getId).orNull()))
						.findFirst().orElse(null);
				if (divergence != null) {
					Goto goto_ = divergence == null ? null : divergence.getGoto().parse(call).orNull();
					if (goto_ != null) {
						if (!divergence.getConditions().match(call.getQuest(), call, false).isValid()) {
							WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
									() -> ">> Diverge objects, completed object " + completedObject.getId() + " but conditions don't match");
						} else {
							divergence.getConditions().takeIfNeededAndSupported(call.getQuest(), call);
							WorkerQC.inst().logSpam(call.getQuest(), call.getEvent(), call.getEventPlayer(),
									() -> ">> Diverge objects, completed object " + completedObject.getId() + ", applying goto " + goto_);
							if (completedObject.getAddToHistory().directParseOrElse(call, true)) {
								call.getQuest().getPath().getFollowedPath()
										.add(new QuestPathObject(call.getBranch().getBranchId(), completedObject.getId(), divergence.getId()));
							}
							return Pair.of(QuestCallResultBranch.COMPLETED, goto_);
						}
					}
				}
			}
		}

		// return result
		if (completed.size() >= objectsRequired) {
			return Pair.of(QuestCallResultBranch.COMPLETED, null);
		} else if (!justProgressed.isEmpty() || !justCompleted.isEmpty()) {
			return Pair.of(QuestCallResultBranch.PROGRESSED, null);
		}
		return Pair.of(QuestCallResultBranch.NONE, null);
	}

}
