package com.guillaumevdn.questcreator.lib.branch.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public class ElementBranchReferenceList extends ElementAbstractEnumList<ElementBranch> {

	private final ElementModel model;

	public ElementBranchReferenceList(Element parent, ElementModel model, String id, Need need, Text editorDescription) {
		super(Serializer.of(ElementBranch.class, branch -> branch.getId(), string -> {
			return model.getBranches().getActualValue(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.model = model;
	}

	// ----- get
	public ElementModel getModel() {
		return model;
	}

	@Override
	public List<ElementBranch> getValues() {
		return CollectionUtils.asList(model.getBranches().getActualValues());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
