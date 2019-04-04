package be.guillaumevdn.questcreator.integration.skillapi;

import java.util.List;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.player.PlayerData;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;

public class ObjectServerSkillAPIClassProfess extends TimerObject {

	// base
	private PPString className = addComponent(new PPString("class_name", this, null, false, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));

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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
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
