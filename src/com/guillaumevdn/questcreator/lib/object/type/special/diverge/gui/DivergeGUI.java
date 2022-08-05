package com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui;

import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class DivergeGUI extends ActiveExtraElementGUI {

	public DivergeGUI(Replacer replacer) {
		super(ConfigQC.guiDiverge, replacer, null, Option.DONT_UNREGISTER_ON_CLOSE);
	}

}
