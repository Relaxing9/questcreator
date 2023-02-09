package com.guillaumevdn.questcreator.lib.reward;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;

/**
 * @author GuillaumeVDN
 */
public class ElementRewardObject extends ContainerElement {

	private ElementQuestObject object = add(new ElementQuestObject(this, "object", Need.required(), TextEditorQC.descriptionRewardObjectObject));
	private ElementInteger minStreak = null;
	private ElementInteger maxStreak = null;

	public ElementRewardObject(Element parent, String id, boolean allowStreak, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		minStreak = !allowStreak ? null : addInteger("min_streak", Need.optional(0), TextEditorQC.descriptionRewardObjectMinStreak);
		maxStreak = !allowStreak ? null : addInteger("max_streak", Need.optional(Integer.MAX_VALUE), TextEditorQC.descriptionRewardObjectMaxStreak);
	}

	// ----- get
	public ElementQuestObject getObject() {
		return object;
	}

	public ElementInteger getMinStreak() {
		return minStreak;
	}

	public ElementInteger getMaxStreak() {
		return maxStreak;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = CollectionUtils.asList(object.getType().getId());
		if (minStreak != null && maxStreak != null) {
			int min = minStreak.parseGeneric().orElse(0);
			if (min > 0) {
				desc.add("min streak : " + min);
			}
			int max = maxStreak.parseGeneric().orElse(Integer.MAX_VALUE);
			if (max != Integer.MAX_VALUE) {
				desc.add("max streak : " + max);
			}
		}
		return desc;
	}

}
