package com.guillaumevdn.questcreator.integration.holographicdisplays.object;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementHolographicDisplaysHologram;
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
public class TypeServerHolographicDisplaysCreateHologram extends QuestObjectTypeTimerAction {

	public TypeServerHolographicDisplaysCreateHologram(String id) {
		super(id, CommonMats.PAPER, PositionNeed.REQUIRED, AllowDynamicProgression.NO, AllowItemsNeeded.YES, AllowProgressConditions.YES,
				ProgressionThread.SYNC);
	}

	// ----- elements
	@Override
	protected void doFillSettingsElements(AbstractElementQuestObject object) {
		super.doFillSettingsElements(object);
		object.add(new ElementHolographicDisplaysHologram(object, "hologram", Need.required(), true, TextEditorQC.descriptionIntegrationHolographicHologram));
	}

	// ----- call
	@Override
	public void performInstantEffects(AbstractElementQuestObject object, AbstractElementModel model, AbstractQuest fromQuest, Replacer replacer,
			List<Player> players) {
		object.directParseAndIfPresentDo("position", replacer, (Position position) -> {
			if (position.canFindRandom()) {
				object.getElementAs("hologram", ElementHolographicDisplaysHologram.class).create(position.findRandom(), players, replacer, null);
			} else {
				WorkerQC.inst().logSpam(fromQuest, null, null, () -> ">>>> invalid position, can't find random");
			}
		});
	}

}
