package org.ladysnake.effective.cosmetics;

import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.settings.SpawnSettings;
import org.ladysnake.effective.cosmetics.data.AuraData;
import org.ladysnake.effective.cosmetics.data.OverheadData;
import org.ladysnake.effective.cosmetics.data.PlayerCosmeticData;
import org.ladysnake.effective.cosmetics.particle.aura.*;
import org.ladysnake.effective.cosmetics.particle.pet.*;
import org.ladysnake.effective.cosmetics.render.entity.feature.OverheadFeatureRenderer;
import org.ladysnake.effective.cosmetics.render.entity.model.hat.*;
import org.ladysnake.effective.cosmetics.render.entity.model.pet.LanternModel;
import org.ladysnake.effective.cosmetics.render.entity.model.pet.PrideHeartModel;
import org.ladysnake.effective.cosmetics.render.entity.model.pet.WillOWispModel;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Mod(value = Effective.MODID, dist = Dist.CLIENT)
public class EffectiveCosmetics {
	public static final String MODID = "effective_cosmetics";

	// illuminations constants
	public static final int EYES_VANISHING_DISTANCE = 5;
	public static final Gson COSMETICS_GSON = new GsonBuilder().registerTypeAdapter(PlayerCosmeticData.class, new PlayerCosmeticDataParser()).create();

	// register overhead models
	static final Type COSMETIC_SELECT_TYPE = new TypeToken<Map<UUID, PlayerCosmeticData>>() {
	}.getType();

	// illuminations cosmetics
	private static final String COSMETICS_URL = "https://doctor4t.ladysnake.org/illuminations-data";
	public static ImmutableMap<String, AuraData> AURAS_DATA;
	public static ImmutableMap<String, SimpleParticleType> PETS_DATA;
	public static ImmutableMap<String, OverheadData> OVERHEADS_DATA;

	// auras
	public static SimpleParticleType TWILIGHT_AURA;
	public static SimpleParticleType GHOSTLY_AURA;
	public static SimpleParticleType CHORUS_AURA;
	public static SimpleParticleType AUTUMN_LEAVES_AURA;
	public static SimpleParticleType SCULK_TENDRIL_AURA;
	public static SimpleParticleType SHADOWBRINGER_AURA;
	public static SimpleParticleType GOLDENROD_AURA;
	public static SimpleParticleType CONFETTI_AURA;
	public static SimpleParticleType PRISMATIC_CONFETTI_AURA;
	public static SimpleParticleType PRISMARINE_AURA;

	// pets
	public static SimpleParticleType PRIDE_PET;
	public static SimpleParticleType GAY_PRIDE_PET;
	public static SimpleParticleType TRANS_PRIDE_PET;
	public static SimpleParticleType JACKO_PET;
	public static SimpleParticleType LESBIAN_PRIDE_PET;
	public static SimpleParticleType BI_PRIDE_PET;
	public static SimpleParticleType ACE_PRIDE_PET;
	public static SimpleParticleType NB_PRIDE_PET;
	public static SimpleParticleType INTERSEX_PRIDE_PET;
	public static SimpleParticleType ARO_PRIDE_PET;
	public static SimpleParticleType PAN_PRIDE_PET;
	public static SimpleParticleType AGENDER_PRIDE_PET;
	public static SimpleParticleType GENDERFLUID_PRIDE_PET;
	public static SimpleParticleType WILL_O_WISP_PET;
	public static SimpleParticleType DISSOLUTION_WISP_PET;
	public static SimpleParticleType PUMPKIN_SPIRIT_PET;
	public static SimpleParticleType POLTERGEIST_PET;
	public static SimpleParticleType LANTERN_PET;
	public static SimpleParticleType SOUL_LANTERN_PET;
	public static SimpleParticleType CRYING_LANTERN_PET;
	public static SimpleParticleType SOOTHING_LANTERN_PET;

	private static Map<UUID, PlayerCosmeticData> PLAYER_COSMETICS = Collections.emptyMap();

	public static @Nullable PlayerCosmeticData getCosmeticData(PlayerEntity player) {
		return PLAYER_COSMETICS.get(player.getUuid());
	}

	public static void loadPlayerCosmetics() {
		// get illuminations player cosmetics
		CompletableFuture.supplyAsync(() -> {
			try (Reader reader = new InputStreamReader(new URL(COSMETICS_URL).openStream())) {
				return COSMETICS_GSON.<Map<UUID, PlayerCosmeticData>>fromJson(reader, COSMETIC_SELECT_TYPE);
			} catch (IOException exception) {
				exception.printStackTrace();
			}

			return null;
		}).exceptionally(throwable -> {
			throwable.printStackTrace();
			return null;
		}).thenAcceptAsync(playerData -> {
			if (playerData != null) {
				PLAYER_COSMETICS = playerData;
			} else {
				PLAYER_COSMETICS = Collections.emptyMap();
			}
		}, MinecraftClient.getInstance());
	}

