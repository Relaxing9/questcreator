package com.guillaumevdn.questcreator.integration.mythicmobs.v5.element;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import com.guillaumevdn.gcore.integration.mythicmobs.v5.element.ElementMythicMobsFactionList;
import com.guillaumevdn.gcore.integration.mythicmobs.v5.element.ElementMythicMobsMobList;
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
import com.guillaumevdn.questcreator.TextEditorQC;

import io.lumine.mythic.api.MythicProvider;
import io.lumine.mythic.api.exceptions.InvalidMobTypeException;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAPIHelper;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;

/**
 * @author GuillaumeVDN
 */
public class ElementMythicMobsObjective extends ContainerElement {

	private ElementMythicMobsMobList mobs;
	private ElementMythicMobsFactionList factions;
	private ElementDouble minLevel;
	private ElementDouble maxLevel;
	private ElementDouble goal;
	private ElementDouble initialProgression;

	public ElementMythicMobsObjective(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		mobs = add(new ElementMythicMobsMobList(this, "mobs", Need.optional(), TextEditorQC.descriptionIntegrationMythicMobsObjectiveMobs));
		factions = add(new ElementMythicMobsFactionList(this, "factions", Need.optional(), TextEditorQC.descriptionIntegrationMythicMobsObjectiveFactions));
		minLevel = /* !IntegrationInstanceMythicMobsV5.isVersion5() ? null : */ addDouble("level_min", Need.optional(0d), 0d,
				TextEditorQC.descriptionIntegrationMythicMobsObjectiveLevelMin);
		maxLevel = /* !IntegrationInstanceMythicMobsV5.isVersion5() ? null : */ addDouble("level_max", Need.optional(Double.MAX_VALUE), 0d,
				TextEditorQC.descriptionIntegrationMythicMobsObjectiveLevelMax);
		goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionIntegrationMythicMobsObjectiveGoal);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	// ----- get
	public ElementMythicMobsMobList getMobs() {
		return mobs;
	}

	public ElementMythicMobsFactionList getFactions() {
		return factions;
	}

	@Nullable
	public ElementDouble getMinLevel() {
		return minLevel;
	}

	@Nullable
	public ElementDouble getMaxLevel() {
		return maxLevel;
	}

	public ElementDouble getGoal() {
		return goal;
	}

	public ElementDouble getInitialProgression() {
		return initialProgression;
	}

	// ----- match
	public boolean match(ActiveMob activeMob, Replacer replacer) {
		List<MythicMob> mobs = getMobs().parse(replacer).orEmptyList();
		if (!mobs.isEmpty() && !mobs.contains(activeMob.getType())) {
			return false;
		}
		List<String> factions = getFactions().parse(replacer).orEmptyList();
		if (!factions.isEmpty() && !CollectionUtils.containsIgnoreCase(factions, activeMob.getFaction())) {
			return false;
		}
		// if (IntegrationInstanceMythicMobsV5.isVersion5()) {
		double minLevel = getMinLevel().directParseOrElse(replacer, 0d);
		double maxLevel = getMaxLevel().directParseOrElse(replacer, Double.MAX_VALUE);
		if (activeMob.getLevel() < minLevel || activeMob.getLevel() > maxLevel) {
			return false;
		}
		// }
		return true;
	}

	// ----- spawn
	public List<Entity> spawn(Location location, Replacer replacer) {
		List<Entity> result = new ArrayList<>();
		List<MythicMob> mobs = getMobs().parse(replacer).orEmptyList();
		getFactions().parse(replacer)
				.ifPresentDo(factions -> MythicProvider.get().getMobManager().getMobTypes().stream()
						.filter(mob -> CollectionUtils.containsIgnoreCase(factions, mob.getFaction())).filter(mob -> !mobs.contains(mob))
						.forEach(mob -> mobs.add(mob)));
		if (!mobs.isEmpty()) {
			double minLevel = getMinLevel() == null ? 1d : getMinLevel().directParseOrElse(replacer, 0d);
			double maxLevel = getMaxLevel() == null ? 1d : getMaxLevel().directParseOrElse(replacer, Double.MAX_VALUE);
			if (minLevel < 1d)
				minLevel = 1d;
			if (maxLevel == Double.MAX_VALUE)
				maxLevel = 1d;

			BukkitAPIHelper helper = ((MythicBukkit) MythicProvider.get()).getAPIHelper();

			int count = goal.parse(replacer).orElse(1d).intValue();
			for (int i = 0; i < count; ++i) {
				try {
					Entity mob = /* getMinLevel() != null && getMaxLevel() != null ? */
							helper.spawnMythicMob(CollectionUtils.random(mobs), location, NumberUtils.random((int) minLevel, (int) maxLevel))
					// :µ: helper.spawnMythicMob(CollectionUtils.random(mobs).getInternalName(), location)
					;
					result.add(mob);
				} catch (InvalidMobTypeException exception) {
				} // type isn't null so this never happens
			}
		}
		return result;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return mobs.editorIconType();
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> matching = new ArrayList<>();
		mobs.parseGeneric().ifPresentDo(p -> p.stream().map(m -> m.getDisplayName().get()).forEach(m -> matching.add(m)));
		factions.parseGeneric().ifPresentDo(p -> matching.addAll(p));
		return CollectionUtils
				.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x " + (matching.isEmpty() ? "any" : StringUtils.toTextString(", ", matching)));
	}

}
