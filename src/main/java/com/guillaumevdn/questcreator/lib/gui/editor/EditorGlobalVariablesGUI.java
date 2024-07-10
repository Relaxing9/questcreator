package com.guillaumevdn.questcreator.lib.gui.editor;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.WorkerGCore;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class EditorGlobalVariablesGUI extends EditorGUI {

	public EditorGlobalVariablesGUI(ClickCall fromCall) {
		super(QuestCreator.inst(), TextEditorQC.editorGlobalVariablesTitle.parseLine(), fromCall);
	}

	// ----- fill
	@Override
	protected boolean doFill() {
		// values
		int slot = -1;
		for (String variable : ConfigQC.globalVariables.keySet()) {
			// build icon
			ItemStack icon = ItemUtils.createItem(CommonMats.REDSTONE, "§a" + variable,
					TextEditorQC.editorGlobalVariableElementLore.replace("{current}", () -> ConfigQC.globalVariables.get(variable)).parseLines());
			// set item
			setRegularItem(new GUIItem("element_" + variable, ++slot, icon, call -> {
				// left-click : enter value
				if (call.getType().equals(ClickType.LEFT)) {
					WorkerGCore.inst().awaitChatWithSuggestedValue(call.getClicker(), TextEditorGeneric.messageElementBasicEditSuggestCurrent,
							ConfigQC.globalVariables.get(variable), value -> {
								ConfigQC.globalVariables.put(variable, value);
								YMLConfiguration config = QuestCreator.inst().loadConfigurationFile("global_variables.yml");
								config.write(variable, value);
								config.save();
								// reopen GUI (that refreshes it since it's an editor GUI)
								call.reopenGUI();
							}, () -> call.reopenGUI());
				}
				// shift + right-click : delete
				else if (call.getType().equals(ClickType.CONTROL_DROP)) {
					ConfigQC.globalVariables.remove(variable);
					YMLConfiguration config = QuestCreator.inst().loadConfigurationFile("global_variables.yml");
					config.write(variable, null);
					config.save();
					refill();
				}
			}));
		}
		// create item
		setPersistentItem(
				new GUIItem("new_element", 50, ItemUtils.createItem(CommonMats.BLAZE_ROD, TextEditorGeneric.controlAddElementName.parseLine(), null), call -> {
					// left-click : create
					if (call.getType().equals(ClickType.LEFT)) {
						WorkerGCore.inst().awaitChat(call.getClicker(), TextEditorGeneric.messageElementCreateEnterId, raw -> {
							// invalid id, or already exists
							final String id = raw.toLowerCase().trim();
							if (!StringUtils.isAlphanumeric(id.replace("_", ""))) {
								TextEditorGeneric.messageElementCreateInvalidId.replace("{value}", () -> id).send(call.getClicker());
								call.reopenGUI();
							} else if (ConfigQC.globalVariables.containsKey(id)) {
								TextEditorGeneric.messageElementCreateAlreadyExists.replace("{value}", () -> id).send(call.getClicker());
								call.reopenGUI();
							}
							// create element
							else {
								ConfigQC.globalVariables.put(id, "value");
								YMLConfiguration config = QuestCreator.inst().loadConfigurationFile("global_variables.yml");
								config.write(id, "value");
								config.save();
								// reopen GUI (that refreshes it since it's an editor GUI)
								call.reopenGUI();
							}
						}, () -> call.reopenGUI());
					}
				}));
		// done
		return super.doFill();
	}

}
