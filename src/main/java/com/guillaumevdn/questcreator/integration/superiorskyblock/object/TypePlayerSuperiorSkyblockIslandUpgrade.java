package com.guillaumevdn.questcreator.integration.superiorskyblock.object;

import org.bukkit.entity.Player;

import com.bgsoftware.superiorskyblock.api.events.IslandUpgradeEvent;
import com.bgsoftware.superiorskyblock.api.upgrades.Upgrade;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.superiorskyblock.event.ElementSuperiorSkyblockUpgrade;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.QuestObjectEvent;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerSuperiorSkyblockIslandUpgrade extends QuestObjectTypeEventGoalCustom<IslandUpgradeEvent> {

	public static final QuestObjectEvent EVENT = EventRegistry.inst().register(IslandUpgradeEvent.class, "getPlayer", "asPlayer");

	public TypePlayerSuperiorSkyblockIslandUpgrade(String id) {
		super(id, CommonMats.DIRT, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES, EVENT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementSuperiorSkyblockUpgrade(object, "upgrade", Need.optional(), TextEditorQC.descriptionIntegrationSuperiorSkyblockUpgrade));
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, IslandUpgradeEvent event,
			Player eventPlayer) {
		Upgrade upgrade = object.directParseOrNull("upgrade", call);
		if (upgrade != null && !event.getUpgradeName().equals(upgrade.getName())) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected upgrade " + upgrade.getName() + " but found " + event.getUpgradeName());
			return false;
		}
		return true;
	}

}
