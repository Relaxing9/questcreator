package com.guillaumevdn.questcreator.lib.gui.element.item.type.quests;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.fake.FakeSuperElement;
import com.guillaumevdn.gcore.lib.gui.element.ActiveElementGUI;
import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItem;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.IconNeed;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.element.basic.ElementLocationsMode;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.GUIItemTypesQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModelReferenceList;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class TypeQuests extends GUIItemType {

	public TypeQuests(String id) {
		super(id, IconNeed.OPTIONAL, CommonMats.DIAMOND_SWORD);
	}

	@Override
	protected void doFillTypeSpecificElements(ElementGUIItem item) {
		super.doFillTypeSpecificElements(item);
		item.add(new ElementModelReferenceList(item, "quests", Need.required(), TextEditorQC.descriptionGuiItemQuestsQuests));
		item.add(new ElementLocationsMode(item, "mode", Need.optional(LocationsMode.SAME_ITEM_ON_ALL_LOCATIONS), TextEditorQC.descriptionGuiItemQuestsMode));
	}

	@Override
	public ActiveItemHolder newActive(ActiveGUI instance, ItemHolder holder, ElementGUIItem element) {
		Optional<ElementGUIQC> qc = Optional.of(instance).ifPresentMapCastOrNull(ActiveElementGUI.class).ifPresentMap(ActiveElementGUI::getElement)
				.ifPresentMapCastOrNull(ElementGUIQC.class);
		List<QuestStatus> showStatus = qc.ifPresentMapOptional(elem -> elem.getShowStatus().parse(instance.getReplacer()))
				.orElse(CollectionUtils.asList(QuestStatus.values()));
		boolean orderQuests = qc.ifPresentMapOptional(elem -> elem.getOrderQuests().parse(instance.getReplacer())).orElse(true);
		boolean sortQuestsByStatus = qc.ifPresentMapOptional(elem -> elem.getSortQuestsByStatus().parse(instance.getReplacer())).orElse(true);

		ClickType clickTypeInfo = qc.ifPresentMapOptional(g -> g.parseElementAs("override_click_type_info", ClickType.class, instance.getReplacer()))
				.orElse(ConfigQC.guiClickTypeInfo);
		ClickType clickTypeStart = qc.ifPresentMapOptional(g -> g.parseElementAs("override_click_type_start", ClickType.class, instance.getReplacer()))
				.orElse(ConfigQC.guiClickTypeStart);
		ClickType clickTypeStartCoop = qc.ifPresentMapOptional(g -> g.parseElementAs("override_click_type_start_coop", ClickType.class, instance.getReplacer()))
				.orElse(ConfigQC.guiClickTypeStartCoop);
		ClickType clickTypeStop = qc.ifPresentMapOptional(g -> g.parseElementAs("override_click_type_stop", ClickType.class, instance.getReplacer()))
				.orElse(ConfigQC.guiClickTypeStop);
		ClickType clickTypeLeave = qc.ifPresentMapOptional(g -> g.parseElementAs("override_click_type_leave", ClickType.class, instance.getReplacer()))
				.orElse(ConfigQC.guiClickTypeLeave);

		return new ActiveItemHolderQuests(instance, holder, element, showStatus, orderQuests, sortQuestsByStatus, ConfigQC.guiCloseStartQuest, clickTypeInfo,
				clickTypeStart, clickTypeStartCoop, clickTypeStop, clickTypeLeave);
	}

	public static ActiveItemHolder newActiveFrom(ActiveGUI instance, ElementModel model, ItemHolder holder) {
		return newActiveFrom(instance, model, holder, CollectionUtils.asList(QuestStatus.values()), true, true, ConfigQC.guiCloseStartQuest,
				ConfigQC.guiClickTypeInfo, ConfigQC.guiClickTypeStart, ConfigQC.guiClickTypeStartCoop, ConfigQC.guiClickTypeStop, ConfigQC.guiClickTypeLeave);
	}

	// private static final ItemStack itemIssue = ItemUtils.createItem(CommonMats.APPLE, "§aHow did we get here ?",
	// CollectionUtils.asList("§7(no icon found)")); // idk but this has happened for two people ; FIXME investigate

	public static ActiveItemHolder newActiveFrom(ActiveGUI instance, ElementModel model, ItemHolder holder, List<QuestStatus> allowStatus, boolean orderQuests,
			boolean sortQuestsByStatus, boolean closeGUIAfterStartingQuest, ClickType clickTypeInfo, ClickType clickTypeStart, ClickType clickTypeStartCoop,
			ClickType clickTypeStop, ClickType clickTypeLeave) {

		// create fake element
		FakeSuperElement fakeSuper = new FakeSuperElement(QuestCreator.inst(), holder.getId());
		ElementGUIItem element = new ElementGUIItem(fakeSuper, holder.getId(), Need.optional(), null);
		element.changeType(GUIItemTypesQC.QC_QUESTS);
		// element.getElementAs("icon", ElementItem.class).importValue(itemIssue, null);
		element.getElementAs("quests", ElementModelReferenceList.class).setValue(CollectionUtils.asList(model.getId()));

		// create
		return new ActiveItemHolderQuests(instance, holder, element, allowStatus, orderQuests, sortQuestsByStatus, closeGUIAfterStartingQuest, clickTypeInfo,
				clickTypeStart, clickTypeStartCoop, clickTypeStop, clickTypeLeave);
	}

}
