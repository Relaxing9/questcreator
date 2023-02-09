package com.guillaumevdn.questcreator.lib.element.container;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.container.ElementNotify;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementDialogReset extends ContainerElement {

	private ElementDuration resetDelay;
	private ElementDouble resetDistance;
	private ElementNotify resetNotify;
	private ElementGoto resetGoto;

	public ElementDialogReset(Element parent, String id, Need need, boolean allowGoto, Text editorDescription) {
		super(parent, id, need, editorDescription);
		resetDelay = addDuration("reset_delay", Need.optional(), null, null, TextEditorQC.descriptionDialogResetDelay);
		resetDistance = addDouble("reset_distance", Need.optional(5d), TextEditorQC.descriptionDialogResetDistance);
		resetNotify = addNotify("reset_notify", Need.optional(), TextEditorQC.descriptionDialogResetNotify);
		resetGoto = !allowGoto ? null : add(new ElementGoto(this, "reset_goto", Need.optional(), TextEditorQC.descriptionDialogResetGoto));
	}

	// ----- get
	public ElementDuration getResetDelay() {
		return resetDelay;
	}

	public ElementDouble getResetDistance() {
		return resetDistance;
	}

	public ElementNotify getResetNotify() {
		return resetNotify;
	}

	public ElementGoto getResetGoto() {
		return resetGoto;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> result = new ArrayList<>();
		resetDelay.parseGeneric().ifPresentDo(delay -> result.add("after " + resetDelay.editorCurrentValue()));
		resetDistance.parseGeneric().ifPresentDo(distance -> result.add("if too far (" + NumberUtils.round(distance, 2) + "m)"));
		return !result.isEmpty() ? result : null;
	}

}
