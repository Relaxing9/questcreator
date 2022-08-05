package com.guillaumevdn.questcreator.integration.superiorskyblock;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.missions.Mission;
import com.bgsoftware.superiorskyblock.api.upgrades.Upgrade;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.superiorskyblock.object.TypePlayerSuperiorSkyblockIslandBlocksHave;
import com.guillaumevdn.questcreator.integration.superiorskyblock.object.TypePlayerSuperiorSkyblockIslandCreate;
import com.guillaumevdn.questcreator.integration.superiorskyblock.object.TypePlayerSuperiorSkyblockIslandDisband;
import com.guillaumevdn.questcreator.integration.superiorskyblock.object.TypePlayerSuperiorSkyblockIslandUpgrade;
import com.guillaumevdn.questcreator.integration.superiorskyblock.object.TypePlayerSuperiorSkyblockMissionComplete;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceSuperiorSkyblock2 extends IntegrationInstanceQC {

	public IntegrationInstanceSuperiorSkyblock2(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(Mission.class, Mission::getName, string -> SuperiorSkyblockAPI.getMissions().getMission(string));
		registerSerializer(Upgrade.class, Upgrade::getName, string -> SuperiorSkyblockAPI.getUpgrades().getUpgrade(string));
		// objects
		registerObjectType("PLAYER_SUPERIORSKYBLOCK_ISLAND_BLOCKS_HAVE", TypePlayerSuperiorSkyblockIslandBlocksHave.class);
		registerObjectType("PLAYER_SUPERIORSKYBLOCK_ISLAND_CREATE", TypePlayerSuperiorSkyblockIslandCreate.class);
		registerObjectType("PLAYER_SUPERIORSKYBLOCK_ISLAND_DISBAND", TypePlayerSuperiorSkyblockIslandDisband.class);
		registerObjectType("PLAYER_SUPERIORSKYBLOCK_ISLAND_UPGRADE", TypePlayerSuperiorSkyblockIslandUpgrade.class);
		registerObjectType("PLAYER_SUPERIORSKYBLOCK_MISSION_COMPLETE", TypePlayerSuperiorSkyblockMissionComplete.class);
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PartyUtils.registerManager(new SuperiorSkyblock2PartyManager());
		return true;
	}

	@Override
	public void deactivate() {
		PartyUtils.unregisterManager(SuperiorSkyblock2PartyManager.class);
		super.deactivate();
	}

}
