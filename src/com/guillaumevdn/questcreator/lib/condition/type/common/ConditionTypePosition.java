package com.guillaumevdn.questcreator.lib.condition.type.common;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypePosition extends ConditionType {

	public ConditionTypePosition(String id) {
		super(id, CommonMats.MINECART);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addPosition("position", Need.required(), TextEditorQC.descriptionConditionPositionPosition);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("position", replacer, (Position position) -> position.match(player)).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
