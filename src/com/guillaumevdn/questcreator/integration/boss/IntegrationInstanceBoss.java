package com.guillaumevdn.questcreator.integration.boss;

import org.mineacademy.boss.api.BossAPI;
import org.mineacademy.boss.model.Boss;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.boss.object.TypePlayerBossKill;
import com.guillaumevdn.questcreator.integration.boss.object.TypeServerBossSpawn;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceBoss extends IntegrationInstanceQC {

	public IntegrationInstanceBoss(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(Boss.class, Boss::getName, string -> BossAPI.getBoss(string));
		// objects
		registerObjectType("PLAYER_BOSS_KILL", TypePlayerBossKill.class);
		registerObjectType("SERVER_BOSS_SPAWN", TypeServerBossSpawn.class);
	}

}
