package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.Compat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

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
		Player leader = quest.getLeader().getPlayer();
		String actionbar = getActionbar(leader);
		String line = Utils.fillPlaceholderAPI(quest.getLeader().getPlayer(), new Replacer(quest.getMessageReplacers(true, true)).apply(actionbar));
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
			Compat.INSTANCE.sendActionBar(pl, line);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
