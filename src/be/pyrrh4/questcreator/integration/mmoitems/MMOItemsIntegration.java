package be.pyrrh4.questcreator.integration.mmoitems;

import be.pyrrh4.pyrcore.lib.integration.PluginIntegration;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.module.condition.ConditionType;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.QObjectType.Category;
import be.pyrrh4.questcreator.util.parseable.container.CPLocation;

public class MMOItemsIntegration extends PluginIntegration {

	// base
	public QObjectType OBJECT_SERVER_MMOITEMS_ITEM_GIVE = null;
	public ConditionType CONDITION_MMOITEMS_ITEM = null;

	public MMOItemsIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// object types
		OBJECT_SERVER_MMOITEMS_ITEM_GIVE = QObjectType.registerType("SERVER_MMOITEMS_ITEM_GIVE", ObjectServerMMOItemsItemGive.class, Category.SERVER, CPLocation.Need.USELESS, "MMOItems");
		// condition types
		CONDITION_MMOITEMS_ITEM = ConditionType.registerType("MMOITEMS_ITEM", ConditionMMOItemsItem.class, true, "MMOItems");
		// register
		QuestCreator.inst().setIntegrationMMOItems(this);
	}

	@Override
	public void disable() {
		// object types
		OBJECT_SERVER_MMOITEMS_ITEM_GIVE = OBJECT_SERVER_MMOITEMS_ITEM_GIVE.unregister();
		// condition types
		CONDITION_MMOITEMS_ITEM = CONDITION_MMOITEMS_ITEM.unregister();
		// unregister
		QuestCreator.inst().setIntegrationMMOItems(null);
	}

}
