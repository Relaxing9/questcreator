package be.pyrrh4.questcreator.integration.jobsreborn;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.condition.Condition;

public class ConditionJobsRebornJobLevel extends Condition {

	// base
	public ConditionJobsRebornJobLevel(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationJobsReborn().CONDITION_JOBSREBORN_JOB_LEVEL);
		registerSetting(new SettingString("job_name", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME.getLines()));
		registerSetting(new SettingEnum<Operation>("operation", "EQUALS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingDouble("value", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(parsingPlayer);
		Integer value = getSettingInteger("value").getParsed(parsingPlayer);
		String jobName = getSettingString("job_name").getParsed(parsingPlayer);
		Job job = jobName != null ? Jobs.getJob(jobName) : null;
		if (job == null) {
			QuestCreator.inst().error("Couldn't decode job " + jobName + " in condition " + getId() + " for " + parsingPlayer.getName());
			return false;
		}
		if (operation.equals(Operation.EQUALS)) {
			return Jobs.getPlayerManager().getJobsPlayer(player).getJobProgression(job).getLevel() == value;
		} else if (operation.equals(Operation.DIFFERENT)) {
			return Jobs.getPlayerManager().getJobsPlayer(player).getJobProgression(job).getLevel() == value ? false : true;
		} else if (operation.equals(Operation.AT_LEAST)) {
			return Jobs.getPlayerManager().getJobsPlayer(player).getJobProgression(job).getLevel() >= value;
		} else if (operation.equals(Operation.LESS_THAN)) {
			return Jobs.getPlayerManager().getJobsPlayer(player).getJobProgression(job).getLevel() < value;
		}
		return false;
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		// TODO : take for those as well
	}

	// type
	public static enum Type {
		PRIMARY, SECONDARY;
	}

	// operation
	public static enum Operation {
		EQUALS,
		DIFFERENT,
		AT_LEAST,
		LESS_THAN,
	}

}
