package com.guillaumevdn.questcreator.module.pool;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.questcreator.QCEditorLocale;

public class PoolQuest extends ContainerParseable {

	// base
	private PPBoolean stop = addComponent(new PPBoolean("stop", this, "false", false, 0, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTSTOPLORE.getLines()));
	private PPBoolean reset = addComponent(new PPBoolean("reset", this, "false", false, 1, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTRESETLORE.getLines()));
	private PPBoolean forceStop = addComponent(new PPBoolean("force_stop", this, "false", false, 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCESTOPLORE.getLines()));
	private PPBoolean forceReset = addComponent(new PPBoolean("force_reset", this, "false", false, 3, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTFORCERESETLORE.getLines()));
	private PPInteger tokens = addComponent(new PPInteger("tokens", this, "1", 1, Integer.MAX_VALUE, false, 4, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_QUESTPOOL_QUESTTOKENSLORE.getLines()));

	public PoolQuest(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "pool quest", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPBoolean getStop() {
		return stop;
	}

	public Boolean getStop(Player parser) {
		return stop.getParsedValue(parser);
	}

	public PPBoolean getReset() {
		return reset;
	}

	public Boolean getReset(Player parser) {
		return reset.getParsedValue(parser);
	}

	public PPBoolean getForceStop() {
		return forceStop;
	}

	public Boolean getForceStop(Player parser) {
		return forceStop.getParsedValue(parser);
	}

	public PPBoolean getForceReset() {
		return forceReset;
	}

	public Boolean getForceReset(Player parser) {
		return forceReset.getParsedValue(parser);
	}

	public PPInteger getTokens() {
		return tokens;
	}

	public Integer getTokens(Player parser) {
		return tokens.getParsedValue(parser);
	}

	// clone
	protected PoolQuest() {
	}

	@Override
	public PoolQuest clone() {
		return (PoolQuest) super.clone();
	}

}
