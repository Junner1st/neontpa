package ihh.neotpa;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NeoTPAConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue COUNTDOWN_SECONDS;
    public static final ModConfigSpec.BooleanValue ALLOW_CROSS_DIMENSIONS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        COUNTDOWN_SECONDS = builder
                .comment("Seconds between accepting a teleport request and teleporting.")
                .defineInRange("countdownSeconds", 3, 1, 300);
        ALLOW_CROSS_DIMENSIONS = builder
                .comment("Allow teleport requests between players in different dimensions.")
                .define("allowCrossDimensions", true);
        SPEC = builder.build();
    }

    private NeoTPAConfig() {}
}
