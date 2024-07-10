package com.guillaumevdn.questcreator.lib.condition.type.common;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypePermissionOnline extends ConditionType {

	public ConditionTypePermissionOnline(String id) {
		super(id, CommonMats.IRON_DOOR);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addPermission("permission", Need.required(), TextEditorQC.descriptionConditionPermissionPermission);
		condition.addInteger("goal", Need.optional(1), 1, TextEditorQC.descriptionConditionPermissionOnlineGoal);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("permission", "goal", replacer, (Permission permission, Integer goal) -> {
			int remaining = goal;
			for (Player pl : PlayerUtils.getOnline()) {
				if (permission.has(pl) && --remaining <= 0) {
					break;
				}
			}
			int remainingF = remaining;
			WorkerQC.inst().logSpam(fromQuest, null, player,
					() -> ">>>> expecting at least " + goal + " players with permission " + permission.getName() + ", " + remainingF + " remaining");
			return remaining <= 0;
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
