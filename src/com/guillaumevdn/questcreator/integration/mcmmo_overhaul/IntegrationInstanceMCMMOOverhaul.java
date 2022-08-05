package com.guillaumevdn.questcreator.integration.mcmmo_overhaul;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.condition.ConditionTypeMCMMOLogic;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object.TypePlayerMCMMOLevelGain;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object.TypePlayerMCMMOXPGain;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object.TypeServerMCMMOLogicLevel;
import com.guillaumevdn.questcreator.integration.mcmmo_overhaul.object.TypeServerMCMMOLogicXP;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMCMMOOverhaul extends IntegrationInstanceQC {

	public static final Class skillClass = ObjectUtils.safeClass("com.gmail.nossr50.datatypes.skills.PrimarySkillType");

	public IntegrationInstanceMCMMOOverhaul(Integration integration) {
		super(integration);
		// conditions
		registerConditionType("MCMMO_LOGIC", ConditionTypeMCMMOLogic.class);
		// objects
		registerObjectType("PLAYER_MCMMO_LEVEL_GAIN", TypePlayerMCMMOLevelGain.class);
		registerObjectType("PLAYER_MCMMO_XP_GAIN", TypePlayerMCMMOXPGain.class);
		registerObjectType("PLAYER_MCMMO_LOGIC_LEVEL", TypeServerMCMMOLogicLevel.class);
		registerObjectType("PLAYER_MCMMO_LOGIC_XP", TypeServerMCMMOLogicXP.class);
	}

}
