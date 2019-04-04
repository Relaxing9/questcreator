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
import be.guillaumevdn.gcore.lib.messenger.Replacer;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import be.guillaumevdn.gcore.lib.util.Utils;
import be.guillaumevdn.gcore.lib.versioncompat.Compat;

public class ObjectServerActionbarSend extends TimerObject {

	// base
	private PPString actionbar = addComponent(new PPString("actionbar", this, "&a&lEver heard about QuestCreator ? :D", false, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE.getLines()));

	public ObjectServerActionbarSend(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_ACTIONBAR_SEND, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getActionbar() {
		return actionbar;
	}

	public String getActionbar(Player leader) {
		return actionbar.getParsedValue(leader);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		String actionbar = getActionbar(leader);
		String line = Utils.fillPlaceholderAPI(quest.getLeader().toPlayer(), new Replacer(quest.getMessageReplacers(true, true)).apply(actionbar));
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
			Compat.INSTANCE.sendActionBar(pl, line);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
