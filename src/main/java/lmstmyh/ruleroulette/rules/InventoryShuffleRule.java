package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Periodically shuffles the 36 main inventory slots. */
public final class InventoryShuffleRule extends AbstractRule {

    public InventoryShuffleRule() {
        super("inventory_shuffle", RuleCategory.NEUTRAL, RuleTier.CHAOS, 4, 120);
    }

    @Override
    public void onTick(RuleContext ctx) {
        if (ctx.level().getGameTime() % 600 != 0) {
            return;
        }
        for (ServerPlayer player : ctx.players()) {
            List<ItemStack> items = player.getInventory().getNonEquipmentItems();
            Collections.shuffle(items.subList(0, Math.min(36, items.size())),
                    new Random(ctx.random().nextLong()));
            player.inventoryMenu.broadcastChanges();
        }
    }
}
