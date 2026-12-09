package org.ladysnake.effective;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.dynamicbuffer.DynamicBufferType;
import foundry.veil.platform.VeilEventPlatform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.passive.GlowSquidEntity;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.ladysnake.effective.gui.ParryScreen;
import org.ladysnake.effective.index.EffectiveAmbientConditions;
import org.ladysnake.effective.index.EffectiveLights;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.index.EffectiveSounds;
import org.ladysnake.effective.particle.EyesParticle;
import org.ladysnake.effective.particle.WillOWispParticle;
import org.ladysnake.effective.render.entity.model.SplashBottomModel;
import org.ladysnake.effective.render.entity.model.SplashBottomRimModel;
import org.ladysnake.effective.render.entity.model.SplashModel;
import org.ladysnake.effective.render.entity.model.SplashRimModel;
import org.ladysnake.effective.render.particle.SoftParticleRenderType;
import org.ladysnake.effective.render.transformer.EffectiveTransparencyFixPreProcessor;
import org.ladysnake.effective.world.RenderedHypnotizingEntities;
import org.ladysnake.effective.world.WaterfallCloudGenerators;
import org.ladysnake.satin.api.event.EntitiesPreRenderCallback;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedCoreShader;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;

import eu.midnightdust.lib.config.MidnightConfig;

import java.io.IOException;

@Mod(value = Effective.MODID, dist = Dist.CLIENT)
public class Effective {
	public static final String MODID = "effective";

	// rainbow shader for jeb glow squid
	public static final ManagedCoreShader RAINBOW_SHADER = ShaderEffectManager.getInstance().manageCoreShader(Effective.id("jeb"));
	private static final Uniform1f uniformSTimeJeb = RAINBOW_SHADER.findUniform1f("Time");

	// squid hypno shader
	private static final ManagedShaderEffect HYPNO_SHADER = ShaderEffectManager.getInstance()
		.manage(Effective.id("shaders/post/hypnotize.json"));
	private static final Uniform1f intensityHypno = HYPNO_SHADER.findUniform1f("Intensity");
	private static final Uniform1f sTimeHypno = HYPNO_SHADER.findUniform1f("STime");
	private static final Uniform1f rainbowHypno = HYPNO_SHADER.findUniform1f("Rainbow");
	private static int ticksJeb;

	// freeze frames for feedbacking
	public static int freezeFrames = -1;

	// particle types
	public static SimpleParticleType EYES;
	public static SimpleParticleType WILL_O_WISP;

	//	public static AllayTwinkleParticleType ALLAY_TWINKLE;
	// lodestone particles
//	public static LodestoneWorldParticleType PIXEL = new LodestoneWorldParticleType();
//	public static LodestoneWorldParticleType WISP = new LodestoneWorldParticleType();
//	public static FlameParticleType FLAME = new FlameParticleType();
//	public static FlameParticleType DRAGON_BREATH = new FlameParticleType();
//	public static FireflyParticleType FIREFLY = new FireflyParticleType();

	public static boolean isNightTime(World world) {
		return world.getSkyAngle(world.getTimeOfDay()) >= 0.25965086 && world.getSkyAngle(world.getTimeOfDay()) <= 0.7403491;
	}

	public static Identifier id(String string) {
		return Identifier.of(MODID, string);
	}

//	public static void wheresTheHamiltonProductMojangski(Quaternion one, Quaternion two) {
//		float f = one.x;
//		float g = one.y;
//		float h = one.z;
//		float id = one.w;
//		float j = two.x;
//		float k = two.y;
//		float l = two.z;
//		float m = two.w;
//		one.set(id * j + f * m + g * l - h * k, id * k - f * l + g * m + h * j, id * l + f * k - g * j + h * m, id * m - f * j - g * k - h * l);
//	}

	public Effective(IEventBus modBus, ModContainer modContainer) {
		modContainer.registerExtensionPoint(IConfigScreenFactory.class,
			(container, parent) -> MidnightConfig.getScreen(parent, MODID));
		modBus.addListener(this::onClientSetup);
		modBus.addListener(this::registerContent);
		modBus.addListener(this::registerParticleProviders);
		modBus.addListener(this::registerModelLayers);
		modBus.addListener(this::registerShaders);
		// events
		NeoForge.EVENT_BUS.addListener(this::onEndClientTick);
		NeoForge.EVENT_BUS.addListener(this::onLoggingOut);
	}

