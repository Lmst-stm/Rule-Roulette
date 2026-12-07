package lmstmyh.ruleroulette.client;

import lmstmyh.ruleroulette.network.RuleEntry;
import lmstmyh.ruleroulette.network.RouletteNetwork;
import lmstmyh.ruleroulette.network.SpinRequestPacket;
import lmstmyh.ruleroulette.network.SyncPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Random;

/** Visual roulette: a spin reel, current rule and recent history. */
public class RouletteScreen extends Screen {

    private static final int PANEL_W = 420;
    private static final int PANEL_H = 268;
    private static final int CELL_W = 74;
    private static final int CELL_H = 30;
    private static final int CELL_GAP = 6;
    private static final int CELLS = 5;

    private static final int COLOR_PANEL = 0xFF121220;
    private static final int COLOR_PANEL_EDGE = 0xFF3A3A55;
    private static final int COLOR_CELL = 0xFF1C1C2E;
    private static final int COLOR_CELL_EDGE = 0xFF2E2E46;
    private static final int COLOR_GOLD = 0xFFFFC24B;
    private static final int COLOR_TEXT = 0xFFE8E8F0;
    private static final int COLOR_MUTED = 0xFF9A9AB0;
    private static final int COLOR_GREEN = 0xFF7BE07B;
    private static final int COLOR_RED = 0xFFE07B7B;

    private final Random random = new Random();
    private int spinTicks;
    private int shownIndex;
    private int targetIndex;
    private ResourceLocation lastCurrent;
    private boolean started;

    public RouletteScreen() {
        super(Component.literal("Rule Roulette"));
    }

    private int panelWidth() {
        return Math.min(PANEL_W, width - 24);
    }

    private int panelHeight() {
        return Math.min(PANEL_H, height - 24);
    }

    @Override
    protected void init() {
        int panelW = panelWidth();
        int panelH = panelHeight();
        int x0 = (width - panelW) / 2;
        int y0 = (height - panelH) / 2;
        addRenderableWidget(Button.builder(Component.literal("SPIN"), button -> {
                    RouletteNetwork.CHANNEL.sendToServer(new SpinRequestPacket());
                })
                .bounds(x0 + panelW / 2 - 100, y0 + panelH - 30, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("CLOSE"), button -> onClose())
                .bounds(x0 + panelW / 2 + 10, y0 + panelH - 30, 90, 20).build());

        if (!started) {
            started = true;
            SyncPacket state = RouletteClientState.last();
            lastCurrent = state.current();
            startSpin(state);
        }
    }

    private void startSpin(SyncPacket state) {
        List<RuleEntry> pool = state.pool();
        if (pool.isEmpty()) {
            spinTicks = 0;
            return;
        }
        int index = 0;
        if (state.current() != null) {
            for (int i = 0; i < pool.size(); i++) {
                if (pool.get(i).id().equals(state.current())) {
                    index = i;
                    break;
                }
            }
        }
        targetIndex = index;
        spinTicks = 22;
        shownIndex = targetIndex;
    }

    public void onSync(SyncPacket packet) {
        if (packet.current() != null && !packet.current().equals(lastCurrent)) {
            lastCurrent = packet.current();
            startSpin(packet);
        }
    }

