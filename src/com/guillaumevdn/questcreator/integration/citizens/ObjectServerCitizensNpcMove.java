package com.guillaumevdn.questcreator.integration.citizens;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import net.citizensnpcs.api.npc.NPC;

public class ObjectServerCitizensNpcMove extends TimerObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "WALK_TO", Operation.class, "operation", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));

	public ObjectServerCitizensNpcMove(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationCitizens().OBJECT_SERVER_CITIZENS_NPC_MOVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpc() {
		return npc;
	}

	public Integer getNpc(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	// methods
	private transient Map<Quest, NpcCustomMoveToGoal> walkToWaitCompletion = new HashMap<Quest, NpcCustomMoveToGoal>();

	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		NpcData npc = QuestCreator.inst().getIntegrationCitizens().getNpc(getNpc(leader));
		if (walkToWaitCompletion == null) this.walkToWaitCompletion = new HashMap<Quest, NpcCustomMoveToGoal>();
		NPC ent = npc.getNpc();
		// unknown npc
		if (ent == null) {
			logError("NPC with id " + getNpc().getValue() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
			return BranchProgressAttemptResult.NONE;
		}
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// npc has finished walked
		if (walkToWaitCompletion.containsKey(quest)) {
			if (walkToWaitCompletion.get(quest).isOver()) {
				walkToWaitCompletion.remove(quest);
				progress.setCurrent(1D);
				return BranchProgressAttemptResult.COMPLETE;
			}
			return BranchProgressAttemptResult.NONE;
		}
		// try to spawn it first
		if (!ent.isSpawned()) {
			Location loc = npc.getLocation();
			// was never spawned, so just teleport him there regardless of the operation
			if (loc == null) {
				ent.spawn(getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader));
				progress.setCurrent(1D);
				return BranchProgressAttemptResult.COMPLETE;
			} else {
				ent.spawn(loc);
			}
		}
		// teleport
		Operation operation = getOperation(leader);
		if (operation.equals(Operation.TELEPORT)) {
			ent.teleport(getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader), TeleportCause.PLUGIN);
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// move
		else if (operation.equals(Operation.WALK_TO) || operation.equals(Operation.WALK_TO_WAIT_COMPLETION)) {
			Location loc = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
			// navigator
			ent.getNavigator().setTarget(loc);
			// goal
			NpcCustomMoveToGoal goal = new NpcCustomMoveToGoal(ent, loc);
			ent.getDefaultGoalController().addGoal(goal, 1000);
			npc.addGoal(goal);
			// wait for completion
			if (operation.equals(Operation.WALK_TO_WAIT_COMPLETION)) {
				walkToWaitCompletion.put(quest, goal);
				return BranchProgressAttemptResult.PROGRESS;
			}
			// return
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// unknown
		return BranchProgressAttemptResult.NONE;
	}

	// operation
	public static enum Operation {
		TELEPORT,
		WALK_TO,
		WALK_TO_WAIT_COMPLETION;
	}

}
