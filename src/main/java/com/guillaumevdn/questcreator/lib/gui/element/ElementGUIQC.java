package com.guillaumevdn.questcreator.lib.gui.element;

import java.io.File;
import java.util.List;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementClickType;
import com.guillaumevdn.gcore.lib.gui.element.ActiveElementGUI;
import com.guillaumevdn.gcore.lib.gui.element.ElementGUI;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.gui.element.item.ElementGUIItemListQC;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestStatusList;

/**
 * @author GuillaumeVDN
 */
public class ElementGUIQC extends ElementGUI {

	private ElementQuestStatusList showStatus = add(new ElementQuestStatusList(this, "show_status", Need.optional(CollectionUtils.asList(QuestStatus.values())),
			TextEditorQC.descriptionGuiShowStatus));
	private ElementBoolean orderQuests = addBoolean("order_quests", Need.optional(true), TextEditorQC.descriptionGuiOrderQuests);
	private ElementBoolean sortQuestsByStatus = addBoolean("sort_quests_by_status", Need.optional(true), TextEditorQC.descriptionGuiSortQuestsByStatus);
	private ElementClickType overrideClickTypeInfo = addClickType("override_click_type_info", Need.optional(),
			TextEditorQC.descriptionGuiOverrideClickTypeInfo);
	private ElementClickType overrideClickTypeStart = addClickType("override_click_type_start", Need.optional(),
			TextEditorQC.descriptionGuiOverrideClickTypeStart);
	private ElementClickType overrideClickTypeStartCoop = addClickType("override_click_type_start_coop", Need.optional(),
			TextEditorQC.descriptionGuiOverrideClickTypeStartCoop);
	private ElementClickType overrideClickTypeStop = addClickType("override_click_type_stop", Need.optional(),
			TextEditorQC.descriptionGuiOverrideClickTypeStop);
	private ElementClickType overrideClickTypeLeave = addClickType("override_click_type_leave", Need.optional(),
			TextEditorQC.descriptionGuiOverrideClickTypeLeave);

	private ElementGUIItemListQC contents = null;

	public ElementGUIQC(File file, String id) {
		super(file, id, false);
		contents = add(new ElementGUIItemListQC(this, "contents", Need.optional(), TextEditorGeneric.descriptionGuiContents));
	}

	public ElementQuestStatusList getShowStatus() {
		return showStatus;
	}

	public ElementBoolean getOrderQuests() {
		return orderQuests;
	}

	public ElementBoolean getSortQuestsByStatus() {
		return sortQuestsByStatus;
	}

	public ElementClickType getOverrideClickTypeInfo() {
		return overrideClickTypeInfo;
	}

	public ElementClickType getOverrideClickTypeStart() {
		return overrideClickTypeStart;
	}

	public ElementClickType getOverrideClickTypeStartCoop() {
		return overrideClickTypeStartCoop;
	}

	public ElementClickType getOverrideClickTypeStop() {
		return overrideClickTypeStop;
	}

	public ElementClickType getOverrideClickTypeLeave() {
		return overrideClickTypeLeave;
	}

	// ----- custom implementation

	@Override
	public List<ElementGUIItem> getContents() {
		return this.contents.getActualValues();
	}

	@Override
	public Optional<ElementGUIItem> getContent(String id) {
		return contents.getActualValue(id);
	}

	@Override
	public GPlugin getPlugin() {
		return QuestCreator.inst();
	}

	@Override
	public ActiveElementGUI build(Replacer replacer) {
		return new ActiveElementGUI(this, replacer);
	}

}
