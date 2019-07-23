package com.guillaumevdn.questcreator.integration.dungeonsxl;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;

import de.erethon.dungeonsxl.event.dgroup.DGroupStartFloorEvent;

public class ObjectPlayerDungeonsXLDungeonStart extends EventObject<DGroupStartFloorEvent> {

	// base
	private PPString dungeonName = addComponent(new PPString("dungeon_name", this, null, false, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_DUNGEONSXLDUNGEONNAMELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerDungeonsXLDungeonStart(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationDungeonsXL().OBJECT_PLAYER_DUNGEONSXL_DUNGEON_START, DGroupStartFloorEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getDungeonName() {
		return dungeonName;
	}

	public String getDungeonName(Player parser) {
		return dungeonName.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, DGroupStartFloorEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String dungeonName = getDungeonName(leader);
		if ((dungeonName != null ? dungeonName.equals(event.getGameWorld().getDungeon().getName()) : true)
				&& event.getGameWorld().getGame().getFloorCount() == 0// TODO : check, 0 or 1 ?
						&& checkAndTakeProgressConditions(quest)) {
			progress.alterCurrent(1d);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
