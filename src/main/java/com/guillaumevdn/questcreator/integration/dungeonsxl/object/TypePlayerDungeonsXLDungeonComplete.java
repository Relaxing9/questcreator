package com.guillaumevdn.questcreator.integration.dungeonsxl.object;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.dungeonsxl.element.ElementDungeonsXLDungeon;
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

import de.erethon.dungeonsxl.api.dungeon.Dungeon;
import de.erethon.dungeonsxl.api.event.group.GroupFinishDungeonEvent;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerDungeonsXLDungeonComplete extends QuestObjectTypeEventGoalCustom<GroupFinishDungeonEvent> {

	public static final QuestObjectEvent<GroupFinishDungeonEvent> EVENT = EventRegistry.inst().register(GroupFinishDungeonEvent.class);

	static {
		EVENT.setPreProcessor((event, player) -> { // player is null here
			for (AbstractQuest quest : WorkerQC.inst().copyQuestsToProcess(event, event.getGroup().getMembers().getOnlinePlayers())) {
				QuestUtilsProgress.progressAttemptQuest(quest, EVENT, event, quest.getOnlineLeader());
			}
			return false; // don't progress quests automatically
		});
	}

	public TypePlayerDungeonsXLDungeonComplete(String id) {
		super(id, CommonMats.DIAMOND_SWORD, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementDungeonsXLDungeon(object, "dungeon", Need.optional(), TextEditorQC.descriptionIntegrationDungeonsXLDungeon));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, GroupFinishDungeonEvent event,
			Player eventPlayer) {
		Dungeon dungeon = object.directParseOrNull("dungeon", call);
		if (dungeon != null && !event.getGroup().getDungeon().getName().equalsIgnoreCase(dungeon.getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected dungeon " + dungeon.getName() + " but found " + event.getGroup().getDungeon().getName());
			return false;
		}
		return true;
	}

}
