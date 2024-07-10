package com.guillaumevdn.questcreator.integration.gps.object;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementObjectGPS extends ContainerElement {

	private ElementBoolean enabled = addBoolean("enabled", Need.optional(ConfigQC.gpsEnableDefault), TextEditorQC.descriptionIntegrationGPSObjectEnabled);
	private ElementGPSMode mode = add(new ElementGPSMode(this, "mode", Need.optional(GPSMode.GPS), TextEditorQC.descriptionIntegrationGPSObjectMode));
	private ElementGPSPoint customPoint = add(
			new ElementGPSPoint(this, "custom_point", Need.optional(), TextEditorQC.descriptionIntegrationGPSObjectCustomPoint));

	public ElementObjectGPS(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementBoolean getEnabled() {
		return enabled;
	}

	public ElementGPSMode getMode() {
		return mode;
	}

	public ElementGPSPoint getCustomPoint() {
		return customPoint;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.RAIL;
	}

	@Override
	public List<String> editorCurrentValue() {
		if (!enabled.parseGeneric().orElse(true)) {
			return CollectionUtils.asList("disabled");
		}
		List<String> desc = CollectionUtils.asList("enabled");
		desc.add("mode : " + mode.parseGeneric().orElse(GPSMode.GPS));
		customPoint.parseGeneric().ifPresentDo(point -> desc.add("custom point : " + point.getName()));
		return desc;
	}

}
