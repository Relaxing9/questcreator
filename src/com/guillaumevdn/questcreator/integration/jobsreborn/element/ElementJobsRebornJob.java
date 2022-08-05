package com.guillaumevdn.questcreator.integration.jobsreborn.element;

import java.util.List;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementJobsRebornJob extends ElementAbstractEnum<Job> {

	public ElementJobsRebornJob(Element parent, String id, Need need, Text editorDescription) {
		super(Job.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Job> getValues() {
		return CollectionUtils.asList(Jobs.getJobs());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
