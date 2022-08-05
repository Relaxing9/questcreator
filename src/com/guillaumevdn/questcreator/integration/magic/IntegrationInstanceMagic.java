package com.guillaumevdn.questcreator.integration.magic;

import com.elmakers.mine.bukkit.api.entity.EntityData;
import com.elmakers.mine.bukkit.api.magic.MageController;
import com.elmakers.mine.bukkit.api.spell.SpellTemplate;
import com.elmakers.mine.bukkit.api.wand.WandTemplate;
import com.elmakers.mine.bukkit.magic.MagicController;
import com.elmakers.mine.bukkit.magic.MagicPlugin;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicMobKill;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicSpellAdd;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicSpellCast;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicSpellUpgrade;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicWandActivate;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicWandCraft;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicWandDeactivate;
import com.guillaumevdn.questcreator.integration.magic.object.TypePlayerMagicWandUpgrade;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceMagic extends IntegrationInstanceQC {

	public static MagicController controller;

	public IntegrationInstanceMagic(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(EntityData.class, EntityData::getKey, string -> IntegrationInstanceMagic.controller.getMob(string));
		registerSerializer(SpellTemplate.class, SpellTemplate::getKey, string -> IntegrationInstanceMagic.controller.getSpellTemplate(string));
		registerSerializer(WandTemplate.class, WandTemplate::getKey, string -> IntegrationInstanceMagic.controller.getWandTemplate(string));
		// player
		registerObjectType("PLAYER_MAGIC_MOB_KILL", TypePlayerMagicMobKill.class);
		registerObjectType("PLAYER_MAGIC_SPELL_ADD", TypePlayerMagicSpellAdd.class);
		registerObjectType("PLAYER_MAGIC_SPELL_CAST", TypePlayerMagicSpellCast.class);
		registerObjectType("PLAYER_MAGIC_SPELL_UPRADE", TypePlayerMagicSpellUpgrade.class);
		registerObjectType("PLAYER_MAGIC_WAND_ACTIVATE", TypePlayerMagicWandActivate.class);
		registerObjectType("PLAYER_MAGIC_WAND_CRAFT", TypePlayerMagicWandCraft.class);
		registerObjectType("PLAYER_MAGIC_WAND_DEACTIVATE", TypePlayerMagicWandDeactivate.class);
		registerObjectType("PLAYER_MAGIC_WAND_UPGRADE", TypePlayerMagicWandUpgrade.class);
	}

	// ----- get
	public MageController getController() {
		return controller;
	}

	// ----- activate
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		controller = (MagicController) ((MagicPlugin) PluginUtils.getPlugin("Magic")).getController();
		return true;
	}

}
