package be.pyrrh4.questcreator.integration.worldedit;

import java.io.File;
import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerWorldEditSchematicPaste extends TimerObject {

	// base
	private PPString schematicFile = addComponent(new PPString("schematic_file", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE.getLines()));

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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// unknown file
		Player leader = quest.getLeader().getPlayer();
		File schematicFile = new File(QuestCreator.inst().getDataFolder().getParent() + "/WorldEdit/schematics/" + getSchematicFile(leader));
		if (!schematicFile.exists()) {
			logError("schematic file " + schematicFile.getPath() + " doesn't exist");
			return CallResult.NONE;
		}
		// copy
		try {
			QuestCreator.inst().getIntegrationWorldEdit().pasteSchematic(getLocation().getBase(leader), schematicFile);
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
