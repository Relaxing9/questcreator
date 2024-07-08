package com.guillaumevdn.questcreator.lib.object.type.server.physical;

import java.util.List;

import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.entity.EntityUtils;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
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
public class TypeServerFireworksLaunch extends QuestObjectTypeTimerAction {

	public TypeServerFireworksLaunch(String id) {
		super(id, CommonMats.NETHER_STAR, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES, ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.addFireworkEffectList("effects", Need.required(), TextEditorQC.descriptionObjectTypeServerFireworksLaunchEffects);
		object.addInteger("count", Need.optional(1), 1, TextEditorQC.descriptionObjectTypeServerFireworksLaunchCount);
		object.addBoolean("damage", Need.optional(false), TextEditorQC.descriptionObjectTypeServerFireworksDamage);
	}

	// ----- call
	public final RWArrayList<Firework> damageFireworks = new RWArrayList<>(2);

	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer, List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.directParseAndIfPresentDo("effects", "count", "damage", replacer, (List<FireworkEffect> effects, Integer count, Boolean damage) -> {
					for (int i = 0; i < count; ++i) {
						Location loc = position.findRandom();
						Firework firework = (Firework) loc.getWorld().spawnEntity(loc, EntityUtils.ENTITY_TYPE_FIREWORK_ROCKET);
						FireworkMeta meta = firework.getFireworkMeta();
						meta.addEffects(effects);
						firework.setFireworkMeta(meta);

						if (damage) {
							damageFireworks.add(firework);
						}
					}
				});
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, can't find random");
			}
		});
	}

}
