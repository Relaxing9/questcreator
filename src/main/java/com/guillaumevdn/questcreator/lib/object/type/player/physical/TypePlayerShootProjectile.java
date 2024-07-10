package com.guillaumevdn.questcreator.lib.object.type.player.physical;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.ProjectileHitEvent;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.entity.ProjectileType;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeEventGoalCustom;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallBranchProgress;

/**
 * @author GuillaumeVDN
 */
public class TypePlayerShootProjectile extends QuestObjectTypeEventGoalCustom<ProjectileHitEvent> {

	public TypePlayerShootProjectile(String id) {
		super(id, CommonMats.ARROW, PositionNeed.OPTIONAL, AllowDynamicProgression.YES, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				EventRegistry.inst().PROJECTILE_HIT);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addProjectileTypeList("projectile_types", Need.optional(), TextEditorQC.descriptionObjectTypePlayerShootProjectileProjectileType);
	}

	// ----- call
	@Override
	protected boolean match(AbstractElementQuestObject object, QuestCallBranchProgress call, ObjectProgression progression, ProjectileHitEvent event,
			Player eventPlayer) {
		List<ProjectileType> projectileTypes = object.directParseOrNull("projectile_types", call);
		if (projectileTypes != null && !projectileTypes.contains(ProjectileType.fromProjectile(event.getEntity()))) {
			WorkerQC.inst().logSpam(call.getQuest(), event, eventPlayer,
					() -> ">>>> expected one of projectile type " + projectileTypes + " but found " + ProjectileType.fromProjectile(event.getEntity()));
			return false;
		}
		return true;
	}

	@Override
	protected Location findLocationToMatch(AbstractElementQuestObject object, QuestCallBranchProgress call, ProjectileHitEvent event, Player eventPlayer) {
		return event.getEntity().getLocation();
	}

}