	public EffectiveCosmetics(IEventBus modBus) {
		modBus.addListener(this::registerContent);
		modBus.addListener(this::registerParticleProviders);
		modBus.addListener(this::registerModelLayers);
		modBus.addListener(this::registerFeatureRenderers);
		modBus.addListener(this::onClientSetup);
	}

	private void registerContent(RegisterEvent event) {
		if (!event.getRegistryKey().equals(RegistryKeys.PARTICLE_TYPE)) {
			return;
		}

		// aura particles
		TWILIGHT_AURA = register(event, "twilight_aura");
		GHOSTLY_AURA = register(event, "ghostly_aura");
		CHORUS_AURA = register(event, "chorus_aura");
		AUTUMN_LEAVES_AURA = register(event, "autumn_leaves");
		SCULK_TENDRIL_AURA = register(event, "sculk_tendril");
		SHADOWBRINGER_AURA = register(event, "shadowbringer_aura");
		GOLDENROD_AURA = register(event, "goldenrod");
		CONFETTI_AURA = register(event, "confetti");
		PRISMATIC_CONFETTI_AURA = register(event, "prismatic_confetti");
		PRISMARINE_AURA = register(event, "prismarine_aura");

        /*
                PRIDE PETS
         */
		PRIDE_PET = register(event, "pride_pet");
		GAY_PRIDE_PET = register(event, "gay_pride_pet");
		TRANS_PRIDE_PET = register(event, "trans_pride_pet");
		LESBIAN_PRIDE_PET = register(event, "lesbian_pride_pet");
		BI_PRIDE_PET = register(event, "bi_pride_pet");
		ACE_PRIDE_PET = register(event, "ace_pride_pet");
		NB_PRIDE_PET = register(event, "nb_pride_pet");
		INTERSEX_PRIDE_PET = register(event, "intersex_pride_pet");
		ARO_PRIDE_PET = register(event, "aro_pride_pet");
		PAN_PRIDE_PET = register(event, "pan_pride_pet");
		AGENDER_PRIDE_PET = register(event, "agender_pride_pet");
		GENDERFLUID_PRIDE_PET = register(event, "genderfluid_pride_pet");

        /*
                WILL O' WISP PETS
         */
		WILL_O_WISP_PET = register(event, "will_o_wisp_pet");
		DISSOLUTION_WISP_PET = register(event, "dissolution_wisp_pet");

        /*
                SPOOKY PETS
         */
		JACKO_PET = register(event, "jacko_pet");
		PUMPKIN_SPIRIT_PET = register(event, "pumpkin_spirit_pet");
		POLTERGEIST_PET = register(event, "poltergeist_pet");
		LANTERN_PET = register(event, "lantern_pet");
		SOUL_LANTERN_PET = register(event, "soul_lantern_pet");
		CRYING_LANTERN_PET = register(event, "crying_lantern_pet");
		SOOTHING_LANTERN_PET = register(event, "soothing_lantern_pet");
	}

	private static SimpleParticleType register(RegisterEvent event, String name) {
		SimpleParticleType type = new SimpleParticleType(true);
		event.register(RegistryKeys.PARTICLE_TYPE, Identifier.of(MODID, name), () -> type);
		return type;
	}

