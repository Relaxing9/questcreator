package com.guillaumevdn.questcreator.integration.tokenenchant.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.condition.type.common.ConditionTypeLogic;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.vk2gpz.tokenenchant.api.TokenEnchantAPI;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeTokenEnchantLogic extends ConditionType {

	public ConditionTypeTokenEnchantLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription("{tokens}")));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			WorkerQC.inst().logSpam(fromQuest, null, player,
					() -> ">>>> expecting logic '" + logic + "', tokens are " + TokenEnchantAPI.getInstance().getTokensInString(player));
			return LogicUtils.match(logic,
					replacer.cloneReplacer().formatNumbers(false).with("{tokens}", () -> TokenEnchantAPI.getInstance().getTokens(player))); // placeholder
																																			// containers uses
																																			// the replacer's
																																			// settings, so use
																																			// replacer
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
