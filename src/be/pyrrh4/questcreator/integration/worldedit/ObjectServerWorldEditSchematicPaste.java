package be.pyrrh4.questcreator.integration.worldedit;

import java.io.File;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerWorldEditSchematicPaste extends AbstractTimerQuestObject {

	// base
	public ObjectServerWorldEditSchematicPaste(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationWorldEdit().OBJECT_SERVER_WORLDEDIT_SCHEMATIC_PASTE);
		registerSetting(new SettingString("schematic_file", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SCHEMATICFILELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// unknown file
		Player leader = quest.getLeader().getPlayer();
		File schematicFile = new File(QuestCreator.inst().getDataFolder().getParent() + "/WorldEdit/schematics/" + getSettingString("schematic_file").getParsed(leader));
		if (!schematicFile.exists()) {
			logError("schematic file " + schematicFile.getPath() + " doesn't exist");
			return CallResult.NONE;
		}
		// copy
		try {
			LocationSetting loc = getLoadSetting("location");
			QuestCreator.inst().getIntegrationWorldEdit().pasteSchematic(loc.getBase(leader), schematicFile);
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