	private void registerParticleProviders(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(TWILIGHT_AURA, TwilightLegacyFireflyParticle.DefaultFactory::new);
		event.registerSpriteSet(GHOSTLY_AURA, GhostlyAuraParticle.DefaultFactory::new);
		event.registerSpriteSet(CHORUS_AURA, ChorusAuraParticle.DefaultFactory::new);
		event.registerSpriteSet(AUTUMN_LEAVES_AURA, AutumnLeavesParticle.DefaultFactory::new);
		event.registerSpriteSet(SCULK_TENDRIL_AURA, SculkTendrilParticle.DefaultFactory::new);
		event.registerSpriteSet(SHADOWBRINGER_AURA, ShadowbringerParticle.DefaultFactory::new);
		event.registerSpriteSet(GOLDENROD_AURA, GoldenrodAuraParticle.DefaultFactory::new);
		event.registerSpriteSet(CONFETTI_AURA, ConfettiParticle.DefaultFactory::new);
		event.registerSpriteSet(PRISMATIC_CONFETTI_AURA, PrismaticConfettiParticle.DefaultFactory::new);
		event.registerSpriteSet(PRISMARINE_AURA, PrismarineAuraParticle.DefaultFactory::new);

		event.registerSpriteSet(PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(GAY_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/gay_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(TRANS_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/trans_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(LESBIAN_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/lesbian_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(BI_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/bi_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(ACE_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/ace_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(NB_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/nb_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(INTERSEX_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/intersex_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(ARO_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/aro_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(PAN_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/pan_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(AGENDER_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/agender_pride_heart.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(GENDERFLUID_PRIDE_PET, spriteSet -> new PrideHeartParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/genderfluid_pride_heart.png"), 1.0f, 1.0f, 1.0f));

		event.registerSpriteSet(WILL_O_WISP_PET, spriteSet -> new PlayerWispParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/will_o_wisp.png"), 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(DISSOLUTION_WISP_PET, PetParticle.DefaultFactory::new);

		event.registerSpriteSet(JACKO_PET, JackoParticle.DefaultFactory::new);
		event.registerSpriteSet(PUMPKIN_SPIRIT_PET, spriteSet -> new PlayerWispParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/pumpkin_spirit.png"), 1.0f, 0.95f, 0.0f, 0.0f, -0.03f, 0.0f));
		event.registerSpriteSet(POLTERGEIST_PET, spriteSet -> new PlayerWispParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/poltergeist.png"), 1.0f, 1.0f, 1.0f, 0f, 0f, 0f));
		event.registerSpriteSet(LANTERN_PET, spriteSet -> new PlayerLanternParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/lantern.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(SOUL_LANTERN_PET, spriteSet -> new PlayerLanternParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/soul_lantern.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(CRYING_LANTERN_PET, spriteSet -> new PlayerLanternParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/crying_lantern.png"), 1.0f, 1.0f, 1.0f));
		event.registerSpriteSet(SOOTHING_LANTERN_PET, spriteSet -> new PlayerLanternParticle.DefaultFactory(spriteSet, Identifier.of(MODID, "textures/entity/soothing_lantern.png"), 1.0f, 1.0f, 1.0f));
	}

	private void registerModelLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		// register model layers
		event.registerLayerDefinition(CrownModel.MODEL_LAYER, CrownModel::getTexturedModelData);
		event.registerLayerDefinition(HornsModel.MODEL_LAYER, HornsModel::getTexturedModelData);
		event.registerLayerDefinition(HaloModel.MODEL_LAYER, HaloModel::getTexturedModelData);
		event.registerLayerDefinition(TiaraModel.MODEL_LAYER, TiaraModel::getTexturedModelData);
		event.registerLayerDefinition(VoidheartTiaraModel.MODEL_LAYER, VoidheartTiaraModel::getTexturedModelData);
		event.registerLayerDefinition(WreathModel.MODEL_LAYER, WreathModel::getTexturedModelData);
		event.registerLayerDefinition(WillOWispModel.MODEL_LAYER, WillOWispModel::getTexturedModelData);
		event.registerLayerDefinition(LanternModel.MODEL_LAYER, LanternModel::getTexturedModelData);
		event.registerLayerDefinition(PrideHeartModel.MODEL_LAYER, PrideHeartModel::getTexturedModelData);
	}

	private void registerFeatureRenderers(EntityRenderersEvent.AddLayers event) {
        /*
                CROWNS FEATURE RENDERER REGISTRATION
         */
		for (var skin : event.getSkins()) {
			PlayerEntityRenderer renderer = event.getSkin(skin);
			renderer.addFeature(new OverheadFeatureRenderer(renderer, event.getContext()));
		}
	}

	private void onClientSetup(FMLClientSetupEvent event) {
		// get illuminations player cosmetics
		loadPlayerCosmetics();

        /*
             Aura matching and spawn chances + overhead matching + crown matching
             Currently set to default aura settings.
             Uncomment settings related to auras in Config.java and change getDefaultAuraSettings to getAuraSettings to restore.
         */
		AURAS_DATA = ImmutableMap.<String, AuraData>builder()
			.put("twilight", new AuraData(TWILIGHT_AURA, () -> SpawnSettings.AURAS.get("twilight")))
			.put("ghostly", new AuraData(GHOSTLY_AURA, () -> SpawnSettings.AURAS.get("ghostly")))
			.put("chorus", new AuraData(CHORUS_AURA, () -> SpawnSettings.AURAS.get("chorus")))
			.put("autumn_leaves", new AuraData(AUTUMN_LEAVES_AURA, () -> SpawnSettings.AURAS.get("autumn_leaves")))
			.put("sculk_tendrils", new AuraData(SCULK_TENDRIL_AURA, () -> SpawnSettings.AURAS.get("sculk_tendrils")))
			.put("shadowbringer_soul", new AuraData(SHADOWBRINGER_AURA, () -> SpawnSettings.AURAS.get("shadowbringer_soul")))
			.put("goldenrod", new AuraData(GOLDENROD_AURA, () -> SpawnSettings.AURAS.get("goldenrod")))
			.put("confetti", new AuraData(CONFETTI_AURA, () -> SpawnSettings.AURAS.get("confetti")))
			.put("prismatic_confetti", new AuraData(PRISMATIC_CONFETTI_AURA, () -> SpawnSettings.AURAS.get("prismatic_confetti")))
			.put("prismarine", new AuraData(PRISMARINE_AURA, () -> SpawnSettings.AURAS.get("prismarine")))
			.build();

		OVERHEADS_DATA = ImmutableMap.<String, OverheadData>builder()
			.put("solar_crown", new OverheadData(CrownModel::new, "solar_crown"))
			.put("frost_crown", new OverheadData(CrownModel::new, "frost_crown"))
			.put("pyro_crown", new OverheadData(CrownModel::new, "pyro_crown"))
			.put("chorus_crown", new OverheadData(CrownModel::new, "chorus_crown"))
			.put("bloodfiend_crown", new OverheadData(CrownModel::new, "bloodfiend_crown"))
			.put("dreadlich_crown", new OverheadData(CrownModel::new, "dreadlich_crown"))
			.put("mooncult_crown", new OverheadData(CrownModel::new, "mooncult_crown"))
			.put("deepsculk_horns", new OverheadData(HornsModel::new, "deepsculk_horns"))
			.put("springfae_horns", new OverheadData(HornsModel::new, "springfae_horns"))
			.put("voidheart_tiara", new OverheadData(VoidheartTiaraModel::new, "voidheart_tiara"))
			.put("worldweaver_halo", new OverheadData(HaloModel::new, "worldweaver_halo"))
			.put("summerbreeze_wreath", new OverheadData(WreathModel::new, "summerbreeze_wreath"))
			.put("glowsquid_cult_crown", new OverheadData(TiaraModel::new, "glowsquid_cult_crown"))
			.put("timeaspect_cult_crown", new OverheadData(TiaraModel::new, "timeaspect_cult_crown"))
			.put("prismarine_crown", new OverheadData(CrownModel::new, "prismarine_crown"))
			.build();

		PETS_DATA = ImmutableMap.<String, SimpleParticleType>builder()
			.put("pride", PRIDE_PET)
			.put("gay_pride", GAY_PRIDE_PET)
			.put("trans_pride", TRANS_PRIDE_PET)
			.put("lesbian_pride", LESBIAN_PRIDE_PET)
			.put("bi_pride", BI_PRIDE_PET)
			.put("ace_pride", ACE_PRIDE_PET)
			.put("nb_pride", NB_PRIDE_PET)
			.put("intersex_pride", INTERSEX_PRIDE_PET)
			.put("aro_pride", ARO_PRIDE_PET)
			.put("pan_pride", PAN_PRIDE_PET)
			.put("agender_pride", AGENDER_PRIDE_PET)
			.put("genderfluid_pride", GENDERFLUID_PRIDE_PET)
			.put("jacko", JACKO_PET)
			.put("will_o_wisp", WILL_O_WISP_PET)
			.put("dissolution_wisp", DISSOLUTION_WISP_PET)
			.put("pumpkin_spirit", PUMPKIN_SPIRIT_PET)
			.put("poltergeist", POLTERGEIST_PET)
			.put("lantern", LANTERN_PET)
			.put("soul_lantern", SOUL_LANTERN_PET)
			.put("crying_lantern", CRYING_LANTERN_PET)
			.put("soothing_lantern", SOOTHING_LANTERN_PET)
			.build();
	}

	private static class PlayerCosmeticDataParser implements JsonDeserializer<PlayerCosmeticData> {
		@Override
		public PlayerCosmeticData deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
			JsonObject jsonObject = json.getAsJsonObject();
			return new PlayerCosmeticData(jsonObject.get("aura")
				, jsonObject.get("color")
				, jsonObject.get("color2")
				, jsonObject.get("overhead")
				, jsonObject.get("pet"));
		}
	}
}
