package com.guillaumevdn.questcreator.lib.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.editor.EnumSelectorGUI;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementValueList;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall.ClickType;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementModelReferenceList extends ElementValueList<ElementModel> {

	public ElementModelReferenceList(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerQC.MODEL, parent, id, need, editorDescription);
	}

	// ----- parse
	@Override
	protected List<ElementModel> doParseString(String raw) throws ParsingError {
		List<ElementModel> value = null;
		// group of quests
		if (raw.toLowerCase().startsWith("group:")) {
			ElementGroup group = ConfigQC.groups.getElement(raw.substring("group:".length())).orNull();
			if (group != null) {
				value = group.getQuests().parseGeneric().orEmptyList();
			}
		}
		// pool of quests
		if (raw.toLowerCase().startsWith("pool:")) {
			ElementPool pool = ConfigQC.pools.getElement(raw.substring("pool:".length())).orNull();
			if (pool != null) {
				List<ElementModel> v = new ArrayList<>();
				pool.getQuests().values().stream().forEach(quest -> {
					ConfigQC.models.getElement(quest.getId()).ifPresentDo(model -> v.add(model));
				});
				pool.getQuestGroups().values().stream().forEach(g -> {
					ElementGroup group = ConfigQC.groups.getElement(g.getId()).orNull();
					if (group != null) {
						v.addAll(group.getQuests().parseGeneric().orEmptyList());
					}
				});
				value = v;
			}
		}
		// just quests
		else {
			ElementModel model = ConfigQC.models.getElement(raw).orNull();
			if (model != null) {
				value = CollectionUtils.asList(model);
			}
		}
		if (value == null) {
			throw new ParsingError(this, "invalid value '" + raw + "'");
		}
		return CollectionUtils.asList(value);
	}

	@Override
	protected List<ElementModel> doParseList(List<String> raw) throws ParsingError {
		List<ElementModel> value = new ArrayList<>();
		for (String r : raw) {
			value.addAll(doParseString(r));
		}
		return value;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

	@Override
	protected List<String> editorLineIconLore(int lineIndex) {
		List<String> lore = super.editorLineIconLore(lineIndex);
		lore.addAll(TextEditorGeneric.controlSelect.parseLines());
		return lore;
	}

	@Override
	public void onEditorOtherClickEdit(int lineIndex, ClickCall call) {
		// right-click : select
		if (call.getType().equals(ClickType.RIGHT)) {
			LinkedHashMap<ElementModel, Mat> values = new LinkedHashMap<>();
			ConfigQC.models.values().forEach(model -> values.put(model, model.editorIconType()));
			EnumSelectorGUI.openSelector(call.getClicker(), false, getSerializer(), () -> values, value -> {
				List<String> newValue = getRawValueCopy();
				if (newValue == null) {
					setValue(CollectionUtils.asList(getSerializer().serialize(value)));
				} else {
					if (lineIndex >= getRawValue().size()) {
						newValue.add(getSerializer().serialize(value));
					} else {
						newValue.set(lineIndex, getSerializer().serialize(value));
					}
					setValue(newValue);
				}
				// reopen GUI (that refreshes it since it's an editor GUI)
				call.reopenGUI();
				getSuperElement().onEditorChange(this);
			}, () -> call.reopenGUI());
		}
		// other
		else {
			super.onEditorOtherClickEdit(lineIndex, call);
		}
	}

}
