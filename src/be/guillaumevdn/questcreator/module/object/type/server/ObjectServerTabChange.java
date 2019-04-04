package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.container.CPTab;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;

public class ObjectServerTabChange extends TimerObject {

	// base
	private CPTab tab = addComponent(new CPTab("tab", this, true, 18, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TITLELORE.getLines()));

	public ObjectServerTabChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_TAB_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPTab getTab() {
		return tab;
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		tab.getParsed(leader).send(UserInfo.getOnlinePlayers(quest.getUsers()), quest.getMessageReplacers(true, true));
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
