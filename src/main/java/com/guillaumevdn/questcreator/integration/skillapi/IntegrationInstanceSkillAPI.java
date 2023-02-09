package com.guillaumevdn.questcreator.integration.skillapi;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.skillapi.condition.ConditionTypeSkillAPILogic;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypePlayerSkillAPIClassGainXP;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypePlayerSkillAPISkillCast;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypePlayerSkillAPISkillUpgrade;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypeServerSkillAPILogicClassLevel;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypeServerSkillAPILogicClassPoints;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypeServerSkillAPILogicClassXP;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypeServerSkillAPILogicSkillLevel;
import com.guillaumevdn.questcreator.integration.skillapi.object.TypeServerSkillAPILogicSkillPoints;
import com.sucy.skill.SkillAPI;
import com.sucy.skill.api.classes.RPGClass;
import com.sucy.skill.api.skills.Skill;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceSkillAPI extends IntegrationInstanceQC {

	public IntegrationInstanceSkillAPI(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(RPGClass.class, RPGClass::getName, string -> SkillAPI.getClass(string));
		registerSerializer(Skill.class, Skill::getName, string -> SkillAPI.getSkill(string));
		// conditions
		registerConditionType("SKILLAPI_LOGIC", ConditionTypeSkillAPILogic.class);
		// objects
		registerObjectType("PLAYER_SKILLAPI_CLASS_GAIN_XP", TypePlayerSkillAPIClassGainXP.class);
		registerObjectType("PLAYER_SKILLAPI_SKILL_CAST", TypePlayerSkillAPISkillCast.class);
		registerObjectType("PLAYER_SKILLAPI_SKILL_UGRADE", TypePlayerSkillAPISkillUpgrade.class);
		registerObjectType("SERVER_SKILLAPI_LOGIC_CLASS_XP", TypeServerSkillAPILogicClassXP.class);
		registerObjectType("SERVER_SKILLAPI_LOGIC_CLASS_LEVEL", TypeServerSkillAPILogicClassLevel.class);
		registerObjectType("SERVER_SKILLAPI_LOGIC_CLASS_POINTS", TypeServerSkillAPILogicClassPoints.class);
		registerObjectType("SERVER_SKILLAPI_LOGIC_SKILL_LEVEL", TypeServerSkillAPILogicSkillLevel.class);
		registerObjectType("SERVER_SKILLAPI_LOGIC_SKILL_POINTS", TypeServerSkillAPILogicSkillPoints.class);
	}

}
