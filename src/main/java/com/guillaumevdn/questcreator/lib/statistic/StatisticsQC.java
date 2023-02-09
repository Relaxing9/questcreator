package com.guillaumevdn.questcreator.lib.statistic;

import com.guillaumevdn.gcore.lib.statistic.Statistic;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;

/**
 * @author GuillaumeVDN
 */
public final class StatisticsQC {

	public static Statistic points(PointsCategory category) {
		return Statistic.safeValueOf("questcreator_points_" + category.getId().toLowerCase());
	}

	public static void registerAll() {
		ConfigQC.pointsCategories.values().forEach(category -> {
			Statistic.register("questcreator_points_" + category.getId());
		});
	}

}
