package com.guillaumevdn.questcreator.lib.reward;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.list.ListElement;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;

/**
 * @author GuillaumeVDN
 */
public class ElementRewardObjectList extends ListElement<ElementRewardObject> {

	private boolean allowStreak;

	public ElementRewardObjectList(Element parent, String id, boolean allowStreak, Need need, Text editorDescription) {
		super(true, parent, id, need, editorDescription);
		this.allowStreak = allowStreak;
	}

	// ----- element
	@Override
	protected ElementRewardObject createElement(String elementId) {
		return new ElementRewardObject(this, elementId, allowStreak, Need.optional(), null);
	}

	public List<ElementRewardObject> valuesForStreak(int streak, Replacer replacer) {
		return !allowStreak ? values()
				: values().stream().filter(reward -> streak >= reward.getMinStreak().parse(replacer).orElse(0)
						&& streak <= reward.getMaxStreak().parse(replacer).orElse(Integer.MAX_VALUE)).collect(Collectors.toList());
	}

	// ----- do
	public void give(Player player, Replacer replacer) {
		give(null, 0, player, replacer);
	}

	public void give(ElementPool pool, int poolStreak, Player player, Replacer replacer) {
		List<Player> list = CollectionUtils.asList(player);
		valuesForStreak(poolStreak, replacer).forEach(reward -> {
			reward.getObject().attemptToPerformInstantEffects(list, replacer, null, null, null, null, pool);
		});
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.BOOKSHELF;
	}

}
