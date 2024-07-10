package com.guillaumevdn.questcreator.lib.quest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.bukkit.BukkitThread;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.nbt.NBTItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.wrapper.Wrapper;
import com.guillaumevdn.gcore.lib.wrapper.WrapperBoolean;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.api.BranchStopEvent;
import com.guillaumevdn.questcreator.api.QuestStopEvent;
import com.guillaumevdn.questcreator.data.quest.BoardQuests;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.checkpoint.Checkpoint;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.pool.PoolUtils;
import com.guillaumevdn.questcreator.lib.queue.QueueUtils;

/**
 * @author GuillaumeVDN
 */
public final class QuestUtilsFlowStop {

	public static boolean attemptStopOrLeave(Quest quest, UUID player, QuestStopCause stopCause) {
		return attemptStopOrLeave(quest, player, stopCause, false);
	}

	public static boolean attemptStopOrLeave(Quest quest, UUID player, QuestStopCause stopCause, boolean force) {
		QuestUserRole role = quest.getRole(player);
		if (role != null) {
			return role.equals(QuestUserRole.LEADER) ? attemptStop(quest, stopCause, force) : attemptLeave(quest, player);
		}
		return false;
	}

	public static boolean attemptStop(Quest quest, QuestStopCause stopCause) {
		return attemptStop(quest, stopCause, false);
	}

	public static boolean attemptStop(Quest quest, QuestStopCause stopCause, boolean force) {
		if (force || (PermissionQC.inst().questcreatorQuestStop.has(quest.getLeader()) && quest.getModel().getAllowLeaderStop().parse(quest).orElse(true))) {
			stopQuest(quest, stopCause, QuestEndType.CANCEL, null);
			return true;
		}
		WorkerQC.inst().logSpam(quest, null, null, () -> "Attempted to stop quest but no permission or isn't allowed");
		return false;
	}

	public static boolean attemptLeave(Quest quest, UUID player) {
		if (quest.getLeader().equals(player)) {
			throw new IllegalArgumentException("can't make the leader leave as coop");
		}
		if (PermissionQC.inst().questcreatorQuestLeave.has(player)
				&& quest.getPlayers().size() > quest.getModel().getMinActivePlayers().parse(quest).orElse(quest.getPlayers().size())) {
			leaveQuest(quest, player, true);
			return true;
		}
		WorkerQC.inst().logSpam(quest, null, null, () -> "Attempted to leave quest but no permission or isn't allowed");
		return false;
	}

	public static void stopBranch(AbstractQuest quest, Branch branch) {
		stopBranch(quest, branch, true);
	}

	static void stopBranch(AbstractQuest quest, Branch branch, boolean refreshToProcess) {
		Quest regularQuest = ObjectUtils.castOrNull(quest, Quest.class);
		if (branch.isIndividual()) {
			regularQuest.removeIndividualBranch(branch);
		} else {
			quest.removeBranch(branch);
		}
		if (refreshToProcess) {
			WorkerQC.inst().refreshQuestToProcess(quest);
		}
		LogUtils.log(LogType.BRANCH_STOPPED, quest, branch);
		Bukkit.getPluginManager().callEvent(new BranchStopEvent(regularQuest, branch));
		// update gps
		if (regularQuest != null) {
			QuestUtilsFlow.updateGPSCompass(regularQuest);
		}
	}

	public static void stopQuest(Quest quest, QuestStopCause cause, QuestEndType endType, Goto lastGoto) {
		stopQuest(quest, cause, endType, lastGoto, true);
	}

