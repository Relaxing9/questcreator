package com.guillaumevdn.questcreator.lib.actor;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.type.basic.LinearObjectType;

/**
 * @author GuillaumeVDN
 */
public enum ActorRestrictionType implements LinearObjectType {

	NONE(false, CommonMats.BEDROCK),
	ROLE(true, CommonMats.PAPER),
	RANDOM(false, CommonMats.ENCHANTING_TABLE),
	JOIN_ORDER(true, CommonMats.RAIL)
	;

	private boolean requiredParam;
	private Mat icon;

	ActorRestrictionType(boolean requiredParam, Mat icon) {
		this.requiredParam = requiredParam;
		this.icon = icon;
	}

	// ----- get
	@Override
	public boolean requireParam() {
		return requiredParam;
	}

	public Mat getIcon() {
		return icon;
	}

}
