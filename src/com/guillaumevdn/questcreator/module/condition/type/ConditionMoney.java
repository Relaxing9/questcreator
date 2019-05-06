package com.guillaumevdn.questcreator.module.condition.type;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;

public class ConditionMoney extends Condition {

	// base
	private PPDouble amount = addComponent(new PPDouble("amount", this, "1", 0d, Double.MAX_VALUE, false, 9, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ConditionMoney(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ConditionType.MONEY, parent, mandatory, editorSlot, editorIcon, editorDescription);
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
	public boolean isValid(Player player, Player parser, Quest quest) {
		Double amount = getAmount(parser);
		if (amount == null || GCore.inst().getVaultIntegration() == null) return false;
		return GCore.inst().getVaultIntegration().get(player) >= amount;
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
		Double amount = getAmount(parser);
		if (amount == null || GCore.inst().getVaultIntegration() == null) return;
		GCore.inst().getVaultIntegration().take(player, amount);
	}

}
