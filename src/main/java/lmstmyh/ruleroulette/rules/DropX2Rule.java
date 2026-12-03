package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;

public final class DropX2Rule extends AbstractDropRule {

    public DropX2Rule() {
        super("drop_x2", RuleCategory.BUFF, RuleTier.EASY, 12, 180, 2);
    }
}
