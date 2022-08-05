package com.guillaumevdn.questcreator.integration.superiorskyblock.event;

import java.util.ArrayList;
import java.util.List;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.missions.Mission;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementSuperiorSkyblockMission extends ElementAbstractEnum<Mission> {

	public ElementSuperiorSkyblockMission(Element parent, String id, Need need, Text editorDescription) {
		super(Mission.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Mission> getValues() {
		List<Mission> result = new ArrayList<>();  // bruuuh
		SuperiorSkyblockAPI.getMissions().getAllMissions().forEach(mission -> result.add(mission));
		return result;
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
