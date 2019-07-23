package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPPotionEffect;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPPotionEffect;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerPlayerEffectsRemove extends TimerObject {

	// base
	private LPPotionEffect effects = addComponent(new LPPotionEffect("effects", this, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_POTION, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_EFFECTLISTLORE.getLines()));

	public ObjectServerPlayerEffectsRemove(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PLAYER_EFFECTS_REMOVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPPotionEffect getEffects() {
		return effects;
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
		for (Player player : affected) {
			for (CPPotionEffect effect : effects.getElements().values()) {
				effect.remove(player, leader);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
