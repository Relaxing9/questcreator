package com.guillaumevdn.questcreator.lib.element.container;

import java.util.List;

import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.material.Colorable;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDouble;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementDyeColorList;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementEntityTypeList;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementHorseColorList;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementHorseStyleList;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementPermission;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.number.NumberUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;

/**
 * @author GuillaumeVDN
 */
public class ElementEntityObjective extends ContainerElement {

	private ElementEntityTypeList types = addEntityTypeList("types", Need.optional(), TextEditorQC.descriptionObjectTypeGenericEntityObjectiveTypes);
	private ElementStringList names = addStringList("names", Need.optional(), TextEditorQC.descriptionObjectTypeGenericEntityObjectiveNames);
	private ElementDyeColorList colors = addDyeColorList("colors", Need.optional(), TextEditorQC.descriptionObjectTypeGenericEntityObjectiveColors);
	private ElementHorseColorList horseColors = addHorseColorList("horse_colors", Need.optional(),
			TextEditorQC.descriptionObjectTypeGenericEntityObjectiveHorseColors);
	private ElementHorseStyleList horseStyles = addHorseStyleList("horse_styles", Need.optional(),
			TextEditorQC.descriptionObjectTypeGenericEntityObjectiveHorseStyles);
	private ElementPermission playerPermission = addPermission("player_permission", Need.optional(),
			TextEditorQC.descriptionObjectTypeGenericEntityObjectivePlayerPermission);
	private ElementDouble goal = addDouble("goal", Need.optional(1d), 1d, Double.MAX_VALUE, TextEditorQC.descriptionObjectTypeGenericEntityObjectiveGoal);
	private ElementDouble initialProgression;

	public ElementEntityObjective(Element parent, String id, boolean allowInitialProgression, Need need, Text editorDescription) {
		super(parent, id, need, editorDescription);
		initialProgression = !allowInitialProgression ? null
				: addDouble("initial_progression", Need.optional(0d), TextEditorQC.descriptionQuestObjectInitialProgression);
	}

	// ----- get
	public ElementEntityTypeList getTypes() {
		return types;
	}

	public ElementStringList getNames() {
		return names;
	}

	public ElementDyeColorList getColors() {
		return colors;
	}

	public ElementHorseColorList getHorseColors() {
		return horseColors;
	}

	public ElementHorseStyleList getHorseStyles() {
		return horseStyles;
	}

	public ElementPermission getPlayerPermission() {
		return playerPermission;
	}

	public ElementDouble getGoal() {
		return goal;
	}

	public ElementDouble getInitialProgression() {
		return initialProgression;
	}

	// ----- match
	public boolean match(Entity entity, Replacer replacer) {
		List<EntityType> types = getTypes().parse(replacer).orEmptyList();
		if (!types.isEmpty() && !types.contains(entity.getType())) {
			return false;
		}

		List<String> names = getNames().parse(replacer).orEmptyList();
		nameCheck: if (!names.isEmpty()) {
			if (Version.ATLEAST_1_8 && entity.getName() != null && names.stream().anyMatch(name -> name.equalsIgnoreCase(entity.getName()))) {
				break nameCheck;
			}
			if (entity.getCustomName() != null && names.stream().anyMatch(name -> name.equalsIgnoreCase(entity.getCustomName()))) {
				break nameCheck;
			}
			return false;
		}

		List<DyeColor> colors = getColors().parse(replacer).orEmptyList();
		if (!colors.isEmpty()) {
			Colorable colorable = ObjectUtils.castOrNull(entity, Colorable.class);
			if (colorable == null || !colors.contains(colorable.getColor())) {
				return false;
			}
		}

		List<org.bukkit.entity.Horse.Color> horseColors = getHorseColors().parse(replacer).orEmptyList();
		if (!horseColors.isEmpty()) {
			Horse horse = ObjectUtils.castOrNull(entity, Horse.class);
			if (horse == null || !horseColors.contains(horse.getColor())) {
				return false;
			}
		}

		List<org.bukkit.entity.Horse.Style> horseStyles = getHorseStyles().parse(replacer).orEmptyList();
		if (!horseStyles.isEmpty()) {
			Horse horse = ObjectUtils.castOrNull(entity, Horse.class);
			if (horse == null || !horseStyles.contains(horse.getStyle())) {
				return false;
			}
		}

		Permission playerPermission = getPlayerPermission().parse(replacer).orNull();
		if (playerPermission != null) {
			Player player = ObjectUtils.castOrNull(entity, Player.class);
			if (player == null || !playerPermission.has(player)) {
				return false;
			}
		}

		return true;
	}

	// ----- spawn
	public Entity spawn(Location location, Replacer replacer) {
		EntityType type = CollectionUtils.random(getTypes().parse(replacer).orEmptyList());
		if (type != null) {
			Entity entity = location.getWorld().spawnEntity(location, type);
			String name = CollectionUtils.random(getNames().parse(replacer).orEmptyList());
			if (name != null) {
				entity.setCustomName(name);
				entity.setCustomNameVisible(true);
			}
			Colorable colorable = ObjectUtils.castOrNull(entity, Colorable.class);
			if (colorable != null) {
				DyeColor color = CollectionUtils.random(getColors().parse(replacer).orEmptyList());
				if (color != null) {
					colorable.setColor(color);
				}
			}
			Horse horse = ObjectUtils.castOrNull(entity, Horse.class);
			if (horse != null) {
				org.bukkit.entity.Horse.Color color = CollectionUtils.random(getHorseColors().parse(replacer).orEmptyList());
				if (color != null) {
					horse.setColor(color);
				}
				org.bukkit.entity.Horse.Style style = CollectionUtils.random(getHorseStyles().parse(replacer).orEmptyList());
				if (style != null) {
					horse.setStyle(style);
				}
			}
			return entity;
		}
		return null;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.GUNPOWDER;
	}

	@Override
	public List<String> editorCurrentValue() {
		return CollectionUtils.asList(NumberUtils.round(goal.parseGeneric().orElse(1d), 0) + "x "
				+ types.parseGeneric().ifPresentMap(value -> StringUtils.toTextString("/", value)).orElse("/"));
	}

}
