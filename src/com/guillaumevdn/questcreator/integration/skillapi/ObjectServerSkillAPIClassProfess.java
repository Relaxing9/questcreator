package com.guillaumevdn.questcreator.integration.skillapi;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.player.PlayerData;

public class ObjectServerSkillAPIClassProfess extends TimerObject {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));

	public ObjectServerSkillAPIClassProfess(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_SERVER_SKILLAPI_CLASS_PROFESS, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getClassName() {
		return className;
	}

	public String getClassName(Player parser) {
		return className.getParsedValue(parser);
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
		String className = getClassName(leader);
		if (SkillAPI.getClasses().containsKey(className)) {
			RPGClass rpgClass = SkillAPI.getClasses().get(className);
			for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
				PlayerData data = SkillAPI.getPlayerData(pl);
				if (!data.hasClass(rpgClass.getGroup())) {
					data.profess(rpgClass);
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
