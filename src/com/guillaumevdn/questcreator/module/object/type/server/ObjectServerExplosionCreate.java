package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPFloat;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerExplosionCreate extends TimerObject {

	// base
	private PPFloat power = addComponent(new PPFloat("power", this, "2", 0f, Float.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_EXPLOSIONPOWERLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		Player leader = quest.getLeader().toPlayer();
		Float power = getPower(leader);
		Location loc = getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader);
		if (loc != null) {
			loc.getWorld().createExplosion(loc, power);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
