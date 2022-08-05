package com.guillaumevdn.questcreator.lib.functional;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnumList;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.gcore.lib.string.Text;

/**
 * @author GuillaumeVDN
 */
public class ElementFunctionalBranchReferenceList extends ElementAbstractEnumList<ElementFunctionalBranch> {

	private final ElementFunctionalModel model;

	public ElementFunctionalBranchReferenceList(Element parent, ElementFunctionalModel model, String id, Need need, Text editorDescription) {
		super(Serializer.of(ElementFunctionalBranch.class, branch -> branch.getId(), string -> {
			return model.getBranches().getValue(string).orNull();
		}, false), false, parent, id, need, editorDescription);
		this.model = model;
	}

	// ----- get
	public ElementFunctionalModel getModel() {
		return model;
	}

	@Override
	public List<ElementFunctionalBranch> getValues() {
		return CollectionUtils.asList(model.getBranches().values());
	}

	@Override
	public Mat editorIconType() {
		return CommonMats.DIAMOND_PICKAXE;
	}

}
