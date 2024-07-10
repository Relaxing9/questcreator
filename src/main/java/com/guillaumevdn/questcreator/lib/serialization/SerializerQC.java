package com.guillaumevdn.questcreator.lib.serialization;

import com.guillaumevdn.gcore.lib.serialization.LinearSerializer;
import com.guillaumevdn.gcore.lib.serialization.Serializer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.actor.ActorRestrictionType;
import com.guillaumevdn.questcreator.lib.branch.BranchType;
import com.guillaumevdn.questcreator.lib.branch.BranchTypes;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.ConditionTypes;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectType;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.ServerAction;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.ServerActionType;
import com.guillaumevdn.questcreator.lib.points.PointsCategory;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public final class SerializerQC {

	// ----- enum
	public static final Serializer<ConditionType> CONDITION_TYPE = Serializer.ofTypable(ConditionType.class, () -> ConditionTypes.inst());
	public static final Serializer<QuestObjectType> QUEST_OBJECT_TYPE = Serializer.ofTypable(QuestObjectType.class, () -> QuestObjectTypes.inst());
	public static final Serializer<BranchType> BRANCH_TYPE = Serializer.ofTypable(BranchType.class, () -> BranchTypes.inst());
	public static final Serializer<ActivatorType> ACTIVATOR_TYPE = Serializer.ofTypable(ActivatorType.class, () -> ActivatorTypes.inst());
	public static final Serializer<QuestStatus> QUEST_STATUS = Serializer.ofEnum(QuestStatus.class);

	// ----- config
	public static final Serializer<ElementModel> MODEL = Serializer.ofContainer(ElementModel.class, () -> ConfigQC.models);
	public static final Serializer<ElementActivator> ACTIVATOR = Serializer.ofContainer(ElementActivator.class, () -> ConfigQC.activators);
	public static final Serializer<ElementGroup> GROUP = Serializer.ofContainer(ElementGroup.class, () -> ConfigQC.groups);
	public static final Serializer<ElementGUIQC> GUI = Serializer.ofContainer(ElementGUIQC.class, () -> ConfigQC.guis);
	public static final Serializer<PointsCategory> POINTS_CATEGORY = Serializer.of(PointsCategory.class, value -> value.getId(),
			string -> ConfigQC.pointsCategories.get(string));

	// ----- data
	public static final Serializer<QuestPathObject> QUEST_PATH_OBJECT = Serializer.of(QuestPathObject.class, value -> value.toString(),
			string -> QuestPathObject.fromString(string));

	// ----- linear
	public static final LinearSerializer<ActorRestrictionType, ActorRestriction> ACTOR_RESTRICTION = Serializer
			.ofLinear(Serializer.ofEnum(ActorRestrictionType.class), ActorRestriction.class, (type, params) -> new ActorRestriction(type, params));
	public static final LinearSerializer<GotoType, Goto> GOTO = Serializer.ofLinear(Serializer.ofEnum(GotoType.class), Goto.class,
			(type, params) -> new Goto(type, params));
	public static final LinearSerializer<ServerActionType, ServerAction> SERVER_ACTION = Serializer.ofLinear(Serializer.ofEnum(ServerActionType.class),
			ServerAction.class, (type, params) -> new ServerAction(type, params));

	// ----- init
	public static void init() {
	}

}
