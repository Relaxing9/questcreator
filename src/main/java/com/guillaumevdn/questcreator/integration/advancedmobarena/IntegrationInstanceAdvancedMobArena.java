package com.guillaumevdn.questcreator.integration.advancedmobarena;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.advancedmobarena.object.TypePlayerAdvancedMobArenaArenaComplete;
import com.guillaumevdn.questcreator.integration.advancedmobarena.object.TypePlayerAdvancedMobArenaArenaStart;
import com.guillaumevdn.questcreator.integration.advancedmobarena.object.TypePlayerAdvancedMobArenaWaveComplete;
import com.guillaumevdn.questcreator.integration.advancedmobarena.object.TypePlayerAdvancedMobArenaWaveStart;

import su.nightexpress.ama.AMA;
import su.nightexpress.ama.api.arena.IArena;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceAdvancedMobArena extends IntegrationInstanceQC {

    public IntegrationInstanceAdvancedMobArena(Integration integration) {
        super(integration);

        final AMA ama = PluginUtils.getPluginC("AdvancedMobArena");
        registerSerializer(IArena.class, a -> a.getId(), string -> ama.getArenaManager().getArenaById(string));

        registerObjectType("PLAYER_ADVANCEDMOBARENA_ARENA_START", TypePlayerAdvancedMobArenaArenaStart.class);
        registerObjectType("PLAYER_ADVANCEDMOBARENA_ARENA_COMPLETE", TypePlayerAdvancedMobArenaArenaComplete.class);
        registerObjectType("PLAYER_ADVANCEDMOBARENA_WAVE_START", TypePlayerAdvancedMobArenaWaveStart.class);
        registerObjectType("PLAYER_ADVANCEDMOBARENA_WAVE_COMPLETE", TypePlayerAdvancedMobArenaWaveComplete.class);
    }

}
