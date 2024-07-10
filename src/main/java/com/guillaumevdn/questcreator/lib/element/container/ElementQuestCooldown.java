package com.guillaumevdn.questcreator.lib.element.container;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.actor.ElementActorRestriction;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.element.ElementQuestEndTypeList;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestCooldown extends ContainerElement {

	private ElementDuration duration = addDuration("duration", Need.required(), null, null, TextEditorQC.descriptionQuestCooldownDuration);
	private ElementQuestEndTypeList endTypes = add(new ElementQuestEndTypeList(this, "end_types", Need.optional(CollectionUtils.asList(QuestEndType.SUCCESS)),
			TextEditorQC.descriptionQuestCooldownEndTypes));
	private ElementActorRestriction applyActorRestriction = add(
			new ElementActorRestriction(this, "apply_actor_restriction", Need.optional(), TextEditorQC.descriptionQuestCooldownApplyActorRestriction));

	public ElementQuestCooldown(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementDuration getDuration() {
		return duration;
	}

	public ElementQuestEndTypeList getEndTypes() {
		return endTypes;
	}

	public ElementActorRestriction getApplyActorRestriction() {
		return applyActorRestriction;
	}

	// ----- do
	public Long mustWaitUntil(ElementModel model, UserQC user, Replacer replacer) {
		if (!readContains()) {
			return null;
		}
		long millis = getDuration().parse(replacer).orElse(0L);
		if (millis > 0L) {
			List<QuestEndType> endTypes = getEndTypes().parse(replacer).orElse(CollectionUtils.asList(QuestEndType.values()));
			ActorRestriction actorRestriction = getApplyActorRestriction().parse(replacer).orNull();
			QuestHistoryElement element = user.getQuestHistory().getLatestElement(model.getId(), endTypes, millis);
			if (element != null && (actorRestriction == null || actorRestriction.match(user.getUniqueId(), element))) {
				return element.getEnded() + millis;
			}
		}
		return null;
	}

	public Pair<Player, Long> mustWaitUntil(ElementModel model, List<Player> players, Replacer replacer) {
		if (!readContains()) {
			return null;
		}
		long millis = getDuration().parse(replacer).orElse(0L);
		if (millis > 0L) {
			List<QuestEndType> endTypes = getEndTypes().parse(replacer).orElse(CollectionUtils.asList(QuestEndType.values()));
			ActorRestriction actorRestriction = getApplyActorRestriction().parse(replacer).orNull();
			for (Player player : players) {
				QuestHistoryElement element = UserQC.cachedOrNull(player).getQuestHistory().getLatestElement(model.getId(), endTypes, millis);
				if (element != null && (actorRestriction == null || actorRestriction.match(player.getUniqueId(), element))) {
					return Pair.of(player, element.getEnded() + millis);
				}
			}
		}
		return null;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CLOCK;
	}

	@Override
	public List<String> editorCurrentValue() {
		if (!duration.parseGeneric().isPresent()) {
			return null;
		}
		List<String> desc = duration.editorCurrentValue();
		endTypes.parseGeneric().ifPresentDo(endTypes -> desc.add("only give on " + StringUtils.toTextString(", ", endTypes)));
		applyActorRestriction.parseGeneric()
				.ifPresentDo(restriction -> desc.add("only give to : " + restriction.getType() + " " + StringUtils.toTextString(", ", restriction)));
		return desc.isEmpty() ? null : desc;
	}

}
