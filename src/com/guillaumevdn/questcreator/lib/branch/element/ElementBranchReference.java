package com.guillaumevdn.questcreator.lib.branch.element;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModelReference;

/**
 * @author GuillaumeVDN
 */
public class ElementBranchReference extends ElementAbstractEnum<ElementBranch> {

	private final ElementModelReference model;

	public ElementBranchReference(Element parent, ElementModelReference model, String id, Need need, Text editorDescription) {
		super(Serializer.of(ElementBranch.class, branch -> branch.getId(), string -> {
			ElementModel m = model.parseGeneric().orNull();
			return m == null ? null : m.getBranches().getActualValue(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.model = model;
	}

	// ----- get
	public ElementModelReference getModel() {
		return model;
	}

	@Override
	public List<ElementBranch> getValues() {
		ElementModel m = model.parseGeneric().orNull();
		return m == null ? new ArrayList<>() : CollectionUtils.asList(m.getBranches().getActualValues());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
