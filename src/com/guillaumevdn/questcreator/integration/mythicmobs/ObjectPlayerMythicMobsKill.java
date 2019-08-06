package com.guillaumevdn.questcreator.integration.mythicmobs;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

public class ObjectPlayerMythicMobsKill extends EventObject<MythicMobDeathEvent> {

	// base
	private PPString mobId = addComponent(new PPString("mob_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_MOB, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE.getLines()));
	private PPEnum<IdentificationMethod> mobIdMethod = addComponent(new PPEnum<IdentificationMethod>("mob_id_method", this, null, IdentificationMethod.class, "mob identification method", true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMythicMobsKill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_PLAYER_MYTHICMOBS_KILL, MythicMobDeathEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getMobId() {
		return mobId;
	}

	public String getMobId(Player parser) {
		return mobId.getParsedValue(parser);
	}

	public PPEnum<IdentificationMethod> getMobIdMethod() {
		return mobIdMethod;
	}

	public IdentificationMethod getMobIdMethod(Player parser) {
		return mobIdMethod.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, MythicMobDeathEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String mobId = getMobId(leader);
		IdentificationMethod mobIdMethod = getMobIdMethod(leader);
		Bukkit.getLogger().info("[QCDBG] Mob id " + mobId + ", method " + mobIdMethod + " ; internal name " + event.getMob().getType().getInternalName() + ", name " + event.getMob().getType().getDisplayName() + ", faction " + event.getMob().getType().getFaction());
		Bukkit.getLogger().info("[QCDBG] - id " + (mobId == null ? true : (mobIdMethod == null ? false : ((mobIdMethod.equals(IdentificationMethod.BY_FACTION) ?
				Utils.equals(event.getMob().getFaction(), mobId)
				: Utils.equals(event.getMob().getType().getInternalName(), mobId))))));
		Bukkit.getLogger().info("[QCDBG] - loc " + getLocation().isValid(player, leader));
		Bukkit.getLogger().info("[QCDBG] - conds " + checkAndTakeProgressConditions(quest));
		if ((mobId == null ? true : (mobIdMethod == null ? false : ((mobIdMethod.equals(IdentificationMethod.BY_FACTION) ?
				Utils.equals(event.getMob().getFaction(), mobId)
				: Utils.equals(event.getMob().getType().getInternalName(), mobId)))))
				&& getLocation().isValid(player, leader)
				&& checkAndTakeProgressConditions(quest)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

	// identification method
	public static enum IdentificationMethod {
		BY_NAME, BY_FACTION;
	}

}
