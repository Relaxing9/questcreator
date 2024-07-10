package com.guillaumevdn.questcreator.lib.object.type;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementType;
import com.guillaumevdn.gcore.lib.location.position.ElementPosition;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.location.position.PositionNeed;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.integration.gps.object.GPSMode;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.object.AllowDynamicProgression;
import com.guillaumevdn.questcreator.lib.object.AllowItemsNeeded;
import com.guillaumevdn.questcreator.lib.object.AllowProgressConditions;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.object.element.ElementDynamicProgressionList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCall;
import com.guillaumevdn.questcreator.lib.quest.call.QuestCallResultObject;

/**
 * @author GuillaumeVDN
 */
public abstract class QuestObjectType extends TypableElementType<AbstractElementQuestObject> {

	private final PositionNeed positionNeed;
	private final boolean allowDynamicProgression;
	private final boolean allowItemsNeeded;
	private final boolean allowProgressConditions;

	public QuestObjectType(String id, Mat icon, PositionNeed positionNeed, AllowDynamicProgression allowDynamicProgression, AllowItemsNeeded allowItemsNeeded,
			AllowProgressConditions allowProgressConditions) {
		super(id, icon);
		this.positionNeed = positionNeed;
		this.allowDynamicProgression = allowDynamicProgression.equals(AllowDynamicProgression.YES);
		this.allowItemsNeeded = allowItemsNeeded.equals(AllowItemsNeeded.YES);
		this.allowProgressConditions = allowProgressConditions.equals(AllowProgressConditions.YES);
	}

	// ----- get
	public final PositionNeed getPositionNeed() {
		return positionNeed;
	}

	public final boolean allowDynamicProgression() {
		return allowDynamicProgression;
	}

	public final boolean allowItemsNeeded() {
		return allowItemsNeeded;
	}

	public final boolean allowProgressConditions() {
		return allowProgressConditions;
	}

	@Nullable
	public final QuestObjectTypeTimer asTimer() {
		return ObjectUtils.castOrNull(this, QuestObjectTypeTimer.class);
	}

	@Nullable
	public final QuestObjectTypeEvent asEvent() {
		return ObjectUtils.castOrNull(this, QuestObjectTypeEvent.class);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(AbstractElementQuestObject object) {
		if (!getPositionNeed().equals(PositionNeed.FORBIDDEN)) {
			object.addPosition("position", getPositionNeed().equals(PositionNeed.REQUIRED) ? Need.required() : Need.optional(),
					TextEditorQC.descriptionQuestObjectPosition);
			onFilledPosition(object);
			object.add(new ElementGoto(object, "position_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectPositionFailGoto));
		}
		if (allowDynamicProgression()) {
			object.add(new ElementDynamicProgressionList(object, "dynamic_progression", Need.optional(),
					TextEditorQC.descriptionQuestObjectItemsDynamicProgression));
		}
		if (allowItemsNeeded()) {
			object.addItemsNeeded("items_needed", Need.optional(), TextEditorQC.descriptionQuestObjectItemsNeeded);
			object.add(new ElementGoto(object, "items_needed_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectItemsNeededFailGoto));
		}
		if (allowProgressConditions()) {
			object.add(new ElementConditions(object, "progress_conditions", Need.optional(), TextEditorQC.descriptionQuestObjectProgressConditions));
			object.add(
					new ElementGoto(object, "progress_conditions_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectProgressConditionsFailGoto));
		}
		object.add(new ElementGoto(object, "no_match_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectNoMatchFailGoto));
	}

	protected void onFilledPosition(AbstractElementQuestObject object) {
	}

	// ----- call
	public abstract Pair<QuestCallResultObject, Goto> call(AbstractElementQuestObject object, QuestCall call);

	public abstract ObjectProgression buildGoals(AbstractElementQuestObject object, AbstractQuest quest);

	// ----- misc
	public boolean isNoDetail(Branch branch, AbstractElementQuestObject object, Replacer replacer) {
		ObjectProgression prog = branch.getObjectProgression(object.getId());
		if (prog == null || prog.getGoalTotal() == 1d) {
			ElementQuestObject obj = ObjectUtils.castOrNull(object, ElementQuestObject.class);
			if (obj == null || !obj.getForceDisplayDetail().parse(replacer).orElse(false)) {
				return true;
			}
		}
		return false;
	}

	public final boolean hasGPSCompass(ElementQuestObject object, Replacer replacer) {
		com.guillaumevdn.questcreator.integration.gps.object.ElementObjectGPS gps = object.getGPS();
		if (gps == null || !gps.getEnabled().parse(replacer).orElse(true)) {
			return false;
		}
		if (gps.getCustomPoint().parse(replacer).orNull() != null) {
			return true;
		}
		ElementPosition position = object.getElementAs("position");
		return position != null && position.parse(replacer).orNull() != null;
	}

	public final GPSMode getGPSMode(ElementQuestObject object, Replacer replacer) {
		com.guillaumevdn.questcreator.integration.gps.object.ElementObjectGPS gps = object.getGPS();
		return gps == null ? GPSMode.GPS : gps.getMode().parse(replacer).orElse(GPSMode.GPS);
	}

	public final Map<Player, Location> findGPSCompassLocations(ElementQuestObject object, List<Player> players, Replacer replacer) {
		Map<Player, Location> result = new HashMap<>();
		Position position = object.getElementAs("position", ElementPosition.class).parse(replacer).orNull();
		players.forEach(player -> {
			Location loc = position.findGPSFor(player);
			if (loc == null)
				loc = findGPSCompassLocationIfNoPosition(object, player, replacer);
			if (loc != null) {
				result.put(player, loc);
			}
		});
		return result;
	}

	protected Location findGPSCompassLocationIfNoPosition(ElementQuestObject object, Player player, Replacer replacer) {
		return null;
	}

	public String getCompletionExtra(ElementQuestObject object, QuestCall call) {
		return null;
	}

}
