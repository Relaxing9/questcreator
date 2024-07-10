package com.guillaumevdn.questcreator.command;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.command.ArgumentState;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;
import com.guillaumevdn.questcreator.lib.state.ElementQuestState;
import com.guillaumevdn.questcreator.lib.state.ElementState;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorState extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageTarget, true);
	private ArgumentState argumentState = addArgument(new ArgumentState(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageState));
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorState() {
		super(false, PermissionQC.inst().questcreatorCommandState, TextQC.commandDescriptionQuestcreatorState, ConfigQC.commandsAliasesState);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		Replacer replacer = Replacer.justPlayer(target);
		UserQC user = UserQC.cachedOrNull(target);
		ElementState state = argumentState.get(call);
		// notify here, before starting
		TextQC.messageCommandQuestcreatorState.replace("{state}", () -> state.getDisplayName().parse(replacer).orElse(state.getId())).send(target,
				call.getSender(), parameterSilent.has(call));
		// pre-state objects
		instantObjects(target, replacer, CollectionUtils.asList(target), state.getPreStateObjects().values());
		// stop quests
		for (ElementModel model : state.getStopQuests().parse(replacer).orEmptyList()) {
			Quest quest = user.getCachedActiveQuest(model.getId());
			if (quest != null) {
				QuestUtilsFlowStop.stopQuest(quest, QuestStopCause.COMMAND, QuestEndType.CANCEL, null);
			}
			// remove from queue eventually
			QueuedQuest queue = WorkerQC.inst().getQueuedQuest(target);
			if (queue != null && queue.getModel().equals(model)) {
				WorkerQC.inst().dequeueQuest(queue);
			}
		}
		// user variables
		state.getUserVariables().parse(replacer).orEmptyMap().forEach((var, value) -> user.setVariable(var, value));
		// position
		Position position = state.getPosition().parse(replacer).orNull();
		if (position != null) {
			if (position.canFindRandom()) {
				target.teleport(position.findRandom());
			}
		}
		// quests
		for (String modelId : state.getQuests().keys()) {
			ElementQuestState stateQuest = state.getQuests().getValue(modelId).orNull();
			ElementModel model = ConfigQC.models.getElement(modelId).orNull();
			if (model != null) {
				// ensure it's started
				Quest quest = user.getCachedActiveQuest(model.getId());
				if (quest != null && position != null && position.canFindRandom()) { // set position for other players too
					quest.getOnlinePlayers().stream().filter(player -> !player.getUniqueId().equals(target.getUniqueId()))
							.forEach(player -> player.teleport(position.findRandom()));
				}
				if (quest == null) {
					quest = QuestUtilsFlowStart.doStartQuest(model, new Party(target), QuestStartCause.COMMAND);
					// remove from queue eventually
					QueuedQuest queue = WorkerQC.inst().getQueuedQuest(target);
					if (queue != null && queue.getModel().equals(model)) {
						WorkerQC.inst().dequeueQuest(queue);
					}
				}
				Quest questF = quest; // pepega eclipse
				// pre-state objects
				instantObjects(target, replacer, quest.getOnlinePlayers(), stateQuest.getPreStateObjects().values());
				// model variables
				stateQuest.getModelVariables().parse(replacer).orEmptyMap().forEach((var, value) -> questF.setModelVariable(var, value));
				// branches
				stateQuest.getBranches().parse(replacer).orEmptyMap().forEach((branchId, objectId) -> {
					ElementBranch branchElement = model.getBranches().getActualValue(branchId).orNull();
					if (branchElement != null) {
						// ensure branch is started
						Branch branch = questF.getBranch(branchId);
						if (branch == null) {
							branch = QuestUtilsFlowStart.startBranch(questF, branchElement, null);
						}
						// apply goto if it's not the active object
						if (!branch.getObjectId().equalsIgnoreCase(objectId)) {
							QuestUtilsFlow.applyGoto(questF, null, null, new Goto(GotoType.OBJECT, CollectionUtils.asList(objectId)), null, null);
						}
					}
				});
				// individual branches
				stateQuest.getIndividualBranches().parse(replacer).orEmptyMap().forEach((branchId, objectId) -> {
					ElementBranch branchElement = model.getBranches().getActualValue(branchId).orNull();
					if (branchElement != null) {
						questF.getPlayers().forEach(individual -> {
							// ensure branch is started
							Branch branch = questF.getIndividualBranch(individual, branchId);
							if (branch == null) {
								branch = QuestUtilsFlowStart.startBranch(questF, branchElement, individual);
							}
							// apply goto if it's not the active object
							if (!branch.getObjectId().equalsIgnoreCase(objectId)) {
								QuestUtilsFlow.applyGoto(questF, null, null, new Goto(GotoType.OBJECT, CollectionUtils.asList(objectId)), individual, null);
							}
						});
					}
				});
				// post-state objects
				instantObjects(target, replacer, quest.getOnlinePlayers(), stateQuest.getPostStateObjects().values());
			}
		}
		// post-state objects
		instantObjects(target, replacer, CollectionUtils.asList(target), state.getPostStateObjects().values());
	}

	private void instantObjects(Player target, Replacer replacer, List<Player> players, List<QuestObjectNode> objects) {
		objects.forEach(object -> object.getActualValue().attemptToPerformInstantEffects(players, replacer, null, null, null, null, null));
	}

}
