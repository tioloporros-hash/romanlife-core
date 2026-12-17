package es.romanlife.core.protection;

import java.util.*;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

public final class RegionSavedData extends WorldSavedData {
    private static final String DATA_NAME = "romanlife_regions";
    private final Map<String, Region> regions = new LinkedHashMap<>();
    public RegionSavedData() { super(DATA_NAME); }
    public static RegionSavedData get(ServerWorld world) {
        ServerWorld overworld = world.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(RegionSavedData::new, DATA_NAME);
    }
    public Collection<Region> all() { return Collections.unmodifiableCollection(regions.values()); }
    public Region get(String name) { return regions.get(name.toLowerCase(Locale.ROOT)); }
    public Region at(ResourceLocation dimension, BlockPos pos) {
        for (Region r : regions.values()) if (r.contains(dimension, pos)) return r;
        return null;
    }
    public boolean add(Region region) {
        if (regions.containsKey(region.name.toLowerCase(Locale.ROOT))) return false;
        for (Region existing : regions.values()) if (existing.overlaps(region)) return false;
        regions.put(region.name.toLowerCase(Locale.ROOT), region); setDirty(); return true;
    }
    public boolean remove(String name) { boolean removed = regions.remove(name.toLowerCase(Locale.ROOT)) != null; if (removed) setDirty(); return removed; }
    @Override public void load(CompoundNBT nbt) {
        regions.clear(); ListNBT list = nbt.getList("regions", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT t = list.getCompound(i);
            try {
                Region r = new Region(t.getString("name"), new ResourceLocation(t.getString("dimension")),
                    new BlockPos(t.getInt("minX"), t.getInt("minY"), t.getInt("minZ")),
                    new BlockPos(t.getInt("maxX"), t.getInt("maxY"), t.getInt("maxZ")), UUID.fromString(t.getString("owner")));
                ListNBT members = t.getList("members", 8);
                for (int j = 0; j < members.size(); j++) r.members.add(UUID.fromString(members.getString(j)));
                CompoundNBT flags = t.getCompound("flags");
                for (RegionFlag f : RegionFlag.values()) if (flags.contains(f.id())) r.flags.put(f, flags.getBoolean(f.id()));
                regions.put(r.name.toLowerCase(Locale.ROOT), r);
            } catch (RuntimeException ignored) { }
        }
    }
    @Override public CompoundNBT save(CompoundNBT nbt) {
        ListNBT list = new ListNBT();
        for (Region r : regions.values()) {
            CompoundNBT t = new CompoundNBT(); t.putString("name", r.name); t.putString("dimension", r.dimension.toString()); t.putString("owner", r.owner.toString());
            t.putInt("minX", r.minX); t.putInt("minY", r.minY); t.putInt("minZ", r.minZ); t.putInt("maxX", r.maxX); t.putInt("maxY", r.maxY); t.putInt("maxZ", r.maxZ);
            ListNBT members = new ListNBT(); for (UUID id : r.members) members.add(StringNBT.valueOf(id.toString())); t.put("members", members);
            CompoundNBT flags = new CompoundNBT(); for (RegionFlag f : RegionFlag.values()) flags.putBoolean(f.id(), r.allows(f)); t.put("flags", flags);
            list.add(t);
        }
        nbt.put("regions", list); return nbt;
    }
}
