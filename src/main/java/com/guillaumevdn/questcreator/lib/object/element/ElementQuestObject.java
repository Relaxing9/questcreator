package com.guillaumevdn.questcreator.lib.object.element;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementChancePercentage;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementParticleScript;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.location.position.ElementPosition;
import com.guillaumevdn.gcore.lib.object.Optional;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.actor.ElementActorRestriction;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranchReferenceList;
import com.guillaumevdn.questcreator.lib.checkpoint.element.ElementCheckpoint;
import com.guillaumevdn.questcreator.lib.element.container.ElementJournalEntry;
import com.guillaumevdn.questcreator.lib.goto_.ElementGoto;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.time.ElementTimeLimitGoto;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestObject extends AbstractElementQuestObject {

	private final ElementModel parentModel = getSuperElementAsOrNull(ElementModel.class);

	// ----- display
	private final ElementString nameLong = addString("name_long", Need.optional(), TextEditorQC.descriptionQuestObjectNameLong);
	private final ElementString nameShort = addString("name_short", Need.optional(), TextEditorQC.descriptionQuestObjectNameShort);
	private final ElementString objectiveDetail = addString("objective_detail", Need.optional(), TextEditorQC.descriptionQuestObjectObjectiveDetail);
	private final ElementStringList objectiveDetailVerbose = addStringList("objective_detail_verbose", Need.optional(),
			TextEditorQC.descriptionQuestObjectObjectiveDetailVerbose);
	private final ElementBoolean forceDisplayDetail = addBoolean("force_display_detail", Need.optional(false),
			TextEditorQC.descriptionQuestObjectForceDisplayDetail);

	private final ElementNotifyQC startNotify = add(new ElementNotifyQC(this, "start_notify", Need.optional(), TextEditorQC.descriptionQuestObjectStartNotify));

	private final ElementNotifyQC completeNotify = add(
			new ElementNotifyQC(this, "complete_notify", Need.optional(), TextEditorQC.descriptionQuestObjectCompleteNotify));
	private final ElementParticleScript completeNotifyParticleScript = add(new ElementParticleScript(this, "complete_notify_particle_script", Need.optional(),
			TextEditorQC.descriptionQuestObjectCompleteNotifyParticleScript));
	private final ElementNotifyQC progressNotify = add(
			new ElementNotifyQC(this, "progress_notify", Need.optional(), TextEditorQC.descriptionQuestObjectUpdateNotify));

	private final ElementNotifyQC updateNotify = add(
			new ElementNotifyQC(this, "update_notify", Need.optional(), TextEditorQC.descriptionQuestObjectUpdateNotify));
	private final ElementParticleScript updateNotifyParticleScript = add(
			new ElementParticleScript(this, "update_notify_particle_script", Need.optional(), TextEditorQC.descriptionQuestObjectUpdateNotifyParticleScript));
	private final ElementPosition updateNotifyParticleScriptPosition = add(new ElementPosition(this, "update_notify_particle_script_position", Need.optional(),
			TextEditorQC.descriptionQuestObjectUpdateNotifyParticleScriptPosition));
	private final ElementDuration updateNotifyDelay = addDuration("update_notify_delay", Need.optional(), 30, TimeUnit.MINUTE,
			TextEditorQC.descriptionQuestObjectUpdateNotifyDelay);

	// ----- pre-object/checkpoint
	private final ElementDuration startDelay = addDuration("start_delay", Need.optional(), null, null, TextEditorQC.descriptionQuestObjectWaitTime);
	private final ElementTimeLimitGoto timeLimit = add(
			new ElementTimeLimitGoto(this, "time_limit", Need.optional(), TextEditorQC.descriptionQuestObjectTimeLimit));
	private final ElementChancePercentage executionChance = addChancePercentage("execution_chance", Need.optional(100d),
			TextEditorQC.descriptionQuestObjectExecutionChance);
	private final ElementGoto executionChanceFailGoto = add(
			new ElementGoto(this, "execution_chance_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectExecutionChanceFailGoto));
	private final ElementCheckpoint checkpoint = add(new ElementCheckpoint(this, "checkpoint", Need.optional(), TextEditorQC.descriptionQuestObjectCheckpoint));

	// ----- active object
	private final ElementBoolean hideChat = addBoolean("hide_chat", Need.optional(false), TextEditorQC.descriptionQuestObjectHideChat);
	private final ElementBoolean hidePlayers = addBoolean("hide_players", Need.optional(false), TextEditorQC.descriptionQuestObjectHidePlayers);
	private final ElementBoolean addToHistory = addBoolean("add_to_history", Need.optional(true), TextEditorQC.descriptionQuestObjectAddToHistory);
	private final ElementChancePercentage progressChance = addChancePercentage("progress_chance", Need.optional(100d),
			TextEditorQC.descriptionQuestObjectProgressChance);
	private final ElementGoto progressChanceFailGoto = add(
			new ElementGoto(this, "progress_chance_fail_goto", Need.optional(), TextEditorQC.descriptionQuestObjectProgressChanceFailGoto));
	private final ElementActorRestriction progressActorRestriction = add(
			new ElementActorRestriction(this, "progress_actor_restriction", Need.optional(), TextEditorQC.descriptionQuestObjectProgressActorRestriction));
	private final com.guillaumevdn.questcreator.integration.gps.object.ElementObjectGPS gps = !QuestCreator.inst().getIntegration("GPS").isActivated() ? null
			: add(new com.guillaumevdn.questcreator.integration.gps.object.ElementObjectGPS(this, "gps", Need.optional(),
					TextEditorQC.descriptionQuestObjectProgressActorRestriction));

	// ----- post
	private final ElementGoto goto_ = add(new ElementGoto(this, "goto", Need.optional(new Goto(GotoType.NONE)), TextEditorQC.descriptionQuestObjectGoto));
	// --> goto can be added even on global objects, to chain them (for some reason)
	private final ElementBranchReferenceList gotoStartBranches = parentModel == null ? null
			: add(new ElementBranchReferenceList(this, parentModel, "goto_start_branches", Need.optional(),
					TextEditorQC.descriptionQuestObjectGotoStartBranches));
	private final ElementBranchReferenceList gotoStartIndividualBranches = parentModel == null ? null
			: add(new ElementBranchReferenceList(this, parentModel, "goto_start_individual_branches", Need.optional(),
					TextEditorQC.descriptionQuestObjectGotoStartIndividualBranches));
	private final ElementBranchReferenceList gotoStopBranches = parentModel == null ? null
			: add(new ElementBranchReferenceList(this, parentModel, "goto_stop_branches", Need.optional(),
					TextEditorQC.descriptionQuestObjectGotoStopBranches));
	private final ElementJournalEntry completeJournalEntry = parentModel == null ? null
			: add(new ElementJournalEntry(this, "complete_journal_entry", Need.optional(), TextEditorQC.descriptionQuestObjectJournalEntry));

	public ElementQuestObject(Element parent, String id, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
	}

	// ----- get
	public final ElementString getObjectiveDetail() {
		return objectiveDetail;
	}

	public final ElementStringList getObjectiveDetailVerbose() {
		return objectiveDetailVerbose;
	}

	public ElementBoolean getForceDisplayDetail() {
		return forceDisplayDetail;
	}

	public final Optional<String> parseName(boolean canLong, Replacer replacer) {
		if (canLong) {
			return nameLong.parse(replacer).orElseOptional(nameShort.parse(replacer));
		}
		return nameShort.parse(replacer).orElseOptional(nameLong.parse(replacer)); // maybe we should not use the long name, but if it's the only thing we have,
																					// use it still
	}

	public final boolean hasName(boolean canLong) {
		return nameShort.readContains() || (canLong && nameLong.readContains());
	}

	@Override
	public final ElementNotifyQC getStartNotify() {
		return startNotify;
	}

	@Override
	public final ElementNotifyQC getCompleteNotify() {
		return completeNotify;
	}

	public final ElementParticleScript getCompleteNotifyParticleScript() {
		return completeNotifyParticleScript;
	}

	public final ElementNotifyQC getProgressNotify() {
		return progressNotify;
	}

	public final ElementNotifyQC getUpdateNotify() {
		return updateNotify;
	}

	public final ElementParticleScript getUpdateNotifyParticleScript() {
		return updateNotifyParticleScript;
	}

	public ElementPosition getUpdateNotifyParticleScriptPosition() {
		return updateNotifyParticleScriptPosition;
	}

	public final ElementDuration getUpdateNotifyDelay() {
		return updateNotifyDelay;
	}

	@Override
	public final ElementDuration getStartDelay() {
		return startDelay;
	}

	@Override
	public final ElementTimeLimitGoto getTimeLimit() {
		return timeLimit;
	}

	@Override
	public final ElementChancePercentage getExecutionChance() {
		return executionChance;
	}

	@Override
	public final ElementGoto getExecutionChanceFailGoto() {
		return executionChanceFailGoto;
	}

	@Override
	public final ElementCheckpoint getCheckpoint() {
		return checkpoint;
	}

	public final ElementBoolean getHideChat() {
		return hideChat;
	}

	public final ElementBoolean getHidePlayers() {
		return hidePlayers;
	}

	@Override
	public ElementBoolean getAddToHistory() {
		return addToHistory;
	}

	@Override
	public final ElementChancePercentage getProgressChance() {
		return progressChance;
	}

	@Override
	public final ElementGoto getProgressChanceFailGoto() {
		return progressChanceFailGoto;
	}

	public final ElementActorRestriction getProgressActorRestriction() {
		return progressActorRestriction;
	}

	public com.guillaumevdn.questcreator.integration.gps.object.ElementObjectGPS getGPS() {
		return gps;
	}

	@Override
	public final ElementGoto getGoto() {
		return goto_;
	}

	public final ElementBranchReferenceList getGotoStartBranches() {
		return gotoStartBranches;
	}

	public final ElementBranchReferenceList getGotoStartIndividualBranches() {
		return gotoStartIndividualBranches;
	}

	public final ElementBranchReferenceList getGotoStopBranches() {
		return gotoStopBranches;
	}

	public final ElementJournalEntry getCompleteJournalEntry() {
		return completeJournalEntry;
	}

	// ----- instant effects
	@Override
	protected void performInstantEffectsBefore(List<Player> players, Replacer replacer, AbstractElementModel model, AbstractQuest fromQuest,
			QuestEndType endType, ElementPool pool) {
		startNotify.sendAll(players, replacer);
	}

	@Override
	protected void performInstantEffectsAfter(List<Player> players, Replacer replacer, AbstractElementModel model, AbstractQuest fromQuest,
			QuestEndType endType, ElementPool pool) {
		completeNotify.sendAll(players, replacer);
	}

}