	public static void stopQuest(Quest quest, QuestStopCause stopCause, QuestEndType endType, Goto lastGoto, boolean executePostObjects) {
		if (quest.isStopping()) {
			return;
		}
		if (endType.equals(QuestEndType.COOP_LEAVE)) {
			throw new IllegalArgumentException("can't stop quest with end type COOP_LEAVE");
		}

		Player leader = quest.getOnlineLeader();
		ElementModel model = ConfigQC.models.getElement(quest.getModelId()).orNull();

		// assign stopped state
		quest.setStopping();
		quest.setState(QuestState.ENDED);

		// unregister quest (we remove it from the player's quests later)
		BoardQuests.inst().deleteElements(BukkitThread.ASYNC, CollectionUtils.asSet(quest.getUniqueId()), null);
		WorkerQC.inst().refreshQuestToProcess(quest);

		// reset camera mode
		QuestUtilsFlow.setCameraMode(quest, false);

		// reset players visibility
		if (quest.affectedPlayersVisibility.get()) {
			QuestUtilsFlow.updateVisibility(quest, true);
		}

		// stop gps
		QuestUtilsFlow.stopGPSCompass(quest, true);

		// execute post objects
		WrapperBoolean hasPostObjects = WrapperBoolean.of(false);
		if (model != null && executePostObjects) {
			List<Player> plList = quest.getOnlinePlayers();
			model.getEndObjects().getElement(endType).ifPresentDo(objects -> {
				hasPostObjects.set(!objects.isEmpty());
				// Bukkit.getLogger().info("[QCDBG] object values : " + objects.values());
				for (QuestObjectNode object : objects.values()) {
					// Bukkit.getLogger().info("object : " + object);
					// Bukkit.getLogger().info("object id is : " + object.getKey() + ", " + object.getId() + ", type " +
					// object.getTypeName());
					if (object.getActualValue() == null) {
						QuestCreator.inst().getMainLogger()
								.error("Invalid end object " + object.getId() + " in quest " + quest.getModelId() + " for end type " + endType);
					} else {
						WorkerQC.inst().logSpam(quest, null, null,
								() -> "> Performing end object " + object.getId() + " (" + object.getActualValue().getType().getId() + "), for end type "
										+ endType + " and players " + plList.stream().map(Player::getName).collect(Collectors.toList()));
						object.getActualValue().attemptToPerformInstantEffects(plList, quest, model, quest, null, endType, null);
					}
				}
			});
		}

		// prepare history element + notify players
		final QuestHistoryElement historyElement;
		final ActorRestriction completionRestriction;
		if (model != null) {
			historyElement = new QuestHistoryElement(quest.getModelId(), CollectionUtils.asList(quest.getPlayers()), quest.getPath().getFollowedPath().copy(),
					quest.getStarted(), System.currentTimeMillis(), quest.getPauseTime(), quest.getStartCause(), stopCause, endType);
			completionRestriction = model.getCompletion().getApplyActorRestriction().parse(quest).orNull();
			// notify players
			List<Player> coopPlayers = quest.getOnlinePlayers(QuestUserRole.COOP);
			ElementNotify notify = model.getCompletion().getNotify().getElement(endType).orNull();
			ElementNotify notifyCoop = model.getCompletion().getNotifyCoop().getElement(endType).orNull();
			if (!coopPlayers.isEmpty() && notifyCoop != null && !notifyCoop.isNotifyEmpty()) {
				notifyCoop.sendAll(coopPlayers, quest);
				if (leader != null && notify != null && !notify.isNotifyEmpty()) {
					notify.sendAll(CollectionUtils.asList(leader), quest);
				}
			} else if (notify != null && !notify.isNotifyEmpty()) {
				notify.sendAll(quest.getOnlinePlayers(), quest);
			}
		} else {
			historyElement = null;
			completionRestriction = null;
		}

		// parse groups
		Map<ElementGroup, List<ElementModel>> groups = new HashMap<>();
		if (model != null) {
			Set<ElementGroup> g = WorkerQC.inst().getModelsGroupsCache(quest.getParser()).get(model);
			if (g != null) {
				for (ElementGroup group : g) {
					groups.put(group, group.getQuests().parse(quest).orEmptyList());
				}
			}
		}

		Wrapper<String> debugWarnD = Wrapper.of("group rewards processing debug |" + "\nmodel : " + model + "\ngroups : "
				+ StringUtils.toTextString(", ", "=", groups) + "\nquest players : " + StringUtils.toTextString(", ", quest.getPlayers()));

		// remove quest from active quests + eventually add history element + eventually refund pool token + pool
		// streaks/rewards + group rewards
		boolean refundPoolToken = model != null && !stopCause.equals(QuestStopCause.POOL) && PoolUtils.mustRefundOnEndType(model, endType, quest);
		for (UUID player : quest.getPlayers()) {

			debugWarnD.set(debugWarnD.get() + "\n- preparing to process player " + player);

			UserQC.process(player, user -> {
				Player onlinePlayer = Bukkit.getPlayer(player);

				debugWarnD.set(debugWarnD.get() + "\n-- processing player " + player + ", " + (onlinePlayer == null ? "NULL" : onlinePlayer.getName()));

				// remove quest from active quests
				user.removeActiveQuest(quest.getModelId());
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserRemoveQuest(user.getUniqueId(), quest.getModelId())); // bungee ; update
																																		// instances that might
																																		// be cached on another
																																		// server

				// mark end objects to be performed when the guy reconnects
				if (model != null && hasPostObjects.get() && onlinePlayer == null && historyElement != null) {
					user.addAwaitingEndObject(model.getId(), endType, historyElement.getEnded());
					LogUtils.log(LogType.OBJECT_INSTANT_EFFECTS_AWAIT, quest, player);
					BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddAwaitingEndObject(user.getUniqueId(), model.getId(),
							QuestEndType.COOP_LEAVE, historyElement.getEnded())); // bungee ; update instances that might be cached on antother server
				}

				// history element
				if (historyElement != null && (completionRestriction == null || completionRestriction.match(player, quest))) {
					user.getQuestHistory().addElement(user, historyElement);
					BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddHistoryElement(user.getUniqueId(), historyElement)); // bungee ; update
																																			// instances that
																																			// might be cached
																																			// on another server
				}

				// pool token
				if (refundPoolToken) {
					user.getQuestPools().alterActualTokens(user, model.getId(), 1);
					BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddPoolToken(user.getUniqueId(), model.getId())); // bungee ; update
																																		// instances that might
																																		// be cached on another
																																		// server
				}

