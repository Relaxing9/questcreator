package com.guillaumevdn.questcreator.lib.gui.editor;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class EditorMainGUI extends EditorGUI {

	public EditorMainGUI() {
		super(QuestCreator.inst(), TextEditorQC.editorMainTitle.parseLine(), null);
	}

	// ----- fill
	@Override
	protected boolean doFill() {
		for (Editor editor : Editor.values()) {
			setPersistentItem(new GUIItem("editor_" + editor.name(), editor.getSlot(), editor.getIcon(), call -> editor.open(call)));
		}
		setPersistentItem(new GUIItem("editor_global_variables", 41,
				ItemUtils.createItem(CommonMats.REDSTONE, TextEditorQC.editorGlobalVariablesIconName.parseLine(), null),
				call -> new EditorGlobalVariablesGUI(call).openFor(call.getClicker(), call)));
		return true;
	}

}
