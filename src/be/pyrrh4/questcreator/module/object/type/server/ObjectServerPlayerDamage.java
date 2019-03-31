package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPDouble;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerPlayerDamage extends TimerObject {

	// base
	private PPDouble amount = addComponent(new PPDouble("amount", this, "1", 1d, Double.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectServerPlayerDamage(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PLAYER_DAMAGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPDouble getAmount() {
		return amount;
	}

	public Double getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Double amount = getAmount(leader);
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers())) {
			pl.damage(amount);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
