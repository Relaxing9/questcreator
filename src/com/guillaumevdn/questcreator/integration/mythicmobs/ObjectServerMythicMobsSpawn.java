package com.guillaumevdn.questcreator.integration.mythicmobs;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import io.lumine.xikage.mythicmobs.MythicMobs;
import io.lumine.xikage.mythicmobs.api.bukkit.BukkitAPIHelper;
import io.lumine.xikage.mythicmobs.api.exceptions.InvalidMobTypeException;

public class ObjectServerMythicMobsSpawn extends TimerObject {

	// base
	private PPString mobId = addComponent(new PPString("mob_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_MOB, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean questLimitedMob = addComponent(new PPBoolean("quest_limited_mob", this, "false", true, SETTINGS_SLOT_START + 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE.getLines()));

	public ObjectServerMythicMobsSpawn(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_SERVER_MYTHICMOBS_SPAWN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getMobId() {
		return mobId;
	}

	public String getMobId(Player parser) {
		return mobId.getParsedValue(parser);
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
		Player leader = quest.getLeader().toPlayer();
		String mobId = getMobId(leader);
		Integer amount = getAmount(leader);
		Boolean questLimitedMob = getQuestLimitedMob(leader);
		try {
			BukkitAPIHelper api = MythicMobs.inst().getAPIHelper();
			for (int i = 0; i < amount; i++) {
				Entity entity = api.spawnMythicMob(mobId, getLocation().getLocationOrRandom(leader, UserInfo.getOnlinePlayers(quest.getUsers()), leader));
				if (questLimitedMob) {
					quest.linkMob(entity);
				}
			}
		} catch (InvalidMobTypeException ignored) {
			QuestCreator.inst().error("Could not spawn MythicMob " + mobId + ", type not found");
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
