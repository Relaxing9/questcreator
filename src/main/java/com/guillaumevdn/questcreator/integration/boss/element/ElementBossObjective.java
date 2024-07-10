package com.guillaumevdn.questcreator.integration.boss.element;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.mineacademy.boss.model.Boss;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementBossObjective extends ContainerElement {

	private ElementBossList bosses = add(new ElementBossList(this, "bosses", Need.optional(), TextEditorQC.descriptionIntegrationBossObjectiveBosses));
	private ElementDouble goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionIntegrationBossObjectiveGoal);
	private ElementDouble initialProgression = addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);

	public ElementBossObjective(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	// ----- get
	public ElementBossList getBosses() {
		return bosses;
	}

	public ElementDouble getGoal() {
		return goal;
	}

	public ElementDouble getInitialProgression() {
		return initialProgression;
	}

	// ----- match
	public boolean match(Boss boss, Replacer replacer) {
		List<Boss> configBosses = getBosses().parse(replacer).orEmptyList();
		if (!configBosses.stream().anyMatch(b -> b.getName().equals(boss.getName()))) {
			return false;
		}
		return true;
	}

	// ----- spawn
	public Entity spawn(Location location, Replacer replacer) {
		Boss type = CollectionUtils.random(getBosses().parse(replacer).orEmptyList());
		if (type != null) {
			String command = "boss spawn " + location.getWorld().getName() + " " + location.getX() + " " + location.getY() + " " + location.getZ() + " "
					+ type.getName();
			QuestCreator.inst().getMainLogger().info("Spawning boss : '" + command + "'");
			try {
				Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
			} catch (Throwable exception) {
				QuestCreator.inst().getMainLogger().error("Couldn't perform command '" + command + "'", exception);
			}
		}
		return null;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return bosses.editorIconType();
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> names = bosses.parseGeneric().orEmptyList().stream().map(Boss::getName).collect(Collectors.toList());
		return CollectionUtils
				.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x " + (names.isEmpty() ? "/" : StringUtils.toTextString(", ", names)));
	}

}
