package org.ladysnake.effective.index;

import net.minecraft.particle.ParticleType;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.particle.*;
import org.ladysnake.effective.particle.types.SplashParticleType;

import java.util.LinkedHashMap;
import java.util.Map;

public interface EffectiveParticles {

	Map<ParticleType<?>, Identifier> PARTICLES = new LinkedHashMap<>();

	SplashParticleType SPLASH = create("splash", new SplashParticleType(true));
	SplashParticleType GLOW_SPLASH = create("glow_splash", new SplashParticleType(true));
	SimpleParticleType DROPLET = create("droplet", new SimpleParticleType(true));
	SimpleParticleType GLOW_DROPLET = create("glow_droplet", new SimpleParticleType(true));
	SimpleParticleType RIPPLE = create("ripple", new SimpleParticleType(true));
	SimpleParticleType GLOW_RIPPLE = create("glow_ripple", new SimpleParticleType(true));
	SimpleParticleType BUBBLE = create("bubble", new SimpleParticleType(true));
	SimpleParticleType END_BUBBLE = create("end_bubble", new SimpleParticleType(true));
	SimpleParticleType CASCADE = create("cascade", new SimpleParticleType(true));
	SimpleParticleType GLOW_CASCADE = create("glow_cascade", new SimpleParticleType(true));
	SimpleParticleType MIST = create("mist", new SimpleParticleType(true));
	SimpleParticleType CHORUS_PETAL = create("chorus_petal", new SimpleParticleType(true));
	SimpleParticleType FIREFLY = create("firefly", new SimpleParticleType(true));

	static void register(RegisterEvent event) {
		PARTICLES.forEach((particle, id) -> event.register(RegistryKeys.PARTICLE_TYPE, id, () -> particle));
	}

	private static <T extends ParticleType<?>> T create(String name, T particle) {
		PARTICLES.put(particle, Effective.id(name));
		return particle;
	}

	static void registerFactories(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(SPLASH, SplashParticle.Factory::new);
		event.registerSpriteSet(GLOW_SPLASH, GlowSplashParticle.Factory::new);
		event.registerSpriteSet(DROPLET, DropletParticle.Factory::new);
		event.registerSpriteSet(GLOW_DROPLET, GlowDropletParticle.Factory::new);
		event.registerSpriteSet(RIPPLE, RippleParticle.Factory::new);
		event.registerSpriteSet(GLOW_RIPPLE, GlowRippleParticle.Factory::new);
		event.registerSpriteSet(BUBBLE, BubbleParticle.Factory::new);
		event.registerSpriteSet(END_BUBBLE, EndBubbleParticle.Factory::new);
		event.registerSpriteSet(CASCADE, CascadeParticle.Factory::new);
		event.registerSpriteSet(GLOW_CASCADE, GlowCascadeParticle.Factory::new);
		event.registerSpriteSet(MIST, MistParticle.Factory::new);
		event.registerSpriteSet(CHORUS_PETAL, ChorusPetalParticle.Factory::new);
		event.registerSpriteSet(FIREFLY, FireflyParticle.Factory::new);
	}
}
