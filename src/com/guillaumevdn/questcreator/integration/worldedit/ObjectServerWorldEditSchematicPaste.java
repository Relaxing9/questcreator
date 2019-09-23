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
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerWorldEditSchematicPaste extends TimerObject {

	// base
	private PPString schematicFile = addComponent(new PPString("schematic_file", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE.getLines()));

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
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// unknown file
		Player leader = quest.getLeader().toPlayer();
		File schematicFile = new File(QuestCreator.inst().getDataFolder().getParent() + "/WorldEdit/schematics/" + getSchematicFile(leader));
		if (!schematicFile.exists()) {
			logError("schematic file " + schematicFile.getPath() + " doesn't exist");
			return BranchProgressAttemptResult.NONE;
		}
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// copy
		try {
			Location loc = getLocation().getBase(leader);
			QuestCreator.inst().getIntegrationWorldEdit().getUtils().pasteSchematic(loc, schematicFile);
		} catch (Throwable exception) {
			exception.printStackTrace();
			logError("could not load schematic from file " + schematicFile.getPath() + " (see above)");
			return BranchProgressAttemptResult.NONE;
		}
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

	// type
	public static enum ExecutionType {
		AS_PLAYER,
		AS_SERVER;
	}

}
