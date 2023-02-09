package com.guillaumevdn.questcreator.integration.racesofthana.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.integration.racesofthana.IntegrationInstanceRacesOfThana;
import com.zthana.racesofthana.objects.Race;

/**
 * @author GuillaumeVDN
 */
public class ElementRacesOfThanaRace extends ElementAbstractEnum<Race> {

	public ElementRacesOfThanaRace(Element parent, String id, Need need, Text editorDescription) {
		super(Race.class, false, parent, id, need, editorDescription);
	}

	@Override
	public List<Race> getValues() {
		return CollectionUtils.asList(IntegrationInstanceRacesOfThana.raceManager.getRaces().values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.PAPER;
	}

}
