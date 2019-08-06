package com.guillaumevdn.questcreator.integration.jobsreborn;

import java.util.List;

import org.bukkit.entity.Player;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ConditionJobsRebornJobLevel extends Condition {

	// base
	private PPString jobName = addComponent(new PPString("job_name", this, null, false, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_JOBSJOBNAME.getLines()));
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "EQUALS", Operation.class, "operation", false, 20, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 21, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

	public ConditionJobsRebornJobLevel(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationJobsReborn().CONDITION_JOBSREBORN_JOB_LEVEL, parent, mandatory, editorSlot, editorIcon, editorDescription);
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

	public PPInteger getValue() {
		return value;
	}

	public Integer getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		Operation operation = getOperation(parser);
		Integer value = getValue(parser);
		String jobName = getJobName(parser);
		Job job = jobName != null ? Jobs.getJob(jobName) : null;
		if (job == null) {
			QuestCreator.inst().error("Couldn't decode job " + jobName + " in condition " + getId() + " for " + parser.getName());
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
	public void take(Player player, Player parser, Quest quest) {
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
