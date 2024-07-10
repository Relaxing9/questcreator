package com.guillaumevdn.questcreator.lib.object.type.server.physical;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ProgressionThread;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypeTimerAction;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

/**
 * @author GuillaumeVDN
 */
public class TypeServerPlayerEffectsGive extends QuestObjectTypeTimerAction {

	public TypeServerPlayerEffectsGive(String id) {
		super(id, CommonMats.POTION, PositionNeed.FORBIDDEN, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addPotionEffectList("effects", Need.required(), TextEditorQC.descriptionObjectTypeServerPlayerEffectsGiveEffects);
		object.addInteger("count", Need.optional(), TextEditorQC.descriptionObjectTypeServerPlayerEffectsGiveCount);
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("effects", replacer, (List<PotionEffect> effects) -> {
			Integer count = object.directParseOrElse("count", replacer, null);
			if (count == null || count == effects.size()) {
				players.forEach(player -> effects.forEach(effect -> player.addPotionEffect(effect)));
			} else if (count != null && count < effects.size()) {
				players.forEach(player -> {
					List<PotionEffect> plItems = CollectionUtils.asList(effects);
					int c = count + 1;
					while (!plItems.isEmpty() && --c > 0) {
						player.addPotionEffect(plItems.remove(NumberUtils.random(0, plItems.size() - 1)));
					}
				});
			} else if (count != null && count < effects.size()) {
				players.forEach(player -> {
					int c = count + 1;
					while (--c > 0) {
						player.addPotionEffect(CollectionUtils.random(effects));
					}
				});
			}
		});
	}

}
