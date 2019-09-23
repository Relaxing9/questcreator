package com.guillaumevdn.questcreator.integration.mythicmobs;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.mythicmobs.ObjectPlayerMythicMobsKill.IdentificationMethod;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import io.lumine.xikage.mythicmobs.MythicMobs;
import io.lumine.xikage.mythicmobs.mobs.ActiveMob;

public class ObjectServerMythicMobsMobsSignal extends TimerObject {

	// base
	private PPStringList mobIds = addComponent(new PPStringList("mob_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_MOB, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE.getLines()));
	private PPEnum<IdentificationMethod> mobIdMethod = addComponent(new PPEnum<IdentificationMethod>("mob_id_method", this, null, IdentificationMethod.class, "mob identification method", true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE.getLines()));
	private PPBoolean questLimitedMob = addComponent(new PPBoolean("quest_limited_mob", this, "false", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBMUSTBELORE.getLines()));
	private PPString signal = addComponent(new PPString("signal", this, null, true, SETTINGS_SLOT_START + 3, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBSIGNALLORE.getLines()));

	public ObjectServerMythicMobsMobsSignal(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_SERVER_MYTHICMOBS_MOBS_SIGNAL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPStringList getMobId() {
		return mobIds;
	}

	public List<String> getMobIds(Player parser) {
		return mobIds.getParsedValue(parser);
	}

	public PPEnum<IdentificationMethod> getMobIdMethod() {
		return mobIdMethod;
	}

	public IdentificationMethod getMobIdMethod(Player parser) {
		return mobIdMethod.getParsedValue(parser);
	}

	public PPBoolean getQuestLimitedMob() {
		return questLimitedMob;
	}

	public Boolean getQuestLimitedMob(Player parser) {
		return questLimitedMob.getParsedValue(parser);
	}

	public PPString getSignal() {
		return signal;
	}

	public String getSignal(Player parser) {
		return signal.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		List<String> mobIds = getMobIds(leader);
		IdentificationMethod mobIdMethod = getMobIdMethod(leader);
		Boolean questLimitedMob = getQuestLimitedMob(leader);
		// get mobs
		List<ActiveMob> mobs = new ArrayList<>();
		for (ActiveMob mob : MythicMobs.inst().getMobManager().getActiveMobs()) {
			if ((mobIds == null ? true : (mobIdMethod == null ? false : ((mobIdMethod.equals(IdentificationMethod.BY_FACTION) ?
					Utils.containsIgnoreCase(mobIds, mob.getFaction())
					: Utils.containsIgnoreCase(mobIds, mob.getType().getInternalName())))))
					&& (questLimitedMob != null && questLimitedMob ? quest.isMobLinked(mob.getLivingEntity()) : true)
					&& getLocation().isValid(mob.getLivingEntity().getLocation(), leader, leader)) {
				// check progress conditions
				ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
				if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
					return BranchProgressAttemptResult.NONE;
				} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
					return BranchProgressAttemptResult.COMPLETE;
				}
				// progress conditions are valid, continue
				progress.alterCurrent(1D);
				return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
			}
		}
		// send signal
		if (!mobs.isEmpty()) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			// signal
			String signal = getSignal(leader);
			for (ActiveMob mob : mobs) {
				mob.signalMob(mob.getEntity(), signal);
			}
			// complete
			progress.setCurrent(1D);
			return BranchProgressAttemptResult.COMPLETE;
		}
		// no found
		return BranchProgressAttemptResult.NONE;
	}

}
