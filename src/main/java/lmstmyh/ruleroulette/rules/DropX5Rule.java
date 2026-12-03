package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;

public final class DropX5Rule extends AbstractDropRule {

    public DropX5Rule() {
        super("drop_x5", RuleCategory.BUFF, RuleTier.NORMAL, 10, 180, 5);
    }
}
