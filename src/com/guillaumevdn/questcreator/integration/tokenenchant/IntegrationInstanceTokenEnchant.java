package com.guillaumevdn.questcreator.integration.tokenenchant;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.tokenenchant.condition.ConditionTypeTokenEnchantLogic;
import com.guillaumevdn.questcreator.integration.tokenenchant.object.TypePlayerTokenEnchantBlocksExplode;
import com.guillaumevdn.questcreator.integration.tokenenchant.object.TypePlayerTokenEnchantEnchant;
import com.guillaumevdn.questcreator.integration.tokenenchant.object.TypePlayerTokenEnchantTokensGain;
import com.guillaumevdn.questcreator.integration.tokenenchant.object.TypeServerTokenEnchantLogicTokens;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceTokenEnchant extends IntegrationInstanceQC {

	public IntegrationInstanceTokenEnchant(Integration integration) {
		super(integration);
		// conditions
		registerConditionType("TOKENENCHANT_LOGIC", ConditionTypeTokenEnchantLogic.class);
		// objects
		registerObjectType("PLAYER_TOKENENCHANT_BLOCKS_EXPLODE", TypePlayerTokenEnchantBlocksExplode.class);
		registerObjectType("PLAYER_TOKENENCHANT_ENCHANT", TypePlayerTokenEnchantEnchant.class);
		registerObjectType("PLAYER_TOKENENCHANT_TOKENS_GAIN", TypePlayerTokenEnchantTokensGain.class);
		registerObjectType("SERVER_TOKENENCHANT_LOGIC_TOKENS", TypeServerTokenEnchantLogicTokens.class);
	}

}
