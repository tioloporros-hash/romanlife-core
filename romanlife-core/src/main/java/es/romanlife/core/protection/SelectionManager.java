package es.romanlife.core.protection;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

public final class SelectionManager {
    private static final ConcurrentHashMap<UUID, Selection> SELECTIONS = new ConcurrentHashMap<>();
    public static void set(UUID player, ResourceLocation dimension, BlockPos pos, boolean first) {
        Selection s = SELECTIONS.computeIfAbsent(player, id -> new Selection());
        synchronized (s) {
            if (s.dimension != null && !s.dimension.equals(dimension)) { s.first = null; s.second = null; }
            if (first) s.first = pos.immutable(); else s.second = pos.immutable();
            s.dimension = dimension;
        }
    }
    public static Selection get(UUID player) { return SELECTIONS.get(player); }
    public static final class Selection {
        public BlockPos first, second;
        public ResourceLocation dimension;
        public boolean complete() { return first != null && second != null && dimension != null; }
    }
    private SelectionManager() {}
}
