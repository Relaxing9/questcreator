package com.guillaumevdn.questcreator.integration.shopkeepers.element;

import java.util.List;
import java.util.stream.Collectors;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.EnumSelectorGUI;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.integration.shopkeepers.IntegrationInstanceShopkeepers;
import com.nisovin.shopkeepers.api.ShopkeepersAPI;
import com.nisovin.shopkeepers.api.shopkeeper.Shopkeeper;

/**
 * @author GuillaumeVDN
 */
public class ElementShopkeepersShopkeeper extends ElementAbstractEnum<Shopkeeper> {

	public ElementShopkeepersShopkeeper(Element parent, String id, Need need, Text editorDescription) {
		super(Shopkeeper.class, false /* ignored since overriden here */, parent, id, need, editorDescription);
	}

	@Override
	public List<Shopkeeper> getValues() {
		return ShopkeepersAPI.getShopkeeperRegistry().getAllShopkeepers().stream().collect(Collectors.toList());
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.PLAYER_HEAD;
	}

	@Override
	public List<String> editorIconLore() {
		List<String> lore = super.editorIconLore();
		lore.addAll(TextEditorQC.elementBasicShopkeeperSelect.parseLines());
		return lore;
	}

	@Override
	public void onEditorClick(ClickCall call) {
		// right-click : select
		if (call.getType().equals(ClickType.RIGHT)) {
			EnumSelectorGUI.openSelector(call.getClicker(), false, getSerializer(), () -> getValues(), editorIconType(),
					value -> value.getId() + " (" + value.getName() + ")",
					// on select
					value -> {
						setValue(CollectionUtils.asList(getSerializer().serialize(value)));
						call.getGUI().setRegularItem(buildEditorItem(call.getPageIndex(), call.getSlot()));
						call.reopenGUI();
						getSuperElement().onEditorChange(this);
					},
					// on cancel
					() -> {
						call.reopenGUI();
					});
		}
		// shift + right-click : import
		else if (call.getType().equals(ClickType.SHIFT_RIGHT)) {
			IntegrationInstanceShopkeepers.awaitShopkeeper(call.getClicker(), TextEditorGeneric.messageElementBasicImportNPC, value -> {
				setValue(CollectionUtils.asList(getSerializer().serialize(value)));
				call.getGUI().setRegularItem(buildEditorItem(call.getPageIndex(), call.getSlot()));
				call.reopenGUI();
				getSuperElement().onEditorChange(this);
			}, () -> call.reopenGUI());
		}
		// other
		else {
			super.onEditorClick(call);
		}
	}

}
