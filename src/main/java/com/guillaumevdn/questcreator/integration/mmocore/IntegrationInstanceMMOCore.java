package com.guillaumevdn.questcreator.integration.mmocore;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.mmocore.condition.ConditionTypeMMOCoreLogic;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreClassChange;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreCombat;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreExperienceGain;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreLevelUp;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreRegenResource;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypePlayerMMOCoreSkillCast;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreClassChange;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicClassLevel;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicClassXP;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicPlayerLevel;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicPlayerXP;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicProfessionLevel;
import com.guillaumevdn.questcreator.integration.mmocore.object.TypeServerMMOCoreLogicProfessionXP;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;

import net.Indyuce.mmocore.MMOCore;
import net.Indyuce.mmocore.api.player.attribute.PlayerAttribute;
import net.Indyuce.mmocore.api.player.profess.PlayerClass;
import net.Indyuce.mmocore.experience.Profession;
import net.Indyuce.mmocore.skill.RegisteredSkill;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMMOCore extends IntegrationInstanceQC {

	public IntegrationInstanceMMOCore(Integration integration) {
		super(integration);
		// registration
		registerSerializer(PlayerClass.class, PlayerClass::getId, string -> MMOCore.plugin.classManager.get(string));
		registerSerializer(PlayerAttribute.class, PlayerAttribute::getId, string -> MMOCore.plugin.attributeManager.get(string));
		registerSerializer(Profession.class, Profession::getId, string -> MMOCore.plugin.professionManager.get(string));
		registerSerializer(RegisteredSkill.class, s -> s.getHandler().getId(), string -> MMOCore.plugin.skillManager.getSkill(string));
		// events
		/*
		 * // apparently fixed! registerEvent(CustomBlockMineEvent.class, event -> { BlockStateBreakEvent ev = new
		 * BlockStateBreakEvent(CollectionUtils.asList(event.getBlock().getState()), event.getPlayer());
		 * WorkerQC.inst().copyQuestsToProcess(ev, event.getPlayer().getUniqueId()).forEach(quest -> {
		 * QuestUtilsProgress.progressAttemptQuest(quest, EventRegistry.inst().BLOCK_BREAK, ev, ev.getPlayer()); }); });
		 */
		// conditions
		registerConditionType("MMOCORE_LOGIC", ConditionTypeMMOCoreLogic.class);
		// objects
		registerObjectType("PLAYER_MMOCORE_CLASS_CHANGE", TypePlayerMMOCoreClassChange.class);
		registerObjectType("PLAYER_MMOCORE_COMBAT", TypePlayerMMOCoreCombat.class);
		registerObjectType("PLAYER_MMOCORE_EXPERIENCE_GAIN", TypePlayerMMOCoreExperienceGain.class);
		registerObjectType("PLAYER_MMOCORE_LEVEL_UP", TypePlayerMMOCoreLevelUp.class);
		registerObjectType("PLAYER_MMOCORE_REGEN_RESOURCE", TypePlayerMMOCoreRegenResource.class);
		registerObjectType("PLAYER_MMOCORE_SKILL_CAST", TypePlayerMMOCoreSkillCast.class);
		registerObjectType("SERVER_MMOCORE_CLASS_CHANGE", TypeServerMMOCoreClassChange.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_CLASS_LEVEL", TypeServerMMOCoreLogicClassLevel.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_CLASS_XP", TypeServerMMOCoreLogicClassXP.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_PLAYER_LEVEL", TypeServerMMOCoreLogicPlayerLevel.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_PLAYER_XP", TypeServerMMOCoreLogicPlayerXP.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_PROFESSION_LEVEL", TypeServerMMOCoreLogicProfessionLevel.class);
		registerObjectType("SERVER_MMOCORE_LOGIC_PROFESSION_XP", TypeServerMMOCoreLogicProfessionXP.class);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PartyUtils.registerManager(new MMOCorePartyManager());
		return true;
	}

	@Override
	public void deactivate() {
		PartyUtils.unregisterManager(MMOCorePartyManager.class);
		super.deactivate();
	}

}
