package com.guillaumevdn.questcreator.integration.magic;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;

public class MagicIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_PLAYER_MAGIC_MOB_KILL = null;
	public QObjectType OBJECT_PLAYER_MAGIC_SPELL_ADD = null;
	public QObjectType OBJECT_PLAYER_MAGIC_SPELL_CAST = null;
	public QObjectType OBJECT_PLAYER_MAGIC_SPELL_UPGRADE = null;
	public QObjectType OBJECT_PLAYER_MAGIC_WAND_ACTIVATE = null;
	public QObjectType OBJECT_PLAYER_MAGIC_WAND_CRAFT = null;
	public QObjectType OBJECT_PLAYER_MAGIC_WAND_DEACTIVATE = null;
	public QObjectType OBJECT_PLAYER_MAGIC_WAND_UPGRADE = null;

	public MagicIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	private Listener listeners = null;

	@Override
	public void enable() {
		// object types
		OBJECT_PLAYER_MAGIC_MOB_KILL = QObjectType.registerType("PLAYER_MAGIC_MOB_KILL", ObjectPlayerMagicMobKill.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_SPELL_ADD = QObjectType.registerType("PLAYER_MAGIC_SPELL_ADD", ObjectPlayerMagicSpellAdd.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_SPELL_CAST = QObjectType.registerType("PLAYER_MAGIC_SPELL_CAST", ObjectPlayerMagicSpellCast.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_SPELL_UPGRADE = QObjectType.registerType("PLAYER_MAGIC_SPELL_UPGRADE", ObjectPlayerMagicSpellUpgrade.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_WAND_ACTIVATE = QObjectType.registerType("PLAYER_MAGIC_WAND_ACTIVATE", ObjectPlayerMagicWandActivate.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_WAND_CRAFT = QObjectType.registerType("PLAYER_MAGIC_WAND_CRAFT", ObjectPlayerMagicWandCraft.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_WAND_DEACTIVATE = QObjectType.registerType("PLAYER_MAGIC_WAND_DEACTIVATE", ObjectPlayerMagicWandDeactivate.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		OBJECT_PLAYER_MAGIC_WAND_UPGRADE = QObjectType.registerType("PLAYER_MAGIC_WAND_UPGRADE", ObjectPlayerMagicWandUpgrade.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "Magic");
		// listeners
		Bukkit.getPluginManager().registerEvents(listeners = new EventsMagic(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationMagic(this);
	}

	@Override
	public void disable() {
		// object types
		this.OBJECT_PLAYER_MAGIC_MOB_KILL = OBJECT_PLAYER_MAGIC_MOB_KILL.unregister();
		this.OBJECT_PLAYER_MAGIC_SPELL_ADD = OBJECT_PLAYER_MAGIC_SPELL_ADD.unregister();
		this.OBJECT_PLAYER_MAGIC_SPELL_CAST = OBJECT_PLAYER_MAGIC_SPELL_CAST.unregister();
		this.OBJECT_PLAYER_MAGIC_SPELL_UPGRADE = OBJECT_PLAYER_MAGIC_SPELL_UPGRADE.unregister();
		this.OBJECT_PLAYER_MAGIC_WAND_ACTIVATE = OBJECT_PLAYER_MAGIC_WAND_ACTIVATE.unregister();
		this.OBJECT_PLAYER_MAGIC_WAND_CRAFT = OBJECT_PLAYER_MAGIC_WAND_CRAFT.unregister();
		this.OBJECT_PLAYER_MAGIC_WAND_DEACTIVATE = OBJECT_PLAYER_MAGIC_WAND_DEACTIVATE.unregister();
		this.OBJECT_PLAYER_MAGIC_WAND_UPGRADE = OBJECT_PLAYER_MAGIC_WAND_UPGRADE.unregister();
		// listeners
		if (listeners != null) {
			HandlerList.unregisterAll(listeners);
		}
		// unregister
		QuestCreator.inst().setIntegrationMagic(null);
	}

}
