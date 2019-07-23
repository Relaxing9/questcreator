package com.guillaumevdn.questcreator.integration.worldedit;

import java.io.File;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.TimerObject;

public class ObjectServerWorldEditSchematicPaste extends TimerObject {

	// base
	private PPString schematicFile = addComponent(new PPString("schematic_file", this, null, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE.getLines()));

	public ObjectServerWorldEditSchematicPaste(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationWorldEdit().OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSchematicFile() {
		return schematicFile;
	}

	public String getSchematicFile(Player parser) {
		return schematicFile.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// unknown file
		Player leader = quest.getLeader().toPlayer();
		File schematicFile = new File(QuestCreator.inst().getDataFolder().getParent() + "/WorldEdit/schematics/" + getSchematicFile(leader));
		if (!schematicFile.exists()) {
			logError("schematic file " + schematicFile.getPath() + " doesn't exist");
			return CallResult.NONE;
		}
		// progress conditions
		if (!checkAndTakeProgressConditions(quest)) {
			return CallResult.NONE;
		}
		// progress
		// copy
		try {
			Location loc = getLocation().getBase(leader);
			QuestCreator.inst().getIntegrationWorldEdit().getUtils().pasteSchematic(loc, schematicFile);
		} catch (Throwable exception) {
			exception.printStackTrace();
			logError("could not load schematic from file " + schematicFile.getPath() + " (see above)");
			return CallResult.NONE;
		}
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// type
	public static enum ExecutionType {
		AS_PLAYER,
		AS_SERVER;
	}

}
