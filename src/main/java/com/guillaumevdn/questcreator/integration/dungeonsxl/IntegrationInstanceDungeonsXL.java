package com.guillaumevdn.questcreator.integration.dungeonsxl;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.string.placeholder.PlaceholderReplacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.dungeonsxl.object.TypePlayerDungeonsXLDungeonComplete;
import com.guillaumevdn.questcreator.integration.dungeonsxl.object.TypePlayerDungeonsXLDungeonStart;
import com.guillaumevdn.questcreator.integration.dungeonsxl.object.TypePlayerDungeonsXLFloorComplete;
import com.guillaumevdn.questcreator.integration.dungeonsxl.object.TypePlayerDungeonsXLFloorStart;

import de.erethon.dungeonsxl.DungeonsXL;
import de.erethon.dungeonsxl.api.dungeon.Dungeon;
import de.erethon.dungeonsxl.api.player.PlayerGroup;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceDungeonsXL extends IntegrationInstanceQC {

	public IntegrationInstanceDungeonsXL(Integration integration) {
		super(integration);
		// serializer
		registerSerializer(Dungeon.class, Dungeon::getName,
				string -> DungeonsXL.getInstance().getDungeonRegistry().getFirstIf(dungeon -> dungeon.getName().equalsIgnoreCase(string)));
		// objects
		registerObjectType("PLAYER_DUNGEONSXL_DUNGEON_START", TypePlayerDungeonsXLDungeonStart.class);
		registerObjectType("PLAYER_DUNGEONSXL_DUNGEON_COMPLETE", TypePlayerDungeonsXLDungeonComplete.class);
		registerObjectType("PLAYER_DUNGEONSXL_FLOOR_START", TypePlayerDungeonsXLFloorStart.class);
		registerObjectType("PLAYER_DUNGEONSXL_FLOOR_COMPLETE", TypePlayerDungeonsXLFloorComplete.class);
	}

	// ----- action
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		PlaceholderReplacer.register(
				new PlaceholderReplacer("{dungeonsxl_dungeon}", 1, true, CollectionUtils.asList("§7Current DungeonsXL name"), (placeholderContent, player) -> {
					if (placeholderContent.equalsIgnoreCase("dungeonsxl_dungeon")) {
						PlayerGroup group = DungeonsXL.getInstance().getPlayerGroup(player);
						return group == null ? ConfigQC.unknownGlobalVariableResult : group.getDungeon().getName();
					}
					return null;
				}));
		return true;
	}

	@Override
	public void deactivate() {
		super.deactivate();
		PlaceholderReplacer.unregister("dungeonsxl_dungeon");
	}

}
