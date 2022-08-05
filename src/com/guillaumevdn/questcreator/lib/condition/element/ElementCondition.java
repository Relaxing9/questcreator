package com.guillaumevdn.questcreator.lib.condition.element;

import java.util.Collection;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementText;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.actor.ActorRestriction;
import com.guillaumevdn.questcreator.lib.actor.ElementActorRestriction;
import com.guillaumevdn.questcreator.lib.condition.ConditionType;
import com.guillaumevdn.questcreator.lib.condition.ConditionTypes;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ElementCondition extends TypableContainerElement<ConditionType> {

	private ElementText errorMessage = addText("error_message", Need.optional(), TextEditorQC.descriptionConditionErrorMessage);
	private ElementActorRestriction actorRestriction = add(new ElementActorRestriction(this, "actor_restriction", Need.optional(), TextEditorQC.descriptionConditionActorRestriction));
	private ElementBoolean takeAfterCompletion = addBoolean("must_take", Need.optional(false), TextEditorQC.descriptionConditionMustTake);

	public ElementCondition(Element parent, String id, Need need, Text editorDescription) {
		super(ConditionTypes.inst(), parent, id, need, editorDescription);
	}

	@Override
	protected final ElementTypableElementType<ConditionType> addType() {
		return add(new ElementConditionType(this, "type", TextEditorQC.descriptionConditionType));
	}

	// ----- get
	public ElementText getErrorMessage() {
		return errorMessage;
	}

	public ElementActorRestriction getActorRestriction() {
		return actorRestriction;
	}

	public ElementBoolean getTakeAfterCompletion() {
		return takeAfterCompletion;
	}

	// ----- match
	public boolean match(Player player, AbstractQuest fromQuest, Replacer replacer, boolean sendErrorMessage) {
		Quest regularQuest = ObjectUtils.castOrNull(fromQuest, Quest.class);
		if (regularQuest == null) {
			return doMatch(player, fromQuest, replacer, sendErrorMessage);
		}
		return parseElementAs("actor_restriction", ActorRestriction.class, replacer)
				.ifPresentMap(restriction -> !restriction.match(player.getUniqueId(), regularQuest) || doMatch(player, fromQuest, replacer, sendErrorMessage))
				.orElse(() -> doMatch(player, fromQuest, replacer, sendErrorMessage));
	}

	private boolean doMatch(Player player, AbstractQuest fromQuest, Replacer replacer, boolean sendErrorMessage) {
		boolean match = getType().match(this, player, fromQuest, replacer);
		if (!match && sendErrorMessage) {
			directParseAndIfPresentDo("error_message", replacer, (Text errorMessage) -> {
				errorMessage.send(player);
			});
		}
		return match;
	}

	/** @return player at fault, or null if all valid */
	/*public Player match(Collection<? extends Player> players, AbstractQuest fromQuest, Replacer replacer, boolean sendErrorMessage) {
		Quest regularQuest = ObjectUtils.castOrNull(fromQuest, Quest.class);
		if (regularQuest == null) {
			for (Player player : players) {
				if (!doMatch(players, player, fromQuest, replacer, sendErrorMessage)) {
					return player;
				}
			}
			return null;
		}
		ActorRestriction restriction = directParseOrNull("actor_restriction", replacer);
		for (Player player : players) {
			if ((restriction == null || restriction.match(player.getUniqueId(), regularQuest)) && !doMatch(players, player, fromQuest, replacer, sendErrorMessage)) {
				return player;
			}
		}
		return null;
	}

	private boolean doMatch(Collection<? extends Player> players, Player playerToCheck, AbstractQuest fromQuest, Replacer replacer, boolean sendErrorMessage) {
		if (!match(playerToCheck, fromQuest, replacer, false)) {
			if (sendErrorMessage) {
				directParseAndIfPresentDo("error_message", replacer, (Text errorMessage) -> {
					errorMessage.send(players);
				});
			}
			return false;
		}
		return true;
	}*/

	// ----- take
	public void takeIfNeededAndSupported(Player player, AbstractQuest fromQuest, Replacer replacer) {
		directParseAndIfPresentDo("must_take", replacer, (Boolean mustTake) -> {
			if (mustTake) {
				Quest regularQuest = ObjectUtils.castOrNull(fromQuest, Quest.class);
				if (regularQuest == null) {
					getType().takeIfSupported(this, player, fromQuest, replacer);
					return;
				}
				directParseAndIfPresentDo("actor_restriction", replacer, (ActorRestriction restriction) -> {
					if (restriction.match(player.getUniqueId(), regularQuest)) {
						getType().takeIfSupported(this, player, fromQuest, replacer);
					}
				})
				.orDo(() -> getType().takeIfSupported(this, player, fromQuest, replacer));
			}
		});
	}

	public void takeIfNeededAndSupported(Collection<? extends Player> players, AbstractQuest fromQuest, Replacer replacer) {
		directParseAndIfPresentDo("must_take", replacer, (Boolean mustTake) -> {
			if (mustTake) {
				Quest regularQuest = ObjectUtils.castOrNull(fromQuest, Quest.class);
				if (regularQuest == null) {
					players.forEach(player -> {
						getType().takeIfSupported(this, player, fromQuest, replacer);
					});
					return;
				}
				directParseAndIfPresentDo("actor_restriction", replacer, (ActorRestriction restriction) -> {
					players.forEach(player -> {
						if (restriction.match(player.getUniqueId(), regularQuest)) {
							getType().takeIfSupported(this, player, fromQuest, replacer);
						}
					});
				})
				.orDo(() -> players.forEach(player -> getType().takeIfSupported(this, player, fromQuest, replacer)));
			}
		});
	}

}
