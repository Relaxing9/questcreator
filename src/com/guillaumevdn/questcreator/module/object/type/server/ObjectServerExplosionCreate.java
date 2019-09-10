package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPFloat;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerExplosionCreate extends TimerObject {

	// base
	private PPFloat power = addComponent(new PPFloat("power", this, "2", 0f, Float.MAX_VALUE, false, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE.getLines()));

	public ObjectServerExplosionCreate(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_EXPLOSION_CREATE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPFloat getPower() {
		return power;
	}

	public Float getPower(Player parser) {
		return power.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// progress
		Player leader = quest.getLeader().toPlayer();
		Float power = getPower(leader);
		Location loc = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
		if (loc != null) {
			loc.getWorld().createExplosion(loc, power);
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
