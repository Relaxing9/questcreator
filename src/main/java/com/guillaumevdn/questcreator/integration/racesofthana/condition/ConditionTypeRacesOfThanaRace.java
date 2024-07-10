package com.guillaumevdn.questcreator.integration.racesofthana.condition;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.racesofthana.IntegrationInstanceRacesOfThana;
import com.guillaumevdn.questcreator.integration.racesofthana.element.ElementRacesOfThanaRace;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.element.ElementCondition;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.zthana.racesofthana.objects.Race;

/**
 * @author GuillaumeVDN
 */
public class ConditionTypeRacesOfThanaRace extends ConditionType {

	public ConditionTypeRacesOfThanaRace(String id) {
		super(id, CommonMats.PAPER);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementCondition condition) {
		super.doFillTypeSpecificElements(condition);
		condition.add(new ElementRacesOfThanaRace(condition, "race", Need.required(), TextEditorQC.descriptionIntegrationRacesOfThanaRace));
	}

	// ----- match
	@Override
	public boolean match(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return condition.directParseAndIfPresentMap("race", replacer, (Race race) -> {
			if (!race.getName().equals(IntegrationInstanceRacesOfThana.raceManager.getRace(player).getName())) {
				WorkerQC.inst().logSpam(fromQuest, null, null,
						() -> ">>>> expected race " + race.getName() + " but found " + IntegrationInstanceRacesOfThana.raceManager.getRace(player).getName());
				return false;
			}
			return true;
		}).orElse(false);
	}

	// ----- take
	@Override
	public boolean supportsTake(ElementCondition condition, Player player, AbstractQuest fromQuest, Replacer replacer) {
		return false;
	}

}
