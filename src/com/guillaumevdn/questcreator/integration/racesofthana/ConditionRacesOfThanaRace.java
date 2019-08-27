package com.guillaumevdn.questcreator.integration.racesofthana;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.zthana.racesofthana.Race;
import com.zthana.racesofthana.RacesOfThana;

public class ConditionRacesOfThanaRace extends Condition {

	// base
	private PPString raceName = addComponent(new PPString("race_name", this, null, true, 18, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_RACENAMELORE.getLines()));

	public ConditionRacesOfThanaRace(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationRacesOfThana().CONDITION_RACESOFTHANA_RACE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getRaceName() {
		return raceName;
	}

	public String getRaceName(Player parser) {
		return raceName.getParsedValue(parser);
	}

	// methods
	@Override
	public boolean isValid(Player player, Player parser, Quest quest) {
		String raceName = getRaceName(parser);
		Race race = ((RacesOfThana) Utils.getPlugin("RacesOfThana")).getRaceHandler().getRace(null);
		return race == null ? false : race.getName().equals(raceName);
	}

	@Override
	public void take(Player player, Player parser, Quest quest) {
	}

}
