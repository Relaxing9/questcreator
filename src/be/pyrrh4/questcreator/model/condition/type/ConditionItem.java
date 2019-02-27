package be.pyrrh4.questcreator.model.condition.type;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemListSetting;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;

public class ConditionItem extends Condition {

	// base
	public ConditionItem(Loadable<?> parent, String id) {
		super(parent, id, ConditionType.ITEM);
		registerSetting(new SettingEnum<Operation>("operation", "HAS", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new ItemListSetting(this, "items", true, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ITEMSLORE.getLines()));
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parsingPlayer) {
		ItemListSetting items = getLoadSetting("items");
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(player);
		return Utils.equals(operation, items.isValid(player, parsingPlayer) ? Operation.HAS : Operation.HAS_NOT);
	}

	@Override
	public void take(Player player, Player parsingPlayer) {
		ItemListSetting items = getLoadSetting("items");
		items.remove(player, parsingPlayer, false);
	}

	// operation
	public static enum Operation {
		HAS, HAS_NOT;
	}

}
