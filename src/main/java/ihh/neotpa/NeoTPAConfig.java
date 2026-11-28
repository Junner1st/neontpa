package ihh.neotpa;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NeoTPAConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue COUNTDOWN_SECONDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        COUNTDOWN_SECONDS = builder
                .comment("Seconds between accepting a teleport request and teleporting.")
                .defineInRange("countdownSeconds", 3, 1, 300);
        SPEC = builder.build();
    }

    private NeoTPAConfig() {}
}
