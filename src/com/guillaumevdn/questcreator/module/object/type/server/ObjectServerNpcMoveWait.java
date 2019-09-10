package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.npc.navigation.GroupNavigator;
import com.guillaumevdn.gcore.lib.npc.navigation.PathfindingNavigator;
import com.guillaumevdn.gcore.lib.npc.navigation.Point;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerNpcMoveWait extends TimerObject implements NpcObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	private PPInteger pathfindingStep = addComponent(new PPInteger("pathfinder_step", this, "1", 1, 8, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSTEPLORE.getLines()));
	private PPInteger pathfindingSpeed = addComponent(new PPInteger("pathfinder_speed", this, "50", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PATHFINDINGSPEEDLORE.getLines()));
	private PPInteger yToleranceUp = addComponent(new PPInteger("y_tolerance_up", this, "1", 1, 8, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEUPLORE.getLines()));
	private PPInteger yToleranceDown = addComponent(new PPInteger("y_tolerance_down", this, "1", 1, 8, false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_YTOLERANCEDOWNLORE.getLines()));
	private PPDouble targetDistanceTolerance = addComponent(new PPDouble("target_distance_tolerance", this, "1", 1d, Double.MAX_VALUE, false, SETTINGS_SLOT_START + 5, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TARGETDISTANCETOLERANCELORE.getLines()));
	private PPInteger tickPerStep = addComponent(new PPInteger("tick_per_step", this, "2", 2, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 6, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TICKPERSTEPLORE.getLines()));
	private transient Map<Quest, GroupNavigator> navigators = null;

	public ObjectServerNpcMoveWait(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_NPC_MOVE_WAIT, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return npc;
	}

	@Override
	public Integer getNpcId(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPInteger getPathfindingStep() {
		return pathfindingStep;
	}

	public Integer getPathfindingStep(Player parser) {
		return pathfindingStep.getParsedValue(parser);
	}

	public PPInteger getPathfindingSpeed() {
		return pathfindingSpeed;
	}

	public Integer getPathfindingSpeed(Player parser) {
		return pathfindingSpeed.getParsedValue(parser);
	}

	public PPInteger getYToleranceUp() {
		return yToleranceUp;
	}

	public Integer getYToleranceUp(Player parser) {
		return yToleranceUp.getParsedValue(parser);
	}

	public PPInteger getYToleranceDown() {
		return yToleranceDown;
	}

	public Integer getYToleranceDown(Player parser) {
		return yToleranceDown.getParsedValue(parser);
	}

	public PPDouble getTargetDistanceTolerance() {
		return targetDistanceTolerance;
	}

	public Double getTargetDistanceTolerance(Player parser) {
		return targetDistanceTolerance.getParsedValue(parser);
	}

	public PPInteger getTickPerStep() {
		return tickPerStep;
	}

	public Integer getTickPerStep(Player parser) {
		return tickPerStep.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// already has navigator
		if (navigators == null) navigators = new HashMap<Quest, GroupNavigator>();
		if (navigators.containsKey(quest)) {
			// done
			GroupNavigator navigator = navigators.get(quest);
			if (navigator.getState().equals(PathfindingNavigator.State.DONE)) {
				progress.setCurrent(1d);
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress
			return BranchProgressAttemptResult.PROGRESS;
		}
		// initialize navigator
		else {
			// progress
			Player leader = quest.getLeader().toPlayer();
			List<Player> online = UserInfo.getOnlinePlayers(quest.getUsers());
			Integer npcId = getNpcId(leader);
			// unknown npc
			if (npcId == null || GCore.inst().getNpcManager().getNpcData(npcId) == null) {
				logError("NPC with id " + getNpcId().getValue() + " could not be found (quest " + quest.getModel().getId() + ", object " + getId() + ")");
				return BranchProgressAttemptResult.COMPLETE;
			}
			// invalid data
			Location target = getLocation().getLocationOrRandom(leader, online, leader);
			Integer pathfindingStep = getPathfindingStep(leader);
			Integer pathfindingSpeed = getPathfindingSpeed(leader);
			Integer yToleranceUp = getYToleranceUp(leader);
			Integer yToleranceDown = getYToleranceDown(leader);
			Double targetDistanceTolerance = getTargetDistanceTolerance(leader);
			Integer tickPerStep = getTickPerStep(leader);
			Location start = null;
			for (UserInfo user : affectedUsers) {// get start location by actual spawned npcs
				Npc npc = GCore.inst().getNpcManager().getNpc(user.toPlayer(), npcId);
				if (npc != null && npc.getLocation() != null) {
					start = npc.getLocation();
					break;
				}
			}
			if (start == null) {
				for (UserInfo user : affectedUsers) {// get start location by stored npc data
					GUserNpcData userNpc = GUser.get(user).getUserNpcData(npcId);
					if (userNpc != null && userNpc.getLocation() != null) {
						start = userNpc.getLocation();
						break;
					}
				}
			}
			if (target == null || pathfindingStep == null || pathfindingStep < 1 || pathfindingSpeed == null || pathfindingSpeed < 1 || yToleranceUp == null || yToleranceUp < 1 || yToleranceDown == null || yToleranceDown < 1 || tickPerStep == null || tickPerStep < 1 || targetDistanceTolerance == null || targetDistanceTolerance < 1d || start == null) {
				logError("Invalid data, target " + target + ", step " + pathfindingStep + ", speed " + pathfindingSpeed + ", up " + yToleranceUp + ", down " + yToleranceDown + ", target dist " + targetDistanceTolerance + ", tick " + tickPerStep + ", start " + start + " (quest " + quest.getModel().getId() + ", object " + getId() + ")");
				progress.setCurrent(1d);
				return BranchProgressAttemptResult.COMPLETE;
			}
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			if (!start.getWorld().equals(target.getWorld())) {
				logError("Npc " + npcId + " isn't in target world, using leader location as a starting point (quest " + quest.getModel().getId() + ", object " + getId() + ")");
				start = leader.getLocation().clone();
			}
			// start grouped navigation
			GroupNavigator navigator = new GroupNavigator(npcId, affectedUsers, start.getWorld(), new Point(start), new Point(target), pathfindingStep, pathfindingSpeed, yToleranceUp, yToleranceDown, targetDistanceTolerance, tickPerStep.longValue());
			navigator.start();
			navigators.put(quest, navigator);
			// progress
			return BranchProgressAttemptResult.PROGRESS;
		}
	}

}
