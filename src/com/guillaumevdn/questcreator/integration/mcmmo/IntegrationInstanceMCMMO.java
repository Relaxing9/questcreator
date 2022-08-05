package com.guillaumevdn.questcreator.integration.mcmmo;

import com.gmail.nossr50.datatypes.skills.SkillType;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.mcmmo.condition.ConditionTypeMCMMOLogic;
import com.guillaumevdn.questcreator.integration.mcmmo.object.TypePlayerMCMMOLevelGain;
import com.guillaumevdn.questcreator.integration.mcmmo.object.TypePlayerMCMMOXPGain;
import com.guillaumevdn.questcreator.integration.mcmmo.object.TypeServerMCMMOLogicLevel;
import com.guillaumevdn.questcreator.integration.mcmmo.object.TypeServerMCMMOLogicXP;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMCMMO extends IntegrationInstanceQC {

	public IntegrationInstanceMCMMO(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(SkillType.class, SkillType::getName, string -> SkillType.valueOf(string));
		// conditions
		registerConditionType("MCMMO_LOGIC", ConditionTypeMCMMOLogic.class);
		// objects
		registerObjectType("PLAYER_MCMMO_LEVEL_GAIN", TypePlayerMCMMOLevelGain.class);
		registerObjectType("PLAYER_MCMMO_XP_GAIN", TypePlayerMCMMOXPGain.class);
		registerObjectType("SERVER_MCMMO_LOGIC_LEVEL", TypeServerMCMMOLogicLevel.class);
		registerObjectType("SERVER_MCMMO_LOGIC_XP", TypeServerMCMMOLogicXP.class);
	}

}
