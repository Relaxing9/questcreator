package com.guillaumevdn.questcreator.lib.element.container;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.object.element.ElementNotifyQC;

/**
 * @author GuillaumeVDN
 */
public class ElementPositionStay extends ContainerElement {

	private ElementDuration warningDelay = addDuration("warning_delay", Need.optional(), null, null,
			TextEditorQC.descriptionQuestObjectPositionStayWarningDelay);
	private ElementNotifyQC warningNotify = add(
			new ElementNotifyQC(this, "warning_notify", Need.optional(), TextEditorQC.descriptionQuestObjectPositionStayWarningNotify));
	private ElementGoto failGoto = add(new ElementGoto(this, "fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectPositionStayFailGoto));

	public ElementPositionStay(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementDuration getWarningDelay() {
		return warningDelay;
	}

	public ElementNotifyQC getWarningNotify() {
		return warningNotify;
	}

	public ElementGoto getFailGoto() {
		return failGoto;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOK;
	}

	@Override
	public List<String> editorCurrentValue() {
		if (!readContains()) {
			return null;
		}
		List<String> desc = new ArrayList<>();
		warningDelay.parseGeneric().ifPresentDo(delay -> desc.add("warning delay : " + StringUtils.formatDurationMillis(delay)));
		failGoto.parseGeneric()
				.ifPresentDo(goto_ -> desc.add("fail goto : " + goto_.getType().name() + " " + StringUtils.toTextString(" ", goto_.getArguments())));
		return desc;
	}

}
