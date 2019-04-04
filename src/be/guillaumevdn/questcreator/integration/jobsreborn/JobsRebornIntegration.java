package be.guillaumevdn.questcreator.integration.jobsreborn;

import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.module.condition.ConditionType;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.QObjectType.Category;
import be.guillaumevdn.questcreator.util.parseable.container.CPLocation;
import be.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class JobsRebornIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_JOBSREBORN_JOB_LEVEL = null;
	public QObjectType OBJECT_SERVER_JOBSREBORN_XP_CHANGE = null;

	public JobsRebornIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// condition types
		CONDITION_JOBSREBORN_JOB_LEVEL = ConditionType.registerType("CONDITION_JOBSREBORN_JOB_LEVEL", ConditionJobsRebornJobLevel.class, false, "Heroes");
		// object types
		OBJECT_SERVER_JOBSREBORN_XP_CHANGE = QObjectType.registerType("SERVER_JOBSREBORN_XP_CHANGE", ObjectServerJobsRebornXpChange.class, Category.SERVER, CPLocation.Need.USELESS, "Heroes");
		// register
		QuestCreator.inst().setIntegrationJobsReborn(this);
	}

	@Override
	public void disable() {
		// condition types
		CONDITION_JOBSREBORN_JOB_LEVEL = CONDITION_JOBSREBORN_JOB_LEVEL.unregister();
		// object types
		OBJECT_SERVER_JOBSREBORN_XP_CHANGE = OBJECT_SERVER_JOBSREBORN_XP_CHANGE.unregister();
		// unregister
		QuestCreator.inst().setIntegrationJobsReborn(null);
	}

}
