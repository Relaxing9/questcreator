// package com.guillaumevdn.questcreator.integration.quantumrpg.object;
//
// import org.bukkit.entity.Player;
// import org.bukkit.inventory.ItemStack;
//
// import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
// import com.guillaumevdn.gcore.lib.item.ItemCheck;
// import com.guillaumevdn.gcore.lib.item.ItemUtils;
// import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
// import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
// import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
// import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
// import com.guillaumevdn.questcreator.lib.object.EventRegistry;
// import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
// import com.guillaumevdn.questcreator.lib.object.type.player.item.AbstractTypePlayerItems;
//
// import su.nightexpress.quantumrpg.api.events.QuantumPlayerItemUseEvent;
//
/// **
// * @author GuillaumeVDN
// */
// public class TypePlayerQuantumRPGItemsUse extends AbstractTypePlayerItems<QuantumPlayerItemUseEvent> {
//
// public static final QuestObjectEvent EVENT = EventRegistry.inst().register(QuantumPlayerItemUseEvent.class,
// "getPlayer");
//
// public TypePlayerQuantumRPGItemsUse(String id) {
// super(id, CommonMats.APPLE, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.NO,
// AllowProgressConditions.YES, EVENT, true, "getItemStack");
// }
//
// // ----- call
// @Override
// protected void takeItemLater(ItemStack item, int amount, QuantumPlayerItemUseEvent event, Player eventPlayer) {
// if (!event.isCancelled()) {
// ItemUtils.take(eventPlayer, item, amount, ItemCheck.ExactSame, true);
// }
// }
//
// }
