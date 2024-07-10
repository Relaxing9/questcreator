package com.guillaumevdn.questcreator.lib.object.type.server.actions;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.guillaumevdn.gcore.lib.chat.JsonMessage;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Compat;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.particle.Particle;
import com.guillaumevdn.gcore.lib.compatibility.sound.Sound;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.ElementNPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.legacy_npc.navigation.navigator.Navigator;
import com.guillaumevdn.gcore.lib.location.PointTolerance;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.location.position.type.single.PositionSingle;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScript;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.citizens.NavigatingCitizensNPC;
import com.guillaumevdn.questcreator.integration.legacy_npc.NavigatingLegacyNPC;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalBranch;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalModel;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.logging.LogType;
import com.guillaumevdn.questcreator.lib.logging.LogUtils;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.AllowWaitAfterMatchFail;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimer;
import com.guillaumevdn.questcreator.lib.object.type.server.TypeServerCommandsPerform;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;
import com.guillaumevdn.questcreator.task.display.ParticlesUpdateTask;

/**
 * @author GuillaumeVDN
 */
public class TypeServerActions extends QuestObjectTypeTimer {

	public TypeServerActions(String id) {
		super(id, CommonMats.COMMAND_BLOCK, PositionNeed.OPTIONAL, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				AllowWaitAfterMatchFail.YES, ProgressionThread.ASYNC);
	}

