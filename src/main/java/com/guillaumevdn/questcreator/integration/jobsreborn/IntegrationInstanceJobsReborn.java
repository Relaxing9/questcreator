package com.guillaumevdn.questcreator.integration.jobsreborn;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.jobsreborn.condition.ConditionTypeJobsRebornLogic;
import com.guillaumevdn.questcreator.integration.jobsreborn.object.TypeServerJobsRebornLogicXP;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceJobsReborn extends IntegrationInstanceQC {

	public IntegrationInstanceJobsReborn(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(Job.class, Job::getName, string -> Jobs.getJob(string));
		// conditions
		registerConditionType("JOBSREBORN_LOGIC", ConditionTypeJobsRebornLogic.class);
		// objects
		registerObjectType("SERVER_JOBSREBORN_LOGIC_XP", TypeServerJobsRebornLogicXP.class);
	}

}
