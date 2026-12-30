package net.jaams.weaponry.configuration.client;

import net.minecraftforge.common.ForgeConfigSpec;

public class CameraEffectsConfig {
	public static ForgeConfigSpec.BooleanValue SHAKE;
	public static ForgeConfigSpec.DoubleValue RECOIL_STRENGTH;
	public static ForgeConfigSpec.DoubleValue RECOIL_RECOVERY;
	public static ForgeConfigSpec.DoubleValue RECOIL_SIDEWAYS;
	public static ForgeConfigSpec.DoubleValue CAMERA_KICK;

	public static void register(ForgeConfigSpec.Builder builder) {
		builder.push("Camera Effects Handler");
		SHAKE = builder.comment("Enable or disable screen shake effects on certain actions (explosions, heavy hits, etc.)").define("Screen Shake", true);
		RECOIL_STRENGTH = builder.comment("Multiplies how far guns, bows and crossbows push the aim up. The base value of each one is its X rotation recoil. Sneaking reduces it. 0 disables it")
				.defineInRange("Recoil Strength", 1.6, 0.0, 10.0);
		RECOIL_RECOVERY = builder.comment("Part of the recoil that comes back by itself: 0 leaves the aim up, 1 returns it to where it was").defineInRange("Recoil Recovery", 0.65, 0.0, 1.0);
		RECOIL_SIDEWAYS = builder.comment("Random sideways recoil, as a part of the upward one").defineInRange("Recoil Sideways", 0.35, 0.0, 2.0);
		CAMERA_KICK = builder.comment("Strength of the camera kick of shots and assaults. It never moves the aim. 0 disables it").defineInRange("Camera Kick", 1.0, 0.0, 5.0);
		builder.pop();
	}
}
