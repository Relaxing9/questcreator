package com.guillaumevdn.questcreator.integration.mmoitems;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.QObjectType.Category;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

public class MMOItemsIntegration extends PluginIntegration {

	// base
	public ConditionType CONDITION_MMOITEMS_ITEM = null;
	public QObjectType OBJECT_SERVER_MMOITEMS_ITEM_GIVE = null;
	public QObjectType OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT = null;
	public QObjectType OBJECT_PLAYER_MMOITEMS_NPC_INTERACT = null;

	public MMOItemsIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_SERVER_MMOITEMS_ITEM_GIVE = QObjectType.registerType("SERVER_MMOITEMS_ITEM_GIVE", ObjectServerMMOItemsItemGive.class, Category.SERVER, CPLocation.Need.USELESS, "MMOItems");
		OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT = QObjectType.registerType("OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT", ObjectPlayerMMOItemsCitizensNpcInteract.class, Category.SERVER, CPLocation.Need.USELESS, "MMOItems", "Citizens");
		OBJECT_PLAYER_MMOITEMS_NPC_INTERACT = QObjectType.registerType("OBJECT_PLAYER_MMOITEMS_NPC_INTERACT", ObjectPlayerMMOItemsNpcInteract.class, Category.SERVER, CPLocation.Need.USELESS, "MMOItems", "ProtocolLib");
		// condition types
		CONDITION_MMOITEMS_ITEM = ConditionType.registerType("MMOITEMS_ITEM", ConditionMMOItemsItem.class, true, "MMOItems");
		// register
		QuestCreator.inst().setIntegrationMMOItems(this);
	}

	@Override
	public void disable() {
		// object types
		OBJECT_SERVER_MMOITEMS_ITEM_GIVE = OBJECT_SERVER_MMOITEMS_ITEM_GIVE.unregister();
		OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT = OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT.unregister();
		OBJECT_PLAYER_MMOITEMS_NPC_INTERACT = OBJECT_PLAYER_MMOITEMS_NPC_INTERACT.unregister();
		// condition types
		CONDITION_MMOITEMS_ITEM = CONDITION_MMOITEMS_ITEM.unregister();
		// unregister
		QuestCreator.inst().setIntegrationMMOItems(null);
	}

}