				// pool finish : add streaks and give rewards !
				if (endType.equals(QuestEndType.SUCCESS)) {
					PoolUtils.getPoolsToAddStreakToAfterCompletion(model, user, quest).forEach(pool -> {
						// add streak
						user.getQuestPools().alterStreak(user, pool, 1);
						BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddPoolStreak(user.getUniqueId(), pool.getId())); // bungee ; update
																																			// instances that
																																			// might be cached
																																			// on another server
						int streak = user.getQuestPools().getStreak(pool);

						// mark streak rewards to be given when the guy reconnects (if there are any)
						if (onlinePlayer == null) {
							if (pool.getRewards().values().stream().filter(reward -> streak >= reward.getMinStreak().parseGeneric().orElse(0)
									&& streak <= reward.getMaxStreak().parseGeneric().orElse(Integer.MAX_VALUE)).count() != 0L) {
								user.addAwaitingPoolReward(pool, streak);
								LogUtils.log(LogType.POOL_STREAK_AWAIT_REWARDS, player, pool, streak);
								BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddAwaitingPoolReward(user.getUniqueId(), pool.getId(), streak)); // bungee
																																									// ;
																																									// update
																																									// instances
																																									// that
																																									// might
																																									// be
																																									// cached
																																									// on
																																									// antother
																																									// server
							}
						}
						// if online, perform reward objects
						else {
							LogUtils.log(LogType.POOL_STREAK_GIVE_REWARDS, player, pool, streak);
							pool.getRewards().give(pool, streak, onlinePlayer, quest);
						}
					});
				} else {
					// reset pool streak if token isn't refunded ! otherwise we'll have no way to know if he actually deserves the reward.
					if (!refundPoolToken) {
						PoolUtils.getPoolsToAddStreakToAfterCompletion(model, user, quest).forEach(pool -> {
							user.getQuestPools().setStreak(user, pool, 0);
							BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserResetPoolStreak(user.getUniqueId(), pool.getId())); // bungee ;
																																				// update
																																				// instances
																																				// that might be
																																				// cached on
																																				// another
																																				// server
						});
					}
				}

				// group finish : give rewards !
				debugWarnD.set(debugWarnD.get() + "\n--- end type : " + endType);
				if (endType.equals(QuestEndType.SUCCESS)) {
					debugWarnD.set(debugWarnD.get() + "\n--- groups here : " + StringUtils.toTextString(", ", "=", groups));
					groups.forEach((group, groupQuests) -> {
						debugWarnD.set(debugWarnD.get() + "\n---- group " + group.getId());

						// no more quests active in the group
						if (groupQuests.stream().filter(q -> user.getCachedActiveQuest(q.getId()) != null).count() == 0L) { // FIXME ----- PROBLEM : NOT HERE
																															// -----
							// either just finished last quest if in order...
							boolean shouldGiveRewards = group.getExecutionOrder().parse(quest).orElse(true)
									? groupQuests.indexOf(model) == groupQuests.size() - 1
									: false; // FIXME ----- PROBLEM : DONT THINK ITS HERE -----
							debugWarnD.set(debugWarnD.get() + "\n---- shouldGiveRewards : " + shouldGiveRewards);

							// ... or finished all quests of the group (same completion count for each quest)
							if (!shouldGiveRewards) {
								int[] counts = groupQuests.stream()
										.mapToInt(q -> user.getQuestHistory().countElements(q.getId(), CollectionUtils.asList(QuestEndType.SUCCESS))).distinct()
										.toArray(); // FIXME ----- PROBLEM : DONT THINK ITS HERE -----
								debugWarnD.set(debugWarnD.get() + "\n---- counts : " + Arrays.toString(counts));
								if (counts.length == 1 && counts[0] != 0) { // if all completions equal to zero (because they haven't been granted the
																			// completion above and it's the first quest of the group), don't give rewards ;
																			// #1627
									shouldGiveRewards = true;
								}
								if (!shouldGiveRewards) {
									debugWarnD.set(debugWarnD.get() + "\n---- history counts : "
											+ StringUtils.toTextString(", ", groupQuests.stream().map(q -> q.getId() + "="
													+ user.getQuestHistory().countElements(q.getId(), CollectionUtils.asList(QuestEndType.SUCCESS)))));
								}
							}
							if (shouldGiveRewards) {
								// mark rewards to be given when the guy reconnects (if there are any)
								if (onlinePlayer == null) {
									debugWarnD.set(debugWarnD.get() + "\n---- not online");
									if (!group.getRewards().isEmpty()) {
										debugWarnD.set(debugWarnD.get() + "\n---- setting for later");
										user.addAwaitingGroupReward(group);
										LogUtils.log(LogType.GROUP_AWAIT_REWARDS, player, group);
										BungeeHandler
												.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddAwaitingGroupReward(user.getUniqueId(), group.getId())); // bungee
																																								// ;
																																								// update
																																								// instances
																																								// that
																																								// might
																																								// be
																																								// cached
																																								// on
																																								// antother
																																								// server
									}
								}
								// if online, perform reward objects
								else {
									debugWarnD.set(debugWarnD.get() + "\n---- online, giving rewards ; " + group.getRewards().keys());
									LogUtils.log(LogType.GROUP_GIVE_REWARDS, player, group); // FIXME ----- PROBLEM : NOT HERE -----
									group.getRewards().give(onlinePlayer, quest);
								}
							}
						}
					});
				}
			});
		}

		LogUtils.log(LogType.GROUP_GIVE_REWARDS_DEBUG, quest.getOnlineLeader(), quest, debugWarnD.get());

		// unlink quest items in player inventory
		quest.getOnlinePlayers().forEach(pl -> {
			try {
				boolean changed = false;
				for (int i = 0; i < pl.getInventory().getContents().length; ++i) {
					ItemStack it = pl.getInventory().getContents()[i];
					if (it != null && quest.equals(QuestUtils.getLinkedQuest(it))) {
						NBTItem nbt = new NBTItem(it);
						nbt.remove(QuestUtils.NBT_TAG_QUEST);
						it = nbt.getModifiedItem();
						pl.getInventory().setItem(i, it);
					}
				}
				if (changed) {
					pl.updateInventory();
				}
			} catch (Throwable error) {
				error.printStackTrace();
			}
		});

		// update scoreboard
		quest.getOnlinePlayers().forEach(pl -> WorkerQC.inst().getScoreboardManager().update(pl)); // no need to stop it, just update it, since it'll show a "no
																									// content" scoreboard if no quests are remaining

		// log/event
		LogUtils.log(LogType.QUEST_STOPPED, quest, stopCause);
		Bukkit.getPluginManager().callEvent(new QuestStopEvent(quest));

		// start new quests from goto
		if (lastGoto != null && lastGoto.getType().toString().contains("THEN_START")) {
			ElementModel newModel = lastGoto.getArguments().isEmpty() ? null : ConfigQC.models.getElement(lastGoto.getArguments().get(0)).orNull();
			if (newModel != null) {
				Party party = new Party(quest.getOnlineLeader(), quest.getOnlinePlayers(QuestUserRole.COOP));
				if (lastGoto.getType().toString().contains("BYPASS")) {
					QuestUtilsFlowStart.doStartQuest(newModel, party, QuestStartCause.GOTO);
				} else {
					QuestUtilsFlowStart.attemptStartOrNotifyErrors(newModel, party, PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, QuestStartCause.GOTO);
				}
			}
		}

		// start queues
		if (model != null) {
			QueueUtils.attemptStart(model);
		}

		// auto start quests
		quest.getOnlinePlayers().forEach(pl -> QuestUtilsFlowStart.autoStartQuests(pl));
	}

	public static void leaveQuest(Quest quest, UUID player, boolean executePostObjects) {
		if (quest.isStopping()) {
			return;
		}
		if (player.equals(quest.getLeader())) {
			throw new IllegalArgumentException("can't make the leader leave as coop");
		}

		ElementModel model = ConfigQC.models.getElement(quest.getModelId()).orNull();

		// reset camera mode
		QuestUtilsFlow.stopCameraModeEffects(quest);

		// reset players visibility
		if (quest.affectedPlayersVisibility.get()) {
			QuestUtilsFlow.updateVisibility(quest, true);
		}

		// remove player from quest and unregister from user
		quest.removePlayer(player);
		quest.removeIndividualBranches(player);
		quest.getPreCameraModeData().remove(player);
		Checkpoint checkpoint = quest.getCheckpoint();
		if (checkpoint != null && checkpoint.getSavedIndividualBranches() != null)
			checkpoint.getSavedIndividualBranches().remove(player);
		if (checkpoint != null && checkpoint.getSavedUserVariables() != null)
			checkpoint.getSavedUserVariables().remove(player);

		// update camera mode for the the remaining players
		QuestUtilsFlow.updateCameraMode(quest);

		// update player visibility for the remaining players
		if (quest.branchesStreamResult(s -> s.anyMatch(branch -> ((ElementQuestObject) branch.getObject(quest)).getHidePlayers().parse(quest).orElse(false)))) {
			QuestUtilsFlow.updateVisibility(quest, false);
		} else if (quest.affectedPlayersVisibility.get()) {
			QuestUtilsFlow.updateVisibility(quest, true);
		}

		// stop gps for player
		Player playerOnline = Bukkit.getPlayer(player);
		if (playerOnline != null) {
			QuestUtilsFlow.updateGPSCompass(playerOnline);
		}

		// execute post objects
		WrapperBoolean hasPostObjects = WrapperBoolean.of(false);
		if (model != null && playerOnline != null && executePostObjects) {
			model.getEndObjects().getElement(QuestEndType.COOP_LEAVE).ifPresentDo(objects -> {
				hasPostObjects.set(!objects.isEmpty());
				List<Player> plList = CollectionUtils.asList(playerOnline);
				for (QuestObjectNode object : objects.values()) {
					if (object.getActualValue() == null) {
						QuestCreator.inst().getMainLogger()
								.error("Invalid end object " + object.getId() + " in quest " + quest.getModelId() + " for end type " + QuestEndType.COOP_LEAVE);
					} else {
						WorkerQC.inst().logSpam(quest, null, null,
								() -> "> Performing end object " + object.getId() + " (" + object.getActualValue().getType().getId() + "), for end type "
										+ QuestEndType.COOP_LEAVE + " and players " + plList.stream().map(Player::getName).collect(Collectors.toList()));
						object.getActualValue().attemptToPerformInstantEffects(plList, quest, model, quest, null, QuestEndType.COOP_LEAVE, null);
					}
				}
			});
		}

		// prepare history element + notify players
		final QuestHistoryElement historyElement;
		if (model != null) {
			ActorRestriction completionRestriction = model.getCompletion().getApplyActorRestriction().parse(quest).orNull();
			if (completionRestriction == null || completionRestriction.match(player, quest)) {
				historyElement = new QuestHistoryElement(quest.getModelId(), CollectionUtils.asList(quest.getPlayers()),
						quest.getPath().getFollowedPath().copy(), quest.getStarted(), System.currentTimeMillis(), quest.getPauseTime(), quest.getStartCause(),
						QuestStopCause.COOP_LEAVE, QuestEndType.COOP_LEAVE);
			} else
				historyElement = null;
			// notify players
			model.getNotifyCoopPlayerLeave().sendAll(quest.getOnlinePlayers(), quest);
		} else {
			historyElement = null;
		}

		// remove quest from active quests + eventually add history element + eventually refund pool token + pool streaks
		boolean refundPoolToken = model != null && PoolUtils.mustRefundOnEndType(model, QuestEndType.COOP_LEAVE, quest);
		UserQC.process(player, user -> {
			// remove quest from active quests
			user.removeActiveQuest(quest.getModelId());
			BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserRemoveQuest(user.getUniqueId(), quest.getModelId())); // bungee ; update instances
																																	// that might be cached on
																																	// another server
			// mark end objects to be performed when the guy reconnects
			if (model != null && playerOnline == null && hasPostObjects.get() && historyElement != null) {
				user.addAwaitingEndObject(model.getId(), QuestEndType.COOP_LEAVE, historyElement.getEnded());
				LogUtils.log(LogType.OBJECT_INSTANT_EFFECTS_AWAIT, quest, player);
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddAwaitingEndObject(user.getUniqueId(), model.getId(), QuestEndType.COOP_LEAVE,
						historyElement.getEnded())); // bungee ; update instances that might be cached on another server
			}
			// history element
			if (historyElement != null) {
				user.getQuestHistory().addElement(user, historyElement);
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddHistoryElement(user.getUniqueId(), historyElement)); // bungee ; update
																																		// instances that might
																																		// be cached on another
																																		// server
			}
			// pool token
			if (refundPoolToken) {
				user.getQuestPools().alterActualTokens(user, model.getId(), 1);
				BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserAddPoolToken(user.getUniqueId(), model.getId())); // bungee ; update instances
																																	// that might be cached on
																																	// another server
			}
			// reset pool streak if token isn't refunded ! otherwise we'll have no way to know if he actually deserves the reward.
			else {
				PoolUtils.getPoolsToAddStreakToAfterCompletion(model, user, quest).forEach(pool -> {
					user.getQuestPools().setStreak(user, pool, 0);
					BungeeHandler.ifPresentDo(bungee -> bungee.sendUpdateCachedUserResetPoolStreak(user.getUniqueId(), pool.getId())); // bungee ; update
																																		// instances that might
																																		// be cached on another
																																		// server
				});
			}
		});

		// unlink quest items in player inventory
		if (playerOnline != null) {
			try {
				boolean changed = false;
				for (int i = 0; i < playerOnline.getInventory().getContents().length; ++i) {
					ItemStack it = playerOnline.getInventory().getContents()[i];
					if (it != null && quest.equals(QuestUtils.getLinkedQuest(it))) {
						NBTItem nbt = new NBTItem(it);
						nbt.remove(QuestUtils.NBT_TAG_QUEST);
						it = nbt.getModifiedItem();
						playerOnline.getInventory().setItem(i, it);
					}
				}
				if (changed) {
					playerOnline.updateInventory();
				}
			} catch (Throwable error) {
				error.printStackTrace();
			}
		}

		// update scoreboard
		if (playerOnline != null) {
			WorkerQC.inst().getScoreboardManager().update(playerOnline); // no need to stop it, just update it, since it'll show a "no content" scoreboard if no
																			// quests are remaining
		}

		// auto start quests
		if (playerOnline != null) {
			QuestUtilsFlowStart.autoStartQuests(playerOnline);
		}

		// log
		LogUtils.log(LogType.USER_LEFT_QUEST, Bukkit.getOfflinePlayer(player), quest);
	}

	public static void stopQuest(FunctionalQuest quest, boolean alterCompletions) {
		quest.setStopped(true);
		WorkerQC.inst().removeFunctionalQuest(quest);
		WorkerQC.inst().refreshQuestToProcess(quest); // this will remove the quest from toProcess cache
		if (alterCompletions) {
			UserQC.forCached(quest.getOnlineLeader(), user -> user.alterFunctionalQuestCompletions(quest.getModelId(), 1));
		}
		Bukkit.getPluginManager().callEvent(new QuestStopEvent(quest));
	}

}
