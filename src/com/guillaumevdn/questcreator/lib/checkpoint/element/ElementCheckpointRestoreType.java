package com.guillaumevdn.questcreator.lib.checkpoint.element;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.checkpoint.CheckpointRestoreType;

/**
 * @author GuillaumeVDN
 */
public class ElementCheckpointRestoreType extends ElementEnum<CheckpointRestoreType> {

	public ElementCheckpointRestoreType(Element parent, String id, Need need, Text editorDescription) {
		super(CheckpointRestoreType.class, parent, id, need, editorDescription);
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.REPEATER;
	}

}
