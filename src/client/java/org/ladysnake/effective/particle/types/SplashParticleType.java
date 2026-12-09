package org.ladysnake.effective.particle.types;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.SimpleParticleType;
import org.ladysnake.effective.particle.contracts.SplashParticleInitialData;

public class SplashParticleType extends SimpleParticleType {
	public SplashParticleInitialData initialData;

	public SplashParticleType(boolean alwaysShow) {
		super(alwaysShow);
	}

	public ParticleEffect setData(SplashParticleInitialData target) {
		this.initialData = target;
		return this;
	}
}
