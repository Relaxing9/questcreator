package com.guillaumevdn.questcreator.integration.gps.object;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.live.bemmamin.gps.logic.GPSManager;
import com.live.bemmamin.gps.logic.Point;

/**
 * @author GuillaumeVDN
 */
public class ElementGPSPoint extends ElementAbstractEnum<Point> {

	public ElementGPSPoint(Element parent, String id, Need need, Text editorDescription) {
		super(Point.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Point> getValues() {
		return CollectionUtils.asList(GPSManager.getInstance().getGlobalPoints());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.RAIL;
	}

}