    @Override
    public void tick() {
        super.tick();
        List<RuleEntry> pool = RouletteClientState.last().pool();
        if (spinTicks > 0) {
            spinTicks--;
            if (!pool.isEmpty()) {
                shownIndex = random.nextInt(pool.size());
            }
            if (spinTicks == 0) {
                shownIndex = targetIndex;
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics) {
        // Custom panel instead of the vanilla panorama.
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);

        int panelW = panelWidth();
        int panelH = panelHeight();
        int x0 = (width - panelW) / 2;
        int y0 = (height - panelH) / 2;
        graphics.fill(x0, y0, x0 + panelW, y0 + panelH, COLOR_PANEL);
        graphics.fill(x0, y0, x0 + panelW, y0 + 2, COLOR_GOLD);
        graphics.fill(x0, y0 + panelH - 2, x0 + panelW, y0 + panelH, COLOR_PANEL_EDGE);
        graphics.fill(x0, y0, x0 + 2, y0 + panelH, COLOR_PANEL_EDGE);
        graphics.fill(x0 + panelW - 2, y0, x0 + panelW, y0 + panelH, COLOR_PANEL_EDGE);

        SyncPacket state = RouletteClientState.last();
        graphics.drawCenteredString(font, "RULE ROULETTE", x0 + panelW / 2, y0 + 14, COLOR_GOLD);
        graphics.drawCenteredString(font,
                state.preset().toUpperCase() + "  ·  " + state.mode().toUpperCase(),
                x0 + panelW / 2, y0 + 30, COLOR_MUTED);

        renderReel(graphics, state, x0, y0);

        ResourceLocation current = state.current();
        String currentName = current == null ? "None" : ruleTitle(current);
        graphics.drawCenteredString(font, "Current: " + currentName,
                x0 + panelW / 2, y0 + 112, COLOR_TEXT);
        String timing = state.enabled()
                ? "Next in " + formatTime(state.remaining()) + "   ·   Round " + state.round()
                : "Roulette is stopped";
        graphics.drawCenteredString(font, timing, x0 + panelW / 2, y0 + 128,
                state.enabled() ? COLOR_GREEN : COLOR_RED);

        renderHistory(graphics, state, x0, y0);
        if (panelH >= 250) {
            graphics.drawString(font, "seed " + state.seed(), x0 + 12, y0 + panelH - 16,
                    COLOR_MUTED, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderReel(GuiGraphics graphics, SyncPacket state, int x0, int y0) {
        int panelW = panelWidth();
        List<RuleEntry> pool = state.pool();
        int gap = CELL_GAP;
        int count = CELLS;
        int cellW = (panelW - 16 - (count - 1) * gap) / count;
        while (cellW < 44 && count > 3) {
            count--;
            cellW = (panelW - 16 - (count - 1) * gap) / count;
        }
        cellW = Math.min(cellW, CELL_W);
        int total = count * cellW + (count - 1) * gap;
        int startX = x0 + (panelW - total) / 2;
        int y = y0 + 54;

        for (int i = 0; i < count; i++) {
            int cellX = startX + i * (cellW + gap);
            boolean center = i == count / 2;
            graphics.fill(cellX, y, cellX + cellW, y + CELL_H, COLOR_CELL);
            int edge = center ? COLOR_GOLD : COLOR_CELL_EDGE;
            graphics.fill(cellX, y, cellX + cellW, y + 1, edge);
            graphics.fill(cellX, y + CELL_H - 1, cellX + cellW, y + CELL_H, edge);
            graphics.fill(cellX, y, cellX + 1, y + CELL_H, edge);
            graphics.fill(cellX + cellW - 1, y, cellX + cellW, y + CELL_H, edge);

            if (pool.isEmpty()) {
                graphics.drawCenteredString(font, "-", cellX + cellW / 2, y + 11, COLOR_MUTED);
                continue;
            }
            int index = Math.floorMod(shownIndex - count / 2 + i, pool.size());
            RuleEntry entry = pool.get(index);
            String name = fit(ruleTitle(entry.id()), cellW - 8);
            int color = center ? COLOR_GOLD : tierColor(entry.tier());
            graphics.drawCenteredString(font, name, cellX + cellW / 2, y + 11, color);
        }

        if (spinTicks > 0) {
            graphics.drawCenteredString(font, "SPINNING...", x0 + panelW / 2, y0 + 92, COLOR_GOLD);
        } else {
            graphics.drawCenteredString(font, "RESULT", x0 + panelW / 2, y0 + 92, COLOR_MUTED);
        }
    }

    private void renderHistory(GuiGraphics graphics, SyncPacket state, int x0, int y0) {
        int panelW = panelWidth();
        int y = y0 + 146;
        graphics.drawString(font, "RECENT", x0 + 12, y, COLOR_MUTED, false);
        List<ResourceLocation> history = state.history();
        int shown = 0;
        int maxRows = Math.max(0, (panelHeight() - 150) / 12);
        for (int i = history.size() - 1; i >= 0 && shown < Math.min(3, maxRows); i--, shown++) {
            String name = fit(ruleTitle(history.get(i)), 380);
            graphics.drawString(font, name, x0 + 20, y + 14 + shown * 12, COLOR_TEXT, false);
        }
    }

    private int tierColor(String tier) {
        return switch (tier) {
            case "EASY" -> 0xFF7BE07B;
            case "HARD" -> 0xFFFFB86B;
            case "CHAOS" -> 0xFFE07B7B;
            default -> COLOR_TEXT;
        };
    }

    private String ruleTitle(ResourceLocation id) {
        String key = "rule." + id.getNamespace() + "." + id.getPath() + ".title";
        return Component.translatable(key).getString();
    }

    private String fit(String text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        String trimmed = text;
        while (trimmed.length() > 1 && font.width(trimmed + "...") > maxWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed + "...";
    }

    private static String formatTime(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
