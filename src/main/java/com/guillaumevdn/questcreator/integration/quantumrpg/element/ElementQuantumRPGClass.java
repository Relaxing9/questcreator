// package com.guillaumevdn.questcreator.integration.quantumrpg.element;
//
// import java.util.List;
//
// import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
// import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
// import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
// import com.guillaumevdn.gcore.lib.element.struct.Element;
// import com.guillaumevdn.gcore.lib.element.struct.Need;
// import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
// import com.guillaumevdn.gcore.lib.string.Text;
//
// import su.nightexpress.quantumrpg.QuantumRPG;
// import su.nightexpress.quantumrpg.modules.list.classes.api.RPGClass;
//
/// **
// * @author GuillaumeVDN
// */
// public class ElementQuantumRPGClass extends ElementAbstractEnum<RPGClass> {
//
// public ElementQuantumRPGClass(Element parent, String id, Need need, Text editorDescription) {
// super(RPGClass.class, false, parent, id, need, editorDescription);
// }
//
// @Override
// public List<RPGClass> getValues() {
// return CollectionUtils.asList(QuantumRPG.getInstance().getModuleCache().getClassManager().getClasses());
// }
//
// @Override
// public Mat editorIconType() {
// return CommonMats.DIAMOND_SWORD;
// }
//
// }
