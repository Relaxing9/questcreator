package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPMob;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMobKill extends TimerObject {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, 18, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectServerMobKill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_MOB_KILL, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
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
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		if (getLocation().isValid()) {
			Player leader = quest.getLeader().getPlayer();
			Integer amount = getAmount(leader);
			World world = getLocation().isWorld() ? getLocation().getWorld(leader) : getLocation().getBase(leader).getWorld();
			int current = 0;
			for (LivingEntity ent : Utils.asList(world.getLivingEntities())) {
				if (mob.isValid(ent, leader) && getLocation().isValid(ent.getLocation(), quest.getLeader().getPlayer(), leader)) {
					ent.remove();
					current++;
				}
				if (current >= amount) {
					break;
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