	private void onClientSetup(FMLClientSetupEvent event) {
		EffectiveAmbientConditions.initialize();

		// Enable Veil albedo buffer
		VeilEventPlatform.INSTANCE.onVeilRendererAvailable(veilRenderer -> {
			VeilRenderSystem.renderer().enableBuffers(Effective.id("albedo"), DynamicBufferType.ALBEDO);
		});

		// Load config
		EffectiveConfig.init(MODID, EffectiveConfig.class);

		// Initialize particles and systems
		EffectiveLights.initialize();

		// hypnotizing glow squids
		ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
			if (EffectiveConfig.shouldGlowSquidsHypnotize() && (!RenderedHypnotizingEntities.GLOWSQUIDS.isEmpty() || RenderedHypnotizingEntities.lockedIntensityTimer > 0 || RenderedHypnotizingEntities.lookIntensity > 0)) {
				double bestLookIntensity = 0;
				GlowSquidEntity bestSquid = null;

				for (GlowSquidEntity glowsquid : RenderedHypnotizingEntities.GLOWSQUIDS) {
					if (glowsquid.getPos().squaredDistanceTo(MinecraftClient.getInstance().player.getPos()) <= 49f) {
						Vec3d toSquid = glowsquid.getPos().subtract(MinecraftClient.getInstance().player.getPos()).normalize();
						double lookIntensity = toSquid.dotProduct(MinecraftClient.getInstance().player.getRotationVec(tickDelta)); // * 1 / Math.max(2, Math.sqrt(glowsquid.getPos().squaredDistanceTo(MinecraftClient.getInstance().player.getPos())) - 5f); // 1 = looking straight at squid
						if (lookIntensity > bestLookIntensity && MinecraftClient.getInstance().player.canSee(glowsquid)) {
							bestLookIntensity = lookIntensity;
							bestSquid = glowsquid;
						}
					}
				}

				RenderedHypnotizingEntities.lookIntensityGoal = bestLookIntensity;

				if (!MinecraftClient.getInstance().isPaused() && RenderedHypnotizingEntities.lockedIntensityTimer >= 0) {
					RenderedHypnotizingEntities.lookIntensityGoal = 1.0f;
					RenderedHypnotizingEntities.lookIntensity += 0.001f;
					RenderedHypnotizingEntities.lockedIntensityTimer--;
				}

				if (RenderedHypnotizingEntities.lookIntensity < RenderedHypnotizingEntities.lookIntensityGoal) {
					RenderedHypnotizingEntities.lookIntensity += 0.0005f;
				} else {
					RenderedHypnotizingEntities.lookIntensity -= 0.001f;
				}
				RenderedHypnotizingEntities.lookIntensity = MathHelper.clamp(RenderedHypnotizingEntities.lookIntensity, 0, 0.5f);

				if (bestSquid != null) {
					if (bestSquid.hasCustomName() && bestSquid.getCustomName().getString().equals("jeb_")) {
						rainbowHypno.set(1.0f);
					} else {
						rainbowHypno.set(0.0f);
					}
				}
				intensityHypno.set((float) Math.max(0, RenderedHypnotizingEntities.lookIntensity));
				sTimeHypno.set((MinecraftClient.getInstance().world.getTime() + tickDelta) / 20);
				HYPNO_SHADER.render(tickDelta);

				if (MinecraftClient.getInstance().player.age % 20 == 0 && !MinecraftClient.getInstance().isPaused()) {
					MinecraftClient.getInstance().player.playSound(SoundEvents.ENTITY_GLOW_SQUID_AMBIENT, (float) RenderedHypnotizingEntities.lookIntensity, (float) RenderedHypnotizingEntities.lookIntensity);
				}

				// look at squid
				if (EffectiveConfig.glowSquidHypnotize == EffectiveConfig.GlowSquidHypnoOptions.ATTRACT && bestSquid != null && !MinecraftClient.getInstance().isPaused()) {
					ClientPlayerEntity player = MinecraftClient.getInstance().player;

					Vec3d target = bestSquid.getPos();
					Vec3d vec3d = player.getPos();
					double d = target.x - vec3d.x;
					double e = target.y - vec3d.y - 1;
					double f = target.z - vec3d.z;
					double g = Math.sqrt(d * d + f * f);
					float currentPitch = MathHelper.wrapDegrees(player.getPitch(tickDelta));
					float currentYaw = MathHelper.wrapDegrees(player.getYaw(tickDelta));
					float desiredPitch = MathHelper.wrapDegrees((float) (-(MathHelper.atan2(e, g) * 57.2957763671875)));
					float desiredYaw = MathHelper.wrapDegrees((float) (MathHelper.atan2(f, d) * 57.2957763671875) - 90.0f);

					Vec2f rotationChange = new Vec2f(
						MathHelper.wrapDegrees(desiredPitch - currentPitch),
						MathHelper.wrapDegrees(desiredYaw - currentYaw)
					);

					Vec2f rotationStep = rotationChange.normalize().multiply((float) RenderedHypnotizingEntities.lookIntensity * 10f * (MathHelper.clamp(rotationChange.length(), 0, 10) / 10f));

					player.setPitch(player.getPitch(tickDelta) + rotationStep.x);
					player.setYaw(player.getYaw(tickDelta) + rotationStep.y);
				}

				RenderedHypnotizingEntities.GLOWSQUIDS.clear();
			}
		});

		// jeb rainbow glow squids
		EntitiesPreRenderCallback.EVENT.register((camera, frustum, tickDelta) -> uniformSTimeJeb.set((ticksJeb + tickDelta) * 0.05f));

		// Inject into the Vanilla particle shader to lower the transparency discard threshold
		VeilEventPlatform.INSTANCE.onVeilAddShaderProcessors((provider, registry) -> {
			registry.addPreprocessor(new EffectiveTransparencyFixPreProcessor(), false);
		});
	}

	private void registerContent(RegisterEvent event) {
		EffectiveParticles.register(event);
		EffectiveSounds.register(event);

		if (!event.getRegistryKey().equals(RegistryKeys.PARTICLE_TYPE)) {
			return;
		}

		// Particles
		EYES = new SimpleParticleType(true);
		event.register(RegistryKeys.PARTICLE_TYPE, Effective.id("eyes"), () -> EYES);
		WILL_O_WISP = new SimpleParticleType(true);
		event.register(RegistryKeys.PARTICLE_TYPE, Effective.id("will_o_wisp"), () -> WILL_O_WISP);

		// lodestone particles
//		ALLAY_TWINKLE = Registry.register(Registries.PARTICLE_TYPE, Effective.id("allay_twinkle"), new AllayTwinkleParticleType());
//		ParticleFactoryRegistry.getInstance().register(ALLAY_TWINKLE, AllayTwinkleParticleType.Factory::new);
//		ParticleFactoryRegistry.getInstance().register(PIXEL, LodestoneWorldParticleType.Factory::new);
//		PIXEL = Registry.register(Registries.PARTICLE_TYPE, Effective.id("pixel"), PIXEL);
//		ParticleFactoryRegistry.getInstance().register(WISP, LodestoneWorldParticleType.Factory::new);
//		WISP = Registry.register(Registries.PARTICLE_TYPE, Effective.id("wisp"), WISP);
//		ParticleFactoryRegistry.getInstance().register(FLAME, FlameParticleType.Factory::new);
//		FLAME = Registry.register(Registries.PARTICLE_TYPE, Effective.id("flame"), FLAME);
//		ParticleFactoryRegistry.getInstance().register(DRAGON_BREATH, FlameParticleType.Factory::new);
//		DRAGON_BREATH = Registry.register(Registries.PARTICLE_TYPE, Effective.id("dragon_breath"), DRAGON_BREATH);
//		ParticleFactoryRegistry.getInstance().register(FIREFLY, FireflyParticleType.Factory::new);
//		FIREFLY = Registry.register(Registries.PARTICLE_TYPE, Effective.id("firefly"), FIREFLY);
	}

	private void registerParticleProviders(RegisterParticleProvidersEvent event) {
		EffectiveParticles.registerFactories(event);

		event.registerSpriteSet(EYES, EyesParticle.Factory::new);
		event.registerSpriteSet(WILL_O_WISP, spriteSet -> new WillOWispParticle.Factory(spriteSet, Effective.id("textures/entity/will_o_wisp.png"), 0.1f, 0.75f, 1.0f, 0.0f, 0.1f, 1.0f));
	}

	private void registerModelLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		// Register splash model layers
		event.registerLayerDefinition(SplashModel.MODEL_LAYER, SplashModel::getTexturedModelData);
		event.registerLayerDefinition(SplashBottomModel.MODEL_LAYER, SplashBottomModel::getTexturedModelData);
		event.registerLayerDefinition(SplashRimModel.MODEL_LAYER, SplashRimModel::getTexturedModelData);
		event.registerLayerDefinition(SplashBottomRimModel.MODEL_LAYER, SplashBottomRimModel::getTexturedModelData);
	}

	private void registerShaders(RegisterShadersEvent event) {
		// register soft particle shader
		try {
			event.registerShader(new ShaderProgram(event.getResourceProvider(), Effective.id("soft_particle").toString(), VertexFormats.POSITION_TEXTURE_COLOR_LIGHT), SoftParticleRenderType::loadShader);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private void onEndClientTick(ClientTickEvent.Post event) {
		MinecraftClient client = MinecraftClient.getInstance();

		WaterfallCloudGenerators.tick();
		ticksJeb++;

		// tick freeze frames for feedbacking
		if (freezeFrames > 0) {
			freezeFrames--;

			boolean bl = client.isIntegratedServerRunning() && !client.getServer().isRemote();
			if (bl) {
				client.setScreen(new ParryScreen());
			}
		} else if (freezeFrames == 0) {
			client.setScreen(null);
			freezeFrames = -1;
		}
	}

	private void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		WaterfallCloudGenerators.generators.clear();
		WaterfallCloudGenerators.particlesToSpawn.clear();
	}
}
