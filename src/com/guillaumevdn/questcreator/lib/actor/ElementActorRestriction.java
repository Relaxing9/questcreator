package com.guillaumevdn.questcreator.lib.actor;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementLinear;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.serialization.SerializerQC;

/**
 * @author GuillaumeVDN
 */
public class ElementActorRestriction extends ElementLinear<ActorRestrictionType, ActorRestriction> {

	public ElementActorRestriction(Element parent, String id, Need need, Text editorDescription) {
		super(SerializerQC.ACTOR_RESTRICTION, parent, id, need, editorDescription, CollectionUtils.asList(ActorRestrictionType.values()));
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.IRON_DOOR;
	}

}
