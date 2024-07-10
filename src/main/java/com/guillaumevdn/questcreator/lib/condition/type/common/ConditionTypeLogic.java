package com.guillaumevdn.questcreator.lib.condition.type.common;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.logic.LogicUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeLogic extends ConditionType {

	public ConditionTypeLogic(String id) {
		super(id, CommonMats.COMMAND_BLOCK);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementString(condition, "logic", Need.required(), ConditionTypeLogic.buildLogicDescription()));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("logic", replacer, (String logic) -> {
			WorkerQC.inst().logSpam(fromQuest, null, player, () -> ">>>> expecting logic '" + logic + "'");
			return LogicUtils.match(logic, replacer.cloneReplacer().formatNumbers(false));
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

	// ----- static
	public static Text buildLogicDescription(String... placeholders) {
		if (placeholders == null || placeholders.length == 0) {
			return TextEditorQC.descriptionConditionGenericLogicLogicPlaceholder;
		}
		List<String> lines = TextEditorQC.descriptionConditionGenericLogicLogicPlaceholder.parseLines();
		lines.addAll(TextEditorQC.descriptionConditionGenericLogicLogicPlaceholder
				.replace("{placeholders}", () -> StringUtils.toTextString(", ", (Object[]) placeholders)).parseLines());
		return new TextElement(lines);
	}

}
