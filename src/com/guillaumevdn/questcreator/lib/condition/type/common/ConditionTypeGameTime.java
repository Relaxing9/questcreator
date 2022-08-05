package com.guillaumevdn.questcreator.lib.condition.type.common;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeGameTime extends ConditionType {

	public ConditionTypeGameTime(String id) {
		super(id, CommonMats.CLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addInteger("start_ticks", Need.required(), 0, 23999, TextEditorQC.descriptionConditionGameTimeStartTicks);
		condition.addInteger("end_ticks", Need.required(), 0, 23999, TextEditorQC.descriptionConditionGameTimeEndTicks);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("start_ticks", "end_ticks", replacer, (Integer startTicks, Integer endTicks) -> {
			int now = (int) player.getWorld().getTime(); // 0 to 24000
			WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expected time between " + startTicks + " and " + endTicks + " but found " + now);
			return endTicks < startTicks ? now >= startTicks || now <= endTicks : now >= startTicks && now <= endTicks;
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
