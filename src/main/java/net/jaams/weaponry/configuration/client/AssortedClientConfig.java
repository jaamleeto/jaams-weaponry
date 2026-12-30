package net.jaams.weaponry.configuration.client;

import net.jaams.weaponry.util.ModEnums;
import net.minecraftforge.common.ForgeConfigSpec;

public class AssortedClientConfig {
    public static ForgeConfigSpec.BooleanValue WHIRLING_STRIKE_ARM_ANIMATION;

    public static ForgeConfigSpec.BooleanValue SLASH_ASSAULT_ANIMATION;
    public static ForgeConfigSpec.BooleanValue PIERCING_ASSAULT_ANIMATION;
    public static ForgeConfigSpec.BooleanValue ASSAULT_FIRST_PERSON;
    public static ForgeConfigSpec.BooleanValue ASSAULT_THIRD_PERSON;
    public static ForgeConfigSpec.DoubleValue ASSAULT_ANIMATION_POWER;

    public static ForgeConfigSpec.EnumValue<ModEnums.PunchyAnimations> PUNCHY_ANIMATIONS;
    public static ForgeConfigSpec.BooleanValue PUNCHY_SUPPORT_HAND;
    public static ForgeConfigSpec.BooleanValue PUNCHY_CHARGE_ANIMATIONS;
    public static ForgeConfigSpec.BooleanValue PUNCHY_BOW_ANIMATIONS;
    public static ForgeConfigSpec.DoubleValue PUNCHY_REVERSE_DAGGER_LIFT;
    public static ForgeConfigSpec.DoubleValue PUNCHY_SPEAR_DROP;

    public static void register(ForgeConfigSpec.Builder builder) {
        builder.push("Assorted Client Handler");
        builder.push("Custom Animations Handler");
        builder.push("Item Traits Animations");
        builder.push("Whirling Strike");
        WHIRLING_STRIKE_ARM_ANIMATION = builder
                .comment("Enable or disable the whirling strike arm animation in third person")
                .define("Whirling Strike Arm Animation", true);
        builder.pop();
        builder.push("Slash Assault");
        SLASH_ASSAULT_ANIMATION = builder
                .comment("Enable or disable the slash assault animation, for the charge and for the attack. When disabled, the arm just swings")
                .define("Slash Assault Animation", true);
        builder.pop();
        builder.push("Piercing Assault");
        PIERCING_ASSAULT_ANIMATION = builder
                .comment("Enable or disable the piercing assault animation, for the charge and for the attack. When disabled, the arm just swings")
                .define("Piercing Assault Animation", true);
        builder.pop();
        builder.push("Assaults");
        ASSAULT_FIRST_PERSON = builder.comment("Show the slash and piercing assault animations in first person")
                .define("Assault First Person Animation", true);
        ASSAULT_THIRD_PERSON = builder.comment("Show the slash and piercing assault animations in third person")
                .define("Assault Third Person Animation", true);
        ASSAULT_ANIMATION_POWER = builder.comment("Multiplies how much the body and the view move in the assaults")
                .defineInRange("Assault Animation Power", 1.0, 0.0, 2.0);
        builder.pop();
        builder.pop();
        builder.push("Gun System Animations");
        GunSystemClientConfig.GUN_COOLDOWN_FIRST_PERSON_ANIMATION = builder
                .comment("Enable or disable the first person cooldown animation for guns")
                .define("Gun Cooldown First Person Animation", true);
        GunSystemClientConfig.GUN_COOLDOWN_THIRD_PERSON_ANIMATION = builder
                .comment("When disabled the arm keeps the normal stance while the gun is on cooldown")
                .define("Gun Cooldown Third Person Animation", false);
        builder.pop();
        builder.pop();
        builder.push("Punchy Compatibility");
        PUNCHY_ANIMATIONS = builder
                .comment("How guns and assaults are animated in first person with Punchy! installed: PUNCHY_ARMS (moves its arms, with Punchy! 3.2 or later), MINECRAFT_HANDS (the item is drawn without the arm, with 3.1 or later) or OFF (only Punchy!'s own animations)")
                .defineEnum("Punchy Animations", ModEnums.PunchyAnimations.PUNCHY_ARMS);
        PUNCHY_SUPPORT_HAND = builder
                .comment("Whether the empty hand of Punchy! holds the shotguns and other long guns too")
                .define("Punchy Support Hand", true);
        PUNCHY_CHARGE_ANIMATIONS = builder
                .comment("Whether this mod poses the arms of Punchy! while they charge a throwable weapon or a slingshot")
                .define("Punchy Charge Animations", true);
        PUNCHY_BOW_ANIMATIONS = builder
                .comment("Whether this mod poses the arms of Punchy! while they draw its bows and crossbows")
                .define("Punchy Bow Animations", true);
        PUNCHY_REVERSE_DAGGER_LIFT = builder
                .comment("How much higher the arm of Punchy! is with a reverse dagger, in blocks, so its blade can be seen")
                .defineInRange("Punchy Reverse Dagger Lift", 0.26, 0.0, 1.0);
        PUNCHY_SPEAR_DROP = builder
                .comment("How much lower the hand of Punchy! holds the spears, in blocks, so their point can be seen")
                .defineInRange("Punchy Spear Drop", 0.55, 0.0, 1.5);
        builder.pop();
        GunSystemClientConfig.register(builder);
        builder.pop();
    }
}
