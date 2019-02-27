package be.pyrrh4.questcreator.integration.skillapi;

import org.bukkit.entity.Player;

import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.player.PlayerData;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerSkillAPIClassProfess extends AbstractTimerQuestObject {

	// base
	public ObjectServerSkillAPIClassProfess(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationSkillAPI().OBJECT_SERVER_SKILLAPI_CLASS_PROFESS);
		registerSetting(new SettingString("class_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SKILLAPICLASSLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		String className = getSettingString("class_name").getParsed(leader);
		if (SkillAPI.getClasses().containsKey(className)) {
			RPGClass rpgClass = SkillAPI.getClasses().get(className);
			for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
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
