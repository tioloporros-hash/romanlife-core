package es.romanlife.core.protection.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ProtectionConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue ADMIN_PERMISSION_LEVEL;
    public static final ForgeConfigSpec.IntValue HAMMER_PERMISSION_LEVEL;
    public static final ForgeConfigSpec.BooleanValue MEMBERS_CAN_BUILD;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_PVP;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_BUILD;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_CHEST_ACCESS;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_INTERACT;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_MOB_SPAWNING;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_FIRE_SPREAD;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_EXPLOSIONS;
    public static final ForgeConfigSpec.BooleanValue DEFAULT_MOB_DAMAGE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("permissions");
        ADMIN_PERMISSION_LEVEL = b.comment("Permission level required for region administration (0-4). Enforce operator-only use by keeping this at 2 or higher.").defineInRange("adminPermissionLevel", 2, 0, 4);
        HAMMER_PERMISSION_LEVEL = b.comment("Permission level required to obtain or use the MARTILLO.").defineInRange("hammerPermissionLevel", 2, 0, 4);
        MEMBERS_CAN_BUILD = b.comment("Whether region members may build when the build flag is enabled.").define("membersCanBuild", true);
        b.pop();
        b.push("defaultFlags");
        DEFAULT_PVP = b.define("pvp", false);
        DEFAULT_BUILD = b.define("build", false);
        DEFAULT_CHEST_ACCESS = b.define("chest-access", false);
        DEFAULT_INTERACT = b.define("interact", false);
        DEFAULT_MOB_SPAWNING = b.define("mob-spawning", true);
        DEFAULT_FIRE_SPREAD = b.define("fire-spread", true);
        DEFAULT_EXPLOSIONS = b.define("explosions", true);
        DEFAULT_MOB_DAMAGE = b.define("mob-damage", true);
        b.pop();
        SPEC = b.build();
    }
    private ProtectionConfig() {}
}
