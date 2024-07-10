// package com.guillaumevdn.questcreator.integration.quantumrpg;
//
// import java.util.stream.Collectors;
//
// import org.bukkit.entity.Player;
//
// import com.guillaumevdn.questcreator.lib.coop.Party;
// import com.guillaumevdn.questcreator.lib.coop.PartyManager;
// import com.guillaumevdn.questcreator.lib.coop.PartyUtils.Type;
//
// import su.nightexpress.quantumrpg.QuantumRPG;
//
/// **
// * @author GuillaumeVDN
// */
// public class QuantumRPGPartyManager implements PartyManager {
//
// @Override
// public Type getType() {
// return Type.PARTY;
// }
//
// @Override
// public Party retrieve(Player player) {
// su.nightexpress.quantumrpg.modules.list.party.PartyManager.Party party =
// QuantumRPG.getInstance().getModuleCache().getPartyManager().getPlayerParty(player);
// Player leader = party == null ? null : party.getLeader().getPlayer();
// return leader == null ? null : new Party(leader, party.getMembers().stream().map(member ->
// member.getPlayer()).filter(p -> p != null).collect(Collectors.toList()));
// }
//
// }
