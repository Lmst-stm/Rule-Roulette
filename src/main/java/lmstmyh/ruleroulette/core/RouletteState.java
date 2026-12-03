package lmstmyh.ruleroulette.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** Persisted roulette state (per world, stored on the overworld data storage). */
public final class RouletteState extends SavedData {

    public static final String DATA_NAME = "ruleroulette_state";
    private static final int VERSION = 1;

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

    public static RouletteState load(CompoundTag tag, HolderLookup.Provider registries) {
        RouletteState state = new RouletteState();
        state.enabled = tag.getBoolean("enabled");
        state.mode = RouletteMode.byId(tag.getString("mode"));
        state.preset = RoulettePreset.byId(tag.getString("preset"));
        state.seed = tag.getLong("seed");
        state.round = tag.getInt("round");
        state.ticksRemaining = tag.getInt("ticksRemaining");
        state.intervalSeconds = tag.getInt("intervalSeconds");
        state.lockedRule = tag.contains("lockedRule") ? tag.getString("lockedRule") : null;
        state.lockTicks = tag.getInt("lockTicks");

        ListTag activeTag = tag.getList("active", Tag.TAG_COMPOUND);
        for (int i = 0; i < activeTag.size(); i++) {
            CompoundTag entry = activeTag.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));
            if (id != null) {
                state.active.add(new RuleInstance(id, entry.getLong("start"), entry.getLong("end")));
            }
        }

        ListTag historyTag = tag.getList("history", Tag.TAG_STRING);
        for (int i = 0; i < historyTag.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(historyTag.getString(i));
            if (id != null) {
                state.history.add(id);
            }
        }
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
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
            historyTag.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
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
