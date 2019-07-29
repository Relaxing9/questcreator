package com.guillaumevdn.questcreator.integration.quantumrpg;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class QuantumRPGIntegration extends PluginIntegration {

	// base
	//public QObjectType OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE = null;
	//public QObjectType OBJECT_PLAYER_QUANTUMRPG_CONSUME_ITEM_USE = null;
	//public QObjectType OBJECT_PLAYER_QUANTUMRPG_CUSTOM_ITEM_USE = null;
	//public QObjectType OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY = null;
	public QObjectType OBJECT_PLAYER_QUANTUMRPG_ITEM_PICKUP = null;
	public QObjectType OBJECT_PLAYER_QUANTUMRPG_SOCKET_EXTRACT = null;
	public QObjectType OBJECT_SERVER_QUANTUMRPG_ITEM_GIVE = null;
	public ConditionType CONDITION_QUANTUMRPG_ITEM = null;
	private QuantumRPGEvents listeners = null;

	public QuantumRPGIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		//OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE = QObjectType.registerType("PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE", ObjectPlayerQuantumRPGActiveItemUse.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		//OBJECT_PLAYER_QUANTUMRPG_CONSUME_ITEM_USE = QObjectType.registerType("PLAYER_QUANTUMRPG_CONSUME_ITEM_USE", ObjectPlayerQuantumRPGConsumeItemUse.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		//OBJECT_PLAYER_QUANTUMRPG_CUSTOM_ITEM_USE = QObjectType.registerType("PLAYER_QUANTUMRPG_CUSTOM_ITEM_USE", ObjectPlayerQuantumRPGCustomItemUse.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		//OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY = QObjectType.registerType("PLAYER_QUANTUMRPG_ITEM_IDENTIFY", ObjectPlayerQuantumRPGItemIdentify.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		OBJECT_PLAYER_QUANTUMRPG_ITEM_PICKUP = QObjectType.registerType("PLAYER_QUANTUMRPG_ITEM_PICKUP", ObjectPlayerQuantumRPGItemPickup.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		OBJECT_PLAYER_QUANTUMRPG_SOCKET_EXTRACT = QObjectType.registerType("PLAYER_QUANTUMRPG_SOCKET_EXTRACT", ObjectPlayerQuantumRPGSocketExtract.class, Category.PLAYER, CPLocation.Need.OPTIONAL, "QuantumRPG");
		OBJECT_SERVER_QUANTUMRPG_ITEM_GIVE = QObjectType.registerType("SERVER_QUANTUMRPG_ITEM_GIVE", ObjectServerQuantumRPGItemGive.class, Category.SERVER, CPLocation.Need.USELESS, "QuantumRPG");
		// condition types
		CONDITION_QUANTUMRPG_ITEM = ConditionType.registerType("QUANTUMRPG_ITEM", ConditionQuantumRPGItem.class, "QuantumRPG");
		// events
		Bukkit.getPluginManager().registerEvents(listeners = new QuantumRPGEvents(), QuestCreator.inst());
		// register
		QuestCreator.inst().setIntegrationQuantumRPG(this);
	}

	@Override
	public void disable() {
		// object types
		//OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE = OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE.unregister();
		//OBJECT_PLAYER_QUANTUMRPG_CONSUME_ITEM_USE = OBJECT_PLAYER_QUANTUMRPG_CONSUME_ITEM_USE.unregister();
		//OBJECT_PLAYER_QUANTUMRPG_CUSTOM_ITEM_USE = OBJECT_PLAYER_QUANTUMRPG_CUSTOM_ITEM_USE.unregister();
		//OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY = OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY.unregister();
		OBJECT_PLAYER_QUANTUMRPG_ITEM_PICKUP = OBJECT_PLAYER_QUANTUMRPG_ITEM_PICKUP.unregister();
		OBJECT_PLAYER_QUANTUMRPG_SOCKET_EXTRACT = OBJECT_PLAYER_QUANTUMRPG_SOCKET_EXTRACT.unregister();
		OBJECT_SERVER_QUANTUMRPG_ITEM_GIVE = OBJECT_SERVER_QUANTUMRPG_ITEM_GIVE.unregister();
		// condition types
		CONDITION_QUANTUMRPG_ITEM = CONDITION_QUANTUMRPG_ITEM.unregister();
		// events
		HandlerList.unregisterAll(listeners);
		listeners = null;
		// unregister
		QuestCreator.inst().setIntegrationQuantumRPG(null);
	}

}
