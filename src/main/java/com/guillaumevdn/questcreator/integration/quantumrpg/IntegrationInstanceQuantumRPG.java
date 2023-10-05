//package com.guillaumevdn.questcreator.integration.quantumrpg;
//
//import com.guillaumevdn.gcore.lib.integration.Integration;
//import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
//import com.guillaumevdn.questcreator.integration.quantumrpg.condition.ConditionTypeQuantumRPGLogic;
//import com.guillaumevdn.questcreator.integration.quantumrpg.object.TypePlayerQuantumRPGItemsPickup;
//import com.guillaumevdn.questcreator.integration.quantumrpg.object.TypePlayerQuantumRPGItemsUse;
//import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
//
//import su.nightexpress.quantumrpg.QuantumRPG;
//import su.nightexpress.quantumrpg.modules.list.classes.api.RPGClass;
//
///**
// * @author GuillaumeVDN
// */
//public class IntegrationInstanceQuantumRPG extends IntegrationInstanceQC {
//
//	public IntegrationInstanceQuantumRPG(Integration integration) {
//		super(integration);
//		// serializer
//		registerSerializer(RPGClass.class, RPGClass::getId, string -> QuantumRPG.getInstance().getModuleCache().getClassManager().getClassById(string));
//		// conditions
//		registerConditionType("QUANTUMRPG_LOGIC", ConditionTypeQuantumRPGLogic.class);
//		// object
//		registerObjectType("PLAYER_QUANTUMRPG_ITEMS_PICKUP", TypePlayerQuantumRPGItemsPickup.class);
//		registerObjectType("PLAYER_QUANTUMRPG_ITEMS_USE", TypePlayerQuantumRPGItemsUse.class);
//	}
//
//	// ----- activation
//	@Override
//	public boolean activate() {
//		if (!super.activate()) {
//			return false;
//		}
//		PartyUtils.registerManager(new QuantumRPGPartyManager());
//		return true;
//	}
//
//	@Override
//	public void deactivate() {
//		PartyUtils.unregisterManager(QuantumRPGPartyManager.class);
//		super.deactivate();
//	}
//
//}
