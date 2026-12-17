package es.romanlife.core.protection;

import java.util.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;

public final class Region {
    public final String name;
    public final ResourceLocation dimension;
    public final int minX, minY, minZ, maxX, maxY, maxZ;
    public UUID owner;
    public final Set<UUID> members = new HashSet<>();
    public final EnumMap<RegionFlag, Boolean> flags = new EnumMap<>(RegionFlag.class);

    public Region(String name, ResourceLocation dimension, BlockPos a, BlockPos b, UUID owner) {
        this.name = name; this.dimension = dimension; this.owner = owner;
        minX = Math.min(a.getX(), b.getX()); minY = Math.min(a.getY(), b.getY()); minZ = Math.min(a.getZ(), b.getZ());
        maxX = Math.max(a.getX(), b.getX()); maxY = Math.max(a.getY(), b.getY()); maxZ = Math.max(a.getZ(), b.getZ());
        for (RegionFlag f : RegionFlag.values()) flags.put(f, defaultValue(f));
    }
    private static boolean defaultValue(RegionFlag f) {
        switch (f) {
            case PVP: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_PVP.get();
            case BUILD: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_BUILD.get();
            case CHEST_ACCESS: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_CHEST_ACCESS.get();
            case INTERACT: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_INTERACT.get();
            case MOB_SPAWNING: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_MOB_SPAWNING.get();
            case FIRE_SPREAD: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_FIRE_SPREAD.get();
            case EXPLOSIONS: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_EXPLOSIONS.get();
            default: return es.romanlife.core.protection.config.ProtectionConfig.DEFAULT_MOB_DAMAGE.get();
        }
    }
    public boolean contains(ResourceLocation dim, BlockPos pos) {
        return dimension.equals(dim) && pos.getX() >= minX && pos.getX() <= maxX && pos.getY() >= minY && pos.getY() <= maxY && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }
    public boolean overlaps(Region other) {
        return dimension.equals(other.dimension) && minX <= other.maxX && maxX >= other.minX && minY <= other.maxY && maxY >= other.minY && minZ <= other.maxZ && maxZ >= other.minZ;
    }
    public boolean allows(RegionFlag flag) { return Boolean.TRUE.equals(flags.get(flag)); }
    public boolean isMember(UUID id) { return owner.equals(id) || members.contains(id); }
}
