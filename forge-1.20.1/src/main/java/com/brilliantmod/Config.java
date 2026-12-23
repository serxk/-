package com.brilliantmod;

import java.util.Collections;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

/** Server config: world/serverconfig/brilliantmod-server.toml, synced to clients by Forge. */
public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue TRADING;
    public static final ForgeConfigSpec.BooleanValue WANDERING;
    public static final ForgeConfigSpec.IntValue RATE;
    public static final ForgeConfigSpec.IntValue MAX_STACK;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        TRADING = b.comment("Alternative Brilliant trades").define("alternativeTrades", true);
        WANDERING = b.comment("Brilliant trades for wandering traders").define("wanderingTraderTrades", true);
        RATE = b.comment("Brilliants per 1 emerald").defineInRange("brilliantsPerEmerald", 2, 1, 64);
        MAX_STACK = b.comment("Max Brilliant stack size").defineInRange("maxStackSize", 64, 1, 64);
        DISABLED = b.comment("Professions without Brilliant trades, e.g. [\"minecraft:librarian\"]")
                .defineList("disabledProfessions", Collections.<String>emptyList(), o -> o instanceof String);
        SPEC = b.build();
    }

    static int maxStack() {
        return SPEC.isLoaded() ? MAX_STACK.get() : 64;
    }

    private Config() {
    }
}
