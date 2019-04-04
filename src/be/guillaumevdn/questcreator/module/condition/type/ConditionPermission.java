package be.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.module.condition.Condition;
import be.guillaumevdn.questcreator.module.condition.ConditionType;
import be.guillaumevdn.gcore.lib.Perm;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPPerm;

public class ConditionPermission extends Condition {

	// base
	private PPPerm permission = addComponent(new PPPerm("permission", this, null, false, 9, EditorGUI.ICON_TECHNICAL, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_PERMISSIONLORE.getLines()));

	public ConditionPermission(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.PERMISSION, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPPerm getPermission() {
		return permission;
	}

	public Perm getPermission(Player parser) {
		return permission.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser) {
		Perm permission = getPermission(player);
		return permission == null ? false : permission.has(player);
	}

	@Override
	public void take(Player player, Player parser) {
		// TODO : with vault
	}

}