	// ----- elements/goals
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementServerActionList(object, "actions", Need.required(), TextEditorQC.descriptionObjectTypeServerActionsActions));
		object.addBoolean("complete_journal_entry_messages", Need.optional(false), TextEditorQC.descriptionObjectTypeServerActionsCompleteJournalEntryMessage);
	}

	@Override
	public ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest) {
		return new ObjectProgression(-1d, (double) object.parseElementAsList("actions", ServerAction.class, quest).orEmptyList().size() + 1); // + 1 so all the
																																				// completion
																																				// logic is done
																																				// manually
																																				// below
	}

	@Override
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		return true;
	}

	// ----- call
	private RWWeakHashMap<ObjectProgression, Long> waitingEnd = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<ObjectProgression, String> waitingPrompt = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<ObjectProgression, AbstractQuest> waitingPromptSneak = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<ObjectProgression, NavigatingCitizensNPC> citizensNPCsWaitingForCompletion = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<Object, Object> citizensNPCsNotWaiting = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<ObjectProgression, NavigatingLegacyNPC> legacyNPCsWaitingForCompletion = new RWWeakHashMap<>(1, 1f);
	public RWWeakHashMap<Navigator, Object> legacyNPCsNotWaiting = new RWWeakHashMap<>(1, 1f);

	@Override
	protected void performEffectsAndAlterProgression(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression,
			List<UUID> players, List<Player> playersOnline) {
		// must wait for something
		if (System.currentTimeMillis() < waitingEnd.getOrDefault(progression, 0L)) {
			return;
		}

		if (waitingPrompt.containsKey(progression)) {
			return;
		}
		if (waitingPromptSneak.containsKey(progression)) {
			return;
		}

		NavigatingCitizensNPC activeCitizensNPC = citizensNPCsWaitingForCompletion.get(progression);
		if (activeCitizensNPC != null && !activeCitizensNPC.update(playersOnline, call)) {
			return;
		}

		NavigatingLegacyNPC activeLegacyNPC = legacyNPCsWaitingForCompletion.get(progression);
		if (activeLegacyNPC != null && !activeLegacyNPC.update(playersOnline, call)) {
			return;
		}

		// done
		progression.alterDefault(1d);
		List<ServerAction> actions = object.parseElementAsList("actions", ServerAction.class, call).orEmptyList();
		if (progression.getDefault().getA() >= actions.size()) {
			progression.completeDefault();
			return;
		}

		// next action
		ServerAction action = null;
		try {
			action = actions.get(progression.getDefault().getA().intValue());
			Quest regularQuest = ObjectUtils.castOrNull(call.getQuest(), Quest.class);
			FunctionalQuest functionalQuest = ObjectUtils.castOrNull(call.getQuest(), FunctionalQuest.class);
			final ServerAction actionF = action; // pepega

			// WAIT_TICKS <ticks>
			if (action.getType().equals(ServerActionType.WAIT_TICKS)) {
				long ticks = action.getValidLongArgument(0);
				waitingEnd.put(progression, System.currentTimeMillis() + (ticks * 50L));
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', waiting " + ticks + " tick(s)");
				return;
			}
			// PROMPT_NEXT <message>
			else if (action.getType().equals(ServerActionType.PROMPT_NEXT)) {
				String id = StringUtils.generateRandomAlphanumericString(10);
				waitingPrompt.put(progression, id);
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', prompting next, id " + id);

				// notify
				JsonMessage message = new JsonMessage();
				message.append(StringUtils.format(action.getValidArguments())).setHover(TextQC.textServerActionPromptNext.parseLine())
						.setCommand("/qc prompt " + id).build();
				message.send(playersOnline);
				return;
			}
			// PROMPT_NEXT_SNEAK [message]
			else if (action.getType().equals(ServerActionType.PROMPT_NEXT_SNEAK)) {
				waitingPromptSneak.put(progression, call.getQuest());
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', prompting next");

				if (!action.getArguments().isEmpty()) {
					PlayerUtils.sendMessage(playersOnline, StringUtils.format(action.getValidArguments()));
				}
				return;
			}
			// START_BRANCH <branch>
			else if (action.getType().equals(ServerActionType.START_BRANCH)) {
				if (regularQuest != null) {
					ElementBranch branch = regularQuest.getModel().getBranches().getActualValue(action.getValidArgument(0)).orNull();
					if (branch != null) {
						WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', starting branch " + branch.getId());
						QuestUtilsFlowStart.startBranch(regularQuest, branch, call.getBranch().getIndividual());
					}
				} else {
					ElementFunctionalBranch branch = functionalQuest.getModel().getBranches().getValue(action.getValidArgument(0)).orNull();
					if (branch != null) {
						WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', starting branch " + branch.getId());
						QuestUtilsFlowStart.startBranch(functionalQuest, branch);
					}
				}
			}
			// STOP_BRANCH <branch>
			else if (action.getType().equals(ServerActionType.STOP_BRANCH)) {
				Branch br;
				if (regularQuest != null) {
					ElementBranch branch = regularQuest.getModel().getBranches().getActualValue(action.getValidArgument(0)).orNull();
					br = branch == null ? null
							: (call.getBranch().getIndividual() != null ? regularQuest.getIndividualBranch(call.getBranch().getIndividual(), branch.getId())
									: regularQuest.getBranch(branch.getId()));
				} else {
					ElementFunctionalBranch branch = functionalQuest.getModel().getBranches().getValue(action.getValidArgument(0)).orNull();
					br = functionalQuest.getBranch(branch.getId());
				}
				if (br != null) {
					WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', stopping branch " + br.getBranchId());
					QuestUtilsFlowStop.stopBranch(call.getQuest(), br);
				}
			}
			// START_INDIVIDUAL_BRANCH <branch> [actor restriction]
			else if (action.getType().equals(ServerActionType.START_INDIVIDUAL_BRANCH)) {
				if (regularQuest != null) {
					ElementBranch branch = regularQuest.getModel().getBranches().getActualValue(action.getValidArgument(0)).orNull();
					WorkerQC.inst().logSpam(call.getQuest(), null, null,
							() -> ">>>> server action '" + actionF + "', starting individual branch " + branch.getId());
					ActorRestriction actorRestriction = action.getArguments().size() == 1 ? null
							: SerializerQC.ACTOR_RESTRICTION.deserialize(action.getValidArguments(1));
					(actorRestriction == null ? players : actorRestriction.getMatching(regularQuest, call.getBranch(), (ElementQuestObject) object))
							.forEach(player -> QuestUtilsFlowStart.startBranch(regularQuest, branch, player));
				}
			}
			// START_QUEST <quest> [actor restriction]
			else if (action.getType().equals(ServerActionType.START_QUEST)) {
				ElementModel model = ConfigQC.models.getElement(action.getValidArgument(0)).orNull();
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', starting quest " + model.getId());
				ActorRestriction actorRestriction = regularQuest == null || action.getArguments().size() == 1 ? null
						: SerializerQC.ACTOR_RESTRICTION.deserialize(action.getValidArguments(1));
				(actorRestriction == null ? players : actorRestriction.getMatching(regularQuest, call.getBranch(), (ElementQuestObject) object)).stream()
						.map(uuid -> Bukkit.getPlayer(uuid)).filter(elem -> elem != null).forEach(player -> QuestUtilsFlowStart
								.attemptStartOrNotifyErrors(model, new Party(player), PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE, QuestStartCause.GOTO));
			}
			// STOP_QUEST <quest> <end type> [actor restriction]
			else if (action.getType().equals(ServerActionType.STOP_QUEST)) {
				ElementModel model = ConfigQC.models.getElement(action.getValidArgument(0)).orNull();
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', stopping quest " + model.getId());
				QuestEndType endType = action.getValidEnumTypeArgument(QuestEndType.class, 1);
				ActorRestriction actorRestriction = regularQuest == null || action.getArguments().size() == 1 ? null
						: SerializerQC.ACTOR_RESTRICTION.deserialize(action.getValidArguments(2));
				(actorRestriction == null ? players : actorRestriction.getMatching(regularQuest, call.getBranch(), (ElementQuestObject) object)).stream()
						.map(uuid -> UserQC.cachedOrNull(uuid)).filter(elem -> elem != null).map(user -> user.getCachedActiveQuest(model.getId()))
						.filter(elem -> elem != null).forEach(quest -> QuestUtilsFlowStop.stopQuest(quest, QuestStopCause.GOTO, endType, null));
			}
			// START_FUNCTIONAL_QUEST <quest> [actor restriction]
			else if (action.getType().equals(ServerActionType.START_QUEST)) {
				ElementFunctionalModel model = ConfigQC.functionalModels.getElement(action.getValidArgument(0)).orNull();
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', starting functional quest " + model.getId());
				ActorRestriction actorRestriction = regularQuest == null || action.getArguments().size() == 1 ? null
						: SerializerQC.ACTOR_RESTRICTION.deserialize(action.getValidArguments(1));
				(actorRestriction == null ? players : actorRestriction.getMatching(regularQuest, call.getBranch(), (ElementQuestObject) object)).stream()
						.map(uuid -> Bukkit.getPlayer(uuid)).filter(elem -> elem != null).forEach(player -> QuestUtilsFlowStart.doStartQuest(player, model));
			}
			// STOP_FUNCTIONAL_QUEST <quest> [actor restriction]
			else if (action.getType().equals(ServerActionType.STOP_QUEST)) {
				ElementFunctionalModel model = ConfigQC.functionalModels.getElement(action.getValidArgument(0)).orNull();
				WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', stopping functional quest " + model.getId());
				ActorRestriction actorRestriction = regularQuest == null || action.getArguments().size() == 1 ? null
						: SerializerQC.ACTOR_RESTRICTION.deserialize(action.getValidArguments(1));
				(actorRestriction == null ? players : actorRestriction.getMatching(regularQuest, call.getBranch(), (ElementQuestObject) object)).stream()
						.map(uuid -> Bukkit.getPlayer(uuid)).filter(elem -> elem != null)
						.map(player -> WorkerQC.inst().getFunctionalQuest(player, model.getId()).orNull()).filter(elem -> elem != null)
						.forEach(quest -> QuestUtilsFlowStop.stopQuest(quest, true));
			}
			// CITIZENS_NPC_NAVIGATE <npc id> [custom location instead of position setting] [wait for completion] [wait for players
			// radius]
			else if (action.getType().equals(ServerActionType.CITIZENS_NPC_NAVIGATE)) {
				if (QuestCreator.inst().getIntegration("Citizens").isActivated()) {
					boolean hasQuickTarget = false;
					Position target = null;
					if (action.getArguments().size() >= 2) {
						target = new PositionSingle(Serializer.LOCATION.deserialize(action.getValidArgument(1)), PointTolerance.STRICT);
						if (target != null) {
							hasQuickTarget = true;
						}
					}
					if (target == null) {
						target = findRandomPosition(object, action, call);
					}
					if (target != null) {
						int npcId = action.getValidIntArgument(0);
						net.citizensnpcs.api.npc.NPC npc = net.citizensnpcs.api.CitizensAPI.getNPCRegistry().getById(action.getValidIntArgument(0));
						if (npc != null) {
							boolean waitForCompletion = action.getArguments().size() < (hasQuickTarget ? 3 : 2) ? true
									: action.getValidBooleanArgument(hasQuickTarget ? 2 : 1);
							double waitForPlayersRadius = action.getArguments().size() < (hasQuickTarget ? 4 : 3) ? 0d
									: action.getValidDoubleArgument(hasQuickTarget ? 3 : 2);
							// attempt start
							// attempt start
							activeCitizensNPC = new NavigatingCitizensNPC(npc, target, waitForPlayersRadius, null, null);
							if (activeCitizensNPC.attemptStart(playersOnline, call.getQuest())) {
								WorkerQC.inst().logSpam(call.getQuest(), null, null,
										() -> ">>>> server action '" + actionF + "', started navigation for npc " + npc.getId());
								// maybe wait for completion
								if (waitForCompletion) {
									citizensNPCsWaitingForCompletion.put(progression, activeCitizensNPC);
								} else {
									citizensNPCsNotWaiting.put(activeCitizensNPC.getCurrentGoal(), new Object());
								}
							} else {
								WorkerQC.inst().logSpam(call.getQuest(), null, null,
										() -> ">>>> server action '" + actionF + "', couldn't start navigation, teleporting npc " + npc.getId());
								npc.teleport(activeCitizensNPC.getTarget().findRandom(), TeleportCause.PLUGIN); // couldn't start, at least teleport
							}

						} else {
							WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', unknown npc " + npcId);
						}
					}
				}
			}
			// GCORE_NPC_NAVIGATE <npc id> [custom location instead of position setting] [wait for completion] [wait for players
			// radius]
			else if (action.getType().equals(ServerActionType.GCORE_NPC_NAVIGATE)) {
				if (NPCManager.inst() != null) {
					boolean hasQuickTarget = false;
					Position target = null;
					if (action.getArguments().size() >= 2) {
						target = new PositionSingle(Serializer.LOCATION.deserialize(action.getValidArgument(1)), PointTolerance.STRICT);
						if (target != null) {
							hasQuickTarget = true;
						}
					}
					if (target == null) {
						target = findRandomPosition(object, action, call);
					}
					if (target != null) {
						int npcId = action.getValidIntArgument(0);
						ElementNPC npcConfig = NPCManager.inst().getNpcConfig(npcId);
						if (npcConfig != null) {
							boolean waitForCompletion = action.getArguments().size() < (hasQuickTarget ? 3 : 2) ? true
									: action.getValidBooleanArgument(hasQuickTarget ? 2 : 1);
							double waitForPlayersRadius = action.getArguments().size() < (hasQuickTarget ? 4 : 3) ? 0d
									: action.getValidDoubleArgument(hasQuickTarget ? 3 : 2);
							// attempt start
							activeLegacyNPC = new NavigatingLegacyNPC(npcId, npcConfig, target.findRandom(), waitForPlayersRadius, null, null);
							activeLegacyNPC.attemptStart(playersOnline, call.getQuest());
							WorkerQC.inst().logSpam(call.getQuest(), null, null,
									() -> ">>>> server action '" + actionF + "', started navigation for npc " + npcId);
							// maybe wait for completion
							if (waitForCompletion) {
								legacyNPCsWaitingForCompletion.put(progression, activeLegacyNPC);
							} else {
								legacyNPCsNotWaiting.put(activeLegacyNPC.getCurrentGoal(), new Object());
							}
						} else {
							WorkerQC.inst().logSpam(call.getQuest(), null, null, () -> ">>>> server action '" + actionF + "', unknown npc " + npcId);
						}
					}
				}
			}
			// objects with instant effects
			else {
				maybePerformInstantEffects(object, action, call.getQuest().getModel(), call.getQuest(), call, playersOnline);
			}
			// attempt to progress the object again immediately
			performEffectsAndAlterProgression(object, call, progression, players, playersOnline);
		} catch (Throwable exception) {
			if (exception instanceof IllegalArgumentException && action != null) {
				LogUtils.log(LogType.OBJECT_SERVER_ACTIONS_INVALID_PARAM, call.getQuest(), call.getBranch(), call.getBranch().getObject(call.getQuest()),
						action.toString(), exception.getMessage());
			} else {
				LogUtils.log(LogType.OBJECT_SERVER_ACTIONS_EXCEPTION, call.getQuest(), call.getBranch(), call.getBranch().getObject(call.getQuest()),
						exception);
			}
		}
	}

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> playersOnline) {
		object.parseElementAsList("actions", ServerAction.class, replacer).orEmptyList().forEach(action -> {
			// CITIZENS_NPC_NAVIGATE <npc id> [custom location instead of position setting]
			if (action.getType().equals(ServerActionType.CITIZENS_NPC_NAVIGATE)) {
				if (QuestCreator.inst().getIntegration("Citizens").isActivated()) {
					Position target = null;
					if (action.getArguments().size() >= 2) {
						target = new PositionSingle(Serializer.LOCATION.deserialize(action.getValidArgument(1)), PointTolerance.STRICT);
					}
					if (target == null) {
						target = findRandomPosition(object, action, replacer);
					}
					if (target != null) {
						net.citizensnpcs.api.npc.NPC npc = net.citizensnpcs.api.CitizensAPI.getNPCRegistry().getById(action.getValidIntArgument(0));
						if (npc != null) {
							// attempt start
							NavigatingCitizensNPC active = new NavigatingCitizensNPC(npc, target, 0d, null, null);
							if (active.attemptStart(playersOnline, null)) {
								// don't wait for completion
								citizensNPCsNotWaiting.put(active.getCurrentGoal(), new Object());
							} else {
								npc.teleport(active.getTarget().findRandom(), TeleportCause.PLUGIN); // couldn't start, at least teleport
							}
						}

					}
				}
			}
			// GCORE_NPC_NAVIGATE <npc id> [custom location instead of position setting]
			else if (action.getType().equals(ServerActionType.GCORE_NPC_NAVIGATE)) {
				if (NPCManager.inst() != null) {
					Location target = null;
					if (action.getArguments().size() >= 2) {
						target = Serializer.LOCATION.deserialize(action.getValidArgument(1));
					}
					if (target == null) {
						target = findRandomPosition(object, action, replacer).findRandom();
					}
					if (target != null) {
						int npcId = action.getValidIntArgument(0);
						ElementNPC npcConfig = NPCManager.inst().getNpcConfig(npcId);
						if (npcConfig != null) {
							// attempt start
							NavigatingLegacyNPC active = new NavigatingLegacyNPC(npcId, npcConfig, target, 0d, null, null);
							active.attemptStart(playersOnline, null);
							// don't wait for completion
							legacyNPCsNotWaiting.put(active.getCurrentGoal(), new Object());
						} else {
							WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', unknown npc " + npcId);
						}
					}
				}
			}
			// instant effects
			else {
				maybePerformInstantEffects(object, action, model, fromQuest, replacer, playersOnline);
			}
		});
	}

	private Position findRandomPosition(AbstractElementQuestObject object, ServerAction action, Replacer replacer) {
		Position position = object.directParseOrNull("position", replacer);
		if (position == null) {
			WorkerQC.inst().logSpam(null, null, replacer.getReplacerData().getPlayer(), () -> ">>>> server action '" + action + "', invalid position");
		} else if (!position.canFindRandom()) {
			WorkerQC.inst().logSpam(null, null, replacer.getReplacerData().getPlayer(),
					() -> ">>>> server action '" + action + "', invalid position, can't find random");
		} else {
			return position;
		}
		return null;
	}

	private void maybePerformInstantEffects(AbstractElementQuestObject object, ServerAction action, AbstractElementModel model, AbstractQuest fromQuest,
			Replacer replacer, List<Player> playersOnline) {
		// SEND_MESSAGE <message>
		if (action.getType().equals(ServerActionType.SEND_MESSAGE)) {
			String message = StringUtils.format(replacer == null ? action.getValidArguments() : replacer.parse(action.getValidArguments()));
			PlayerUtils.sendMessage(playersOnline, message);
			WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', sending message '" + message + "'");
		}
		// SEND_ACTIONBAR <message>
		else if (action.getType().equals(ServerActionType.SEND_ACTIONBAR)) {
			String actionbar = StringUtils.format(replacer == null ? action.getValidArguments() : replacer.parse(action.getValidArguments()));
			playersOnline.forEach(player -> Compat.sendActionbar(player, actionbar));
			WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', sending actionbar '" + actionbar + "'");
		}
		// SEND_TITLE <fade in> <duration> <fade out> <title>,<subtitle>
		else if (action.getType().equals(ServerActionType.SEND_TITLE)) {
			int fadeIn = action.getValidIntArgument(0);
			int duration = action.getValidIntArgument(1);
			int fadeOut = action.getValidIntArgument(2);
			String[] content = action.getValidArguments(3).replace(",,", "@@@@").split(",");
			String title = StringUtils.format(replacer == null ? content[0] : replacer.parse(content[0])).replace("@@@@", ",");
			String subtitle = content.length < 2 ? null : StringUtils.format(replacer == null ? content[1] : replacer.parse(content[1])).replace("@@@@", ",");
			playersOnline.forEach(player -> Compat.sendTitle(player, title, subtitle, fadeIn, duration, fadeOut));
			WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', sending title '" + title + "'/'" + subtitle + "'");
		}
		// SEND_SOUND <sound> [volume] [pitch]
		else if (action.getType().equals(ServerActionType.SEND_SOUND)) {
			Sound sound = action.getValidSoundArgument(0);
			float volume = action.getArguments().size() < 2 ? 1f : (float) action.getValidDoubleArgument(1);
			float pitch = action.getArguments().size() < 3 ? 1f : (float) action.getValidDoubleArgument(2);
			sound.play(playersOnline, volume, pitch);
			WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', sending sound " + sound);
		}
		// SEND_PARTICLES <particle> <amount> <quest players only>
		else if (action.getType().equals(ServerActionType.SEND_PARTICLES)) {
			Position target = findRandomPosition(object, action, replacer);
			if (target != null) {
				Particle particle = action.getValidParticleArgument(0);
				int amount = action.getValidIntArgument(1);
				boolean questPlayersOnly = Boolean.parseBoolean(action.getValidArgument(2));
				particle.send(questPlayersOnly ? playersOnline : target.getWorld().getPlayers(), target.findRandom(), amount);
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', sending particles " + particle + " x" + amount);
			}
		}
		// GIVE_EFFECT <effect> <amplifier> <ticks>
		else if (action.getType().equals(ServerActionType.GIVE_EFFECT)) {
			PotionEffectType effect = action.getValidPotionEffectTypeArgument(0);
			int amplifier = action.getValidIntArgument(1);
			int ticks = action.getValidIntArgument(2);
			QuestCreator.inst().operateSync(() -> {
				playersOnline.forEach(player -> player.addPotionEffect(new PotionEffect(effect, ticks, amplifier)));
			});
			WorkerQC.inst().logSpam(fromQuest, null, null,
					() -> ">>>> server action '" + action + "', giving effect " + effect + " amplifier " + amplifier + " for " + ticks + " tick(s)");
		}
		// PERFORM_COMMAND [AS_PLAYER] <command>
		else if (action.getType().equals(ServerActionType.PERFORM_COMMAND)) {
			QuestCreator.inst().operateSync(() -> {
				boolean asPlayer = action.getValidArgument(0).toUpperCase().contains("AS_PLAYER");
				String command = action.getValidArguments(asPlayer ? 1 : 0);
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', performing commands");
				TypeServerCommandsPerform.perform(fromQuest, CollectionUtils.asList(command), asPlayer, replacer, playersOnline);
			});
		}
		// PERFORM_COMMAND_AS_OP_PLAYER <command>
		else if (action.getType().equals(ServerActionType.PERFORM_COMMAND_AS_OP_PLAYER)) {
			QuestCreator.inst().operateSync(() -> {
				String command = action.getValidArguments(0);
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', performing commands");
				List<Player> nonOp = playersOnline.stream().filter(pl -> !pl.isOp()).collect(Collectors.toList());
				try {
					nonOp.forEach(player -> player.setOp(true));
					TypeServerCommandsPerform.perform(fromQuest, CollectionUtils.asList(command), true, replacer, playersOnline);
				} finally {
					nonOp.forEach(player -> player.setOp(false));
				}
			});
		}
		// PERFORM_OBJECT <branch id> <object id>
		else if (action.getType().equals(ServerActionType.PERFORM_OBJECT)) {
			if (model == null) {
				return;
			}
			ElementModel regularModel = ObjectUtils.castOrNull(model, ElementModel.class);
			AbstractElementQuestObject obj;
			if (regularModel != null) {
				ElementBranch branch = regularModel.getBranches().getActualValue(action.getValidArgument(0)).orNull();
				obj = branch == null ? null : branch.getObjects().getActualElementValue(action.getValidArgument(1)).orNull();
			} else {
				ElementFunctionalBranch branch = ((ElementFunctionalModel) model).getBranches().getValue(action.getValidArgument(0)).orNull();
				obj = branch == null ? null : branch.getObjects().getValue(action.getValidArgument(1)).orNull();
			}
			QuestObjectTypeTimer timer = obj == null ? null : ObjectUtils.castOrNull(obj.getType(), QuestObjectTypeTimer.class);
			if (timer != null) {
				try {
					WorkerQC.inst().logSpam(fromQuest, null, null,
							() -> ">>>> server action '" + action + "', performing instant effects of object " + obj.getId());
					timer.performInstantEffects(obj, model, fromQuest, replacer, playersOnline);
				} catch (Throwable exception) {
					LogUtils.log(LogType.OBJECT_SERVER_ACTIONS_EXCEPTION, model, object, exception);
				}
			}
		}
		// PERFORM_PARTICLE_SCRIPT <script>
		else if (action.getType().equals(ServerActionType.PERFORM_PARTICLE_SCRIPT)) {
			Position position = object.directParseOrNull("position", replacer);
			if (position == null) {
				WorkerQC.inst().logSpam(null, null, replacer.getReplacerData().getPlayer(), () -> ">>>> server action '" + action + "', invalid position");
			} else if (!position.canFindRandom()) {
				WorkerQC.inst().logSpam(null, null, replacer.getReplacerData().getPlayer(),
						() -> ">>>> server action '" + action + "', invalid position, can't find random");
			} else {
				ParticleScript script = action.getValidParticleScriptArgument(0);
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> server action '" + action + "', performing particle script " + script.getId());
				ParticlesUpdateTask.startOther(script, playersOnline, () -> position.findRandom(), false);
			}
		}
	}

}
