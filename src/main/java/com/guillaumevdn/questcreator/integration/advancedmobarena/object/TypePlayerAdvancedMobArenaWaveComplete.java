package com.guillaumevdn.questcreator.integration.advancedmobarena.object;

import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.advancedmobarena.element.ElementAdvancedMobArenaArena;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsProgress;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

import su.nightexpress.ama.api.arena.event.ArenaWaveCompleteEvent;
import su.nightexpress.ama.arena.Arena;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerAdvancedMobArenaWaveComplete extends QuestObjectTypeEventGoalCustom<ArenaWaveCompleteEvent> {

    public static final QuestObjectEvent<ArenaWaveCompleteEvent> EVENT = EventRegistry.inst().register(ArenaWaveCompleteEvent.class);

    static {
        EVENT.setPreProcessor((event, __) -> { // player is null here
            for (AbstractQuest quest : WorkerQC.inst().copyQuestsToProcess(event,
                    event.getArena().getPlayers().stream().map(pl -> pl.getPlayer()).collect(Collectors.toList()))) {
                QuestUtilsProgress.progressAttemptQuest(quest, EVENT, event, quest.getOnlineLeader());
            }
            return false; // don't progress quests automatically
        });
    }

    public TypePlayerAdvancedMobArenaWaveComplete(String id) {
        super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
    }

    // ----- elements
    @Override
    protected void doFillSettingsElements(AbstractElementQuestObject object) {
        super.doFillSettingsElements(object);
        object.add(new ElementAdvancedMobArenaArena(object, "arena", Need.optional(), TextEditorQC.descriptionIntegrationAdvancedMobArenaArena));
        object.addInteger("wave_number", Need.optional(), 1, TextEditorQC.descriptionIntegrationAdvancedMobArenaWaveNumber);
    }

    // ----- call
    @Override
    protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, ArenaWaveCompleteEvent event,
            Player eventPlayer) {
        Arena arena = object.directParseOrNull("arena", call);
        if (arena != null && !event.getArena().getId().equals(arena.getId())) {
            WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
                    () -> ">>>> expected arena " + arena.getId() + " but found " + event.getArena().getId());
            return false;
        }
        Integer waveNumber = object.directParseOrNull("wave_number", call);
        if (waveNumber != null && waveNumber != event.getArena().getWaveNumber()) {
            WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
                    () -> ">>>> expected wave number " + waveNumber + " but found " + event.getArena().getWaveNumber());
            return false;
        }
        return true;
    }

}
