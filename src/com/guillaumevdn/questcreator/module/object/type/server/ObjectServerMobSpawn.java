package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPMob;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerMobSpawn extends TimerObject {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean questLimitedMob = addComponent(new PPBoolean("quest_limited_mob", this, "false", true, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE.getLines()));

	public ObjectServerMobSpawn(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_MOB_SPAWN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getQuestLimitedMob() {
		return questLimitedMob;
	}

	public Boolean getQuestLimitedMob(Player parser) {
		return questLimitedMob.getParsedValue(parser);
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
		Integer amount = getAmount(leader);
		Boolean questLimitedMob = getQuestLimitedMob(leader);
		for (int i = 0; i < amount; i++) {
			Entity entity = mob.spawn(getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER)), leader), leader);
			if (questLimitedMob) {
				quest.linkMob(entity);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
