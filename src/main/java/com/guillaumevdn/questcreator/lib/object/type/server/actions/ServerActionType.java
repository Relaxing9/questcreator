package com.guillaumevdn.questcreator.lib.object.type.server.actions;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.type.basic.LinearObjectType;

/**
 * @author GuillaumeVDN
 */
public enum ServerActionType implements LinearObjectType {

	SEND_MESSAGE(CommonMats.PAPER),
	SEND_ACTIONBAR(CommonMats.PAPER),
	SEND_TITLE(CommonMats.PAPER),
	SEND_SOUND(CommonMats.NOTE_BLOCK),
	SEND_PARTICLES(CommonMats.NETHER_STAR),
	GIVE_EFFECT(CommonMats.POTION),

	PERFORM_COMMAND(CommonMats.COMMAND_BLOCK),
	PERFORM_COMMAND_AS_OP_PLAYER(CommonMats.COMMAND_BLOCK),
	PERFORM_OBJECT(CommonMats.COMMAND_BLOCK),
	PERFORM_PARTICLE_SCRIPT(CommonMats.COMMAND_BLOCK),

	START_BRANCH(CommonMats.COMMAND_BLOCK),
	STOP_BRANCH(CommonMats.COMMAND_BLOCK),
	START_INDIVIDUAL_BRANCH(CommonMats.COMMAND_BLOCK),
	START_QUEST(CommonMats.COMMAND_BLOCK),
	STOP_QUEST(CommonMats.COMMAND_BLOCK),
	START_FUNCTIONAL_QUEST(CommonMats.COMMAND_BLOCK),
	STOP_FUNCTIONAL_QUEST(CommonMats.COMMAND_BLOCK),

	WAIT_TICKS(CommonMats.CLOCK),
	CITIZENS_NPC_NAVIGATE(CommonMats.PLAYER_HEAD),
	GCORE_NPC_NAVIGATE(CommonMats.PLAYER_HEAD),
	PROMPT_NEXT(CommonMats.PAPER),
	PROMPT_NEXT_SNEAK(CommonMats.PLAYER_HEAD),

	;

	private Mat icon;

	ServerActionType(Mat icon) {
		this.icon = icon;
	}

	// ----- get
	@Override
	public boolean requireParam() {
		return true;
	}

	public Mat getIcon() {
		return icon;
	}

}
