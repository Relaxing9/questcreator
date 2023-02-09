package com.guillaumevdn.questcreator.lib.gui.element.item.type;

import com.guillaumevdn.gcore.lib.gui.element.item.ElementGUIItemType;
import com.guillaumevdn.gcore.lib.gui.element.item.type.GUIItemTypes;
import com.guillaumevdn.questcreator.lib.gui.element.item.type.quests.TypeQuests;

/**
 * @author GuillaumeVDN
 */
public final class GUIItemTypesQC {

	private GUIItemTypesQC() {
	}

	public static TypeGUI 					QC_GUI;
	public static TypeGUIPointsRanking		QC_GUI_POINTS_RANKING;
	public static TypeGUIActiveQuests		QC_GUI_ACTIVE_QUESTS;

	public static TypePointsRanking			QC_POINTS_RANKING;
	public static TypeToggleSetting			QC_TOGGLE_SETTING;

	public static TypeQuests 				QC_QUESTS;
	public static TypeQuestQueue 			QC_QUEST_QUEUE;

	public static void init() {
		// reassign values here ; after a reload, this class will already have been initialized, so fields as well (and fields would have been registered in the old instance of GUIItemTypes.inst())
		QC_GUI 						= GUIItemTypes.inst().register(new TypeGUI("QC_GUI"));
		QC_GUI_POINTS_RANKING		= GUIItemTypes.inst().register(new TypeGUIPointsRanking("QC_GUI_POINTS_RANKING"));
		QC_GUI_ACTIVE_QUESTS		= GUIItemTypes.inst().register(new TypeGUIActiveQuests("QC_GUI_ACTIVE_QUESTS"));

		QC_POINTS_RANKING			= GUIItemTypes.inst().register(new TypePointsRanking("QC_POINTS_RANKING"));
		QC_TOGGLE_SETTING			= GUIItemTypes.inst().register(new TypeToggleSetting("QC_TOGGLE_SETTING"));

		QC_QUESTS 					= GUIItemTypes.inst().register(new TypeQuests("QC_QUESTS"));
		QC_QUEST_QUEUE 				= GUIItemTypes.inst().register(new TypeQuestQueue("QC_QUEST_QUEUE"));

		// reset valuesCache of ElementGUIItemType ; an ElementGUIItem might already have been loaded, therefore its type as well, so all types would be cached
		ElementGUIItemType.valuesCache.clear();
	}

}
