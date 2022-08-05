package com.guillaumevdn.questcreator.lib.activator;

import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementTypes;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypeAuto;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypeEntities;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypeNone;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypePosition;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypePositionsInteract;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypes extends TypableElementTypes<ActivatorType> {

	public ActivatorTypes() {
		super(ActivatorType.class);
	}

	// ----- types
	public final ActivatorTypeAuto 					AUTO				= register(new ActivatorTypeAuto("AUTO"));
	public final ActivatorTypeNone 					NONE				= register(new ActivatorTypeNone("NONE"));
	public final ActivatorTypePosition 				POSITION			= register(new ActivatorTypePosition("POSITION"));

	public final ActivatorTypePositionsInteract 	POSITIONS_INTERACT	= register(new ActivatorTypePositionsInteract("POSITIONS_INTERACT"));
	public final ActivatorTypeEntities 				ENTITIES			= register(new ActivatorTypeEntities("ENTITIES"));

	// ----- values
	public static ActivatorTypes inst() {
		return QuestCreator.inst().getActivatorTypes();
	}

	@Override
	public ActivatorType defaultValue() {
		return NONE;
	}

}
