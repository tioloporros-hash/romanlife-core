package es.romanlife.core.protection;

public enum RegionFlag {
    PVP("pvp"), BUILD("build"), CHEST_ACCESS("chest-access"), INTERACT("interact"),
    MOB_SPAWNING("mob-spawning"), FIRE_SPREAD("fire-spread"), EXPLOSIONS("explosions"), MOB_DAMAGE("mob-damage");
    private final String id;
    RegionFlag(String id) { this.id = id; }
    public String id() { return id; }
    public static RegionFlag fromId(String id) {
        for (RegionFlag flag : values()) if (flag.id.equalsIgnoreCase(id)) return flag;
        return null;
    }
}
