package com.guillaumevdn.questcreator.integration.jobsreborn;

import java.util.List;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerJobsRebornXpChange extends TimerObject {

	// base
	private PPString jobName = addComponent(new PPString("job_name", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPDouble value = addComponent(new PPDouble("value", this, "1", 0d, Double.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 3, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ObjectServerJobsRebornXpChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationJobsReborn().OBJECT_SERVER_JOBSREBORN_XP_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getJobName() {
		return jobName;
	}

	public String getJobName(Player parser) {
		return jobName.getParsedValue(parser);
	}

	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPDouble getValue() {
		return value;
	}

	public Double getValue(Player parser) {
		return value.getParsedValue(parser);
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
		Operation operation = getOperation(leader);
		Double value = getValue(leader);
		String jobName = getJobName(leader);
		Job job = jobName != null ? Jobs.getJob(jobName) : null;
		if (job == null) {
			QuestCreator.inst().error("Couldn't decode job " + jobName + " in object " + getId() + " in quest " + quest.getModel().getId() + " for " + leader.getName());
			return CallResult.NONE;
		}
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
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
