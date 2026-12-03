package lmstmyh.ruleroulette.core;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

/** Persisted roulette state, serialized through a SavedDataType codec (1.21.5+). */
public final class RouletteState extends SavedData {

    public static final String DATA_NAME = "ruleroulette_state";
    private static final int VERSION = 1;

    public static final Codec<RouletteState> CODEC =
            CompoundTag.CODEC.xmap(RouletteState::fromTag, RouletteState::toTag);
    public static final SavedDataType<RouletteState> TYPE =
            new SavedDataType<>(DATA_NAME, RouletteState::new, CODEC, DataFixTypes.LEVEL);

    boolean enabled;
    RouletteMode mode = RouletteMode.INTERVAL;
    RoulettePreset preset = RoulettePreset.STANDARD;
    long seed;
    int round;
    int ticksRemaining;
    int intervalSeconds;
    String lockedRule;
    int lockTicks;
    final List<RuleInstance> active = new ArrayList<>();
    final List<ResourceLocation> history = new ArrayList<>();

    public static RouletteState fromTag(CompoundTag tag) {
        RouletteState state = new RouletteState();
        state.enabled = tag.getBooleanOr("enabled", false);
        state.mode = RouletteMode.byId(tag.getStringOr("mode", ""));
        state.preset = RoulettePreset.byId(tag.getStringOr("preset", ""));
        state.seed = tag.getLongOr("seed", 0L);
        state.round = tag.getIntOr("round", 0);
        state.ticksRemaining = tag.getIntOr("ticksRemaining", 0);
        state.intervalSeconds = tag.getIntOr("intervalSeconds", 0);
        state.lockedRule = tag.getStringOr("lockedRule", null);
        state.lockTicks = tag.getIntOr("lockTicks", 0);

        ListTag activeTag = tag.getListOrEmpty("active");
        for (int i = 0; i < activeTag.size(); i++) {
            CompoundTag entry = activeTag.getCompoundOrEmpty(i);
            ResourceLocation id = ResourceLocation.tryParse(entry.getStringOr("id", ""));
            if (id != null) {
                state.active.add(new RuleInstance(id, entry.getLongOr("start", 0L),
                        entry.getLongOr("end", 0L)));
            }
        }

        ListTag historyTag = tag.getListOrEmpty("history");
        for (int i = 0; i < historyTag.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(historyTag.getStringOr(i, ""));
            if (id != null) {
                state.history.add(id);
            }
        }
        return state;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", VERSION);
        tag.putBoolean("enabled", enabled);
        tag.putString("mode", mode.id());
        tag.putString("preset", preset.id());
        tag.putLong("seed", seed);
        tag.putInt("round", round);
        tag.putInt("ticksRemaining", ticksRemaining);
        tag.putInt("intervalSeconds", intervalSeconds);
        if (lockedRule != null) {
            tag.putString("lockedRule", lockedRule);
        }
        tag.putInt("lockTicks", lockTicks);

        ListTag activeTag = new ListTag();
        for (RuleInstance instance : active) {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", instance.id().toString());
            entry.putLong("start", instance.startTick());
            entry.putLong("end", instance.endTick());
            activeTag.add(entry);
        }
        tag.put("active", activeTag);

        ListTag historyTag = new ListTag();
        for (ResourceLocation id : history) {
            historyTag.add(StringTag.valueOf(id.toString()));
        }
        tag.put("history", historyTag);
        return tag;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public RouletteMode mode() {
        return mode;
    }

    public RoulettePreset preset() {
        return preset;
    }

    public int round() {
        return round;
    }

    public long seed() {
        return seed;
    }

    public int ticksRemaining() {
        return ticksRemaining;
    }

    public List<RuleInstance> active() {
        return List.copyOf(active);
    }

    public List<ResourceLocation> history() {
        return List.copyOf(history);
    }
}