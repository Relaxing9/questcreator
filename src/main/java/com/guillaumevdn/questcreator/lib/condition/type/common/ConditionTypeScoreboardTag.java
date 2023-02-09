package com.guillaumevdn.questcreator.lib.condition.type.common;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeScoreboardTag extends ConditionType {

	public ConditionTypeScoreboardTag(String id) {
		super(id, CommonMats.REPEATER);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.addString("tag_name", Need.required(), TextEditorQC.descriptionConditionScoreboardTagTagName);
		condition.addBoolean("must_have", Need.optional(true), TextEditorQC.descriptionConditionScoreboardTagMustHave);
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("tag_name", "must_have", replacer, (String tagName, Boolean must_have) -> {
			if (must_have) {
				return player.getScoreboardTags() != null && CollectionUtils.containsIgnoreCase(player.getScoreboardTags(), tagName);
			} else {
				return player.getScoreboardTags() == null || !CollectionUtils.containsIgnoreCase(player.getScoreboardTags(), tagName);
			}
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseOrElse("must_have", replacer, true);
	}

	@Override
	protected void doTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		condition.directParseAndIfPresentDo("tag_name", replacer, (String tagName) -> {
			player.removeScoreboardTag(tagName);
		});
	}

}
