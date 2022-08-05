package com.guillaumevdn.questcreator.lib.condition;

import javax.annotation.Nonnull;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public abstract class ConditionType extends TypableElementType<ElementCondition> {

	public ConditionType(String id, Mat icon) {
		super(id, icon);
	}

	// ----- match
	public abstract boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, @Nonnull Replacer replacer);

	// ----- take
	public abstract boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, @Nonnull Replacer replacer);

	public void takeIfSupported(ElementCondition condition, Player player, AbstractQuest fromQuest, @Nonnull Replacer replacer) {
		if (supportsTake(condition, player, fromQuest, replacer)) {
			doTake(condition, player, fromQuest, replacer);
		}
	}

	protected void doTake(ElementCondition condition, Player player, AbstractQuest fromQuest, @Nonnull Replacer replacer) {
		throw new UnsupportedOperationException("can't take condition type " + getId());
	}

}
