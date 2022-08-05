package com.guillaumevdn.questcreator.lib.gui.editor;

import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.element.struct.list.referenceable.ElementsContainer;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.reflection.Reflection;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public enum Editor {

	// ----- quests
	MODELS(10, CommonMats.DIAMOND_PICKAXE, TextEditorQC.editorModelsIconName, TextEditorQC.editorModelsTitle, "models"),
	GROUPS(11, CommonMats.ENDER_CHEST, TextEditorQC.editorGroupsIconName, TextEditorQC.editorGroupsTitle, "groups"),
	STATES(12, CommonMats.COMMAND_BLOCK, TextEditorQC.editorGlobalStatesIconName, TextEditorQC.editorGlobalStatesTitle, "states"),
	// ----- quest activation
	ACTIVATORS(16, CommonMats.REDSTONE, TextEditorQC.editorActivatorsIconName, TextEditorQC.editorActivatorsTitle, "activators"),
	POOLS(25, CommonMats.COMMAND_BLOCK, TextEditorQC.editorPoolsIconName, TextEditorQC.editorPoolsTitle, "pools"),
	GUIS(34, CommonMats.CHEST, TextEditorQC.editorGUIsIconName, TextEditorQC.editorGUIsTitle, "guis"),
	GUI_ITEMS(43, CommonMats.APPLE, TextEditorQC.editorGlobalGUIItemsIconName, TextEditorQC.editorGlobalGUIItemsTitle, "globalGuiItems"),
	// ----- global
	CONDITIONS(37, CommonMats.COMPARATOR, TextEditorQC.editorGlobalConditionsIconName, TextEditorQC.editorGlobalConditionsTitle, "globalConditions"),
	OBJECTS(38, CommonMats.DIAMOND_SWORD, TextEditorQC.editorGlobalObjectsIconName, TextEditorQC.editorGlobalObjectsTitle, "globalQuestObjects"),
	BRANCHES(39, CommonMats.REPEATER, TextEditorQC.editorGlobalBranchesIconName, TextEditorQC.editorGlobalBranchesTitle, "globalBranches"),
	TIME_FRAMES(40, CommonMats.CLOCK, TextEditorQC.editorGlobalTimeFramesIconName, TextEditorQC.editorGlobalTimeFramesTitle, "globalTimeFrames"),
	// ----- global variables are here at slot 34
	;

	private int slot;
	private ItemStack icon;
	private Consumer<ClickCall> opener;

	Editor(int slot, Mat icon, Text iconName, Text title, String containerFieldName) {
		this.slot = slot;
		this.icon = ItemUtils.addAllFlags(ItemUtils.createItem(icon, iconName.parseLine(), null));
		this.opener = call -> {
			try {
				ElementsContainer container = Reflection.getField("com.guillaumevdn.questcreator.ConfigQC", containerFieldName).retrieve(null).get();
				EditorGUI gui = container.editorGUI(QuestCreator.inst(), title.parseLine(), call);
				if (gui != null) {
					gui.openFor(call.getClicker(), call);
				}
			} catch (Throwable error) {
				QuestCreator.inst().getMainLogger().error("Couldn't open editor " + name(), error);
			}
		};
	}

	// ----- get
	public int getSlot() {
		return slot;
	}

	public ItemStack getIcon() {
		return icon;
	}

	// ----- do
	public void open(ClickCall call) {
		opener.accept(call);
	}

}
