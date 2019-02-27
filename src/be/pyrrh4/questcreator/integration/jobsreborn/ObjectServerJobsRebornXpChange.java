package be.pyrrh4.questcreator.integration.jobsreborn;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerJobsRebornXpChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerJobsRebornXpChange(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationJobsReborn().OBJECT_SERVER_JOBSREBORN_XP_CHANGE);
		registerSetting(new SettingString("job_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingDouble("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Double value = getSettingDouble("value").getParsed(leader);
		String jobName = getSettingString("job_name").getParsed(leader);
		Job job = jobName != null ? Jobs.getJob(jobName) : null;
		if (job == null) {
			QuestCreator.inst().error("Couldn't decode job " + jobName + " in object " + getId() + " in quest " + quest.getModel().getId() + " for " + leader.getName());
			return CallResult.NONE;
		}
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			if (operation.equals(Operation.ADD)) {
				Jobs.getPlayerManager().getJobsPlayer(pl).getJobProgression(job).addExperience(value);
			} else if (operation.equals(Operation.TAKE)) {
				Jobs.getPlayerManager().getJobsPlayer(pl).getJobProgression(job).takeExperience(value);
			} else if (operation.equals(Operation.SET)) {
				if (value > 0D) {
					Jobs.getPlayerManager().getJobsPlayer(pl).getJobProgression(job).setExperience(value);
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD, SET, TAKE;
	}

}
