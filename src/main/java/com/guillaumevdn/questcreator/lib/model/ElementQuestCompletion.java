package com.guillaumevdn.questcreator.lib.model;

import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.actor.ActorRestrictionType;
import com.guillaumevdn.questcreator.lib.actor.ElementActorRestriction;
import com.guillaumevdn.questcreator.lib.element.map.ElementQuestEndTypeNotifyMap;
import com.guillaumevdn.questcreator.lib.quest.QuestUserRole;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestCompletion extends ContainerElement {

	private ElementInteger maxCompletions = addInteger("max_completions", Need.optional(1), -1, TextEditorQC.descriptionQuestCompletionMaxCompletions);
	private ElementActorRestriction applyActorRestriction = add(new ElementActorRestriction(this, "apply_actor_restriction",
			Need.optional(new ActorRestriction(ActorRestrictionType.ROLE, CollectionUtils.asList(QuestUserRole.LEADER.name()))),
			TextEditorQC.descriptionQuestCompletionApplyActorRestriction));
	private ElementQuestEndTypeNotifyMap notify = add(
			new ElementQuestEndTypeNotifyMap(this, "notify", Need.optional(), TextEditorQC.descriptionQuestCompletionNotify));
	private ElementQuestEndTypeNotifyMap notifyCoop = add(
			new ElementQuestEndTypeNotifyMap(this, "notify_coop", Need.optional(), TextEditorQC.descriptionQuestCompletionNotifyCoop));

	public ElementQuestCompletion(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public ElementInteger getMaxCompletions() {
		return maxCompletions;
	}

	public ElementActorRestriction getApplyActorRestriction() {
		return applyActorRestriction;
	}

	public ElementQuestEndTypeNotifyMap getNotify() {
		return notify;
	}

	public ElementQuestEndTypeNotifyMap getNotifyCoop() {
		return notifyCoop;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CLOCK;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = new ArrayList<>();
		desc.add("max completions : " + maxCompletions.parseGeneric().orElse(1));
		applyActorRestriction.parseGeneric().ifPresentDo(restriction -> {
			desc.add("only apply for : " + restriction.getType() + " " + StringUtils.toTextString(", ", restriction.getArguments()));
		});
		return desc.isEmpty() ? null : desc;
	}

}
