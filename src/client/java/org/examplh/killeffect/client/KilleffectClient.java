package org.examplh.killeffect.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.registry.entry.RegistryEntry;
import org.lwjgl.glfw.GLFW;
import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class KilleffectClient implements ClientModInitializer {
    public static KeyBinding openGuiKey;
    public static String currentEffect = "None";
    public static float soundVolume = 1.0f;
    private static final Set<Integer> deadEntities = new HashSet<>();
    private static final Random _r = new Random();
    private static final File configFile = new File(MinecraftClient.getInstance().runDirectory, "config/killeffect.json");

    private static final String[] ALL_EFFECTS = {
            "Totem", "Lightning", "Dragon", "Sonic", "Blood", "Soul", "Snow", "Cloud",
            "Portal", "Lava", "Happy", "EndRod", "Explosion", "Void", "Glow", "Fire", "Rain", "Emerald"
    };

    @Override
    public void onInitializeClient() {
        loadConfig();
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.killeffect.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.killeffect"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) return;
            while (openGuiKey.wasPressed()) {
                client.setScreen(new KilleffectGui());
            }
            for (Entity entity : client.world.getEntities()) {
                if (entity instanceof LivingEntity living && living.isDead()) {
                    if (!deadEntities.contains(entity.getId())) {
                        triggerEffect(client, entity);
                        deadEntities.add(entity.getId());
                    }
                }
            }
            deadEntities.removeIf(id -> client.world.getEntityById(id) == null);
        });
    }

    private void triggerEffect(MinecraftClient client, Entity target) {
        if (currentEffect.equals("None")) return;
        String effectToPlay = currentEffect.equals("Random") ? ALL_EFFECTS[_r.nextInt(ALL_EFFECTS.length)] : currentEffect;
        if (client.world == null) return;

        double x = target.getX(), y = target.getY(), z = target.getZ();

        if (effectToPlay.equals("Lightning")) {
            client.execute(() -> {
                LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, client.world);
                lightning.setCosmetic(true);
                lightning.refreshPositionAfterTeleport(x, y, z);
                client.world.addEntity(lightning);
            });
        }

        if (effectToPlay.equals("Explosion")) {
            client.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, x, y + 1.0, z, 0, 0, 0);
        } else {
            spawnParticles(client, effectToPlay, x, y, z);
        }

        if (soundVolume > 0) {
            Object soundObj = getSoundObject(effectToPlay);
            SoundEvent finalSound = null;
            if (soundObj instanceof SoundEvent se) finalSound = se;
            else if (soundObj instanceof RegistryEntry<?> re) finalSound = (SoundEvent) re.value();

            if (finalSound == null) finalSound = SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            client.world.playSound(x, y, z, finalSound, SoundCategory.PLAYERS, soundVolume, 1.0f, false);
        }
    }

    private void spawnParticles(MinecraftClient client, String effect, double x, double y, double z) {
        for (int i = 0; i < 50; i++) { // زيادة الكمية لتكون أوضح
            double rx = _r.nextGaussian() * 0.3;
            double ry = _r.nextFloat() * 1.8;
            double rz = _r.nextGaussian() * 0.3;

            switch (effect) {
                case "Blood" -> {
                    // استخدام جسيمات الدم الحمراء (قلوب الضرر) بشكل كثيف
                    client.world.addParticle(ParticleTypes.DAMAGE_INDICATOR, x, y + 1, z, rx, ry * 0.2, rz);
                    client.world.addParticle(ParticleTypes.ANGRY_VILLAGER, x, y + 1, z, rx, 0.5, rz);
                }
                case "Fire" -> client.world.addParticle(ParticleTypes.FLAME, x, y + ry, z, rx * 0.5, 0.1, rz * 0.5);
                case "EndRod" -> client.world.addParticle(ParticleTypes.END_ROD, x, y + ry, z, rx * 0.1, 0.1, rz * 0.1);
                case "Emerald" -> client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y + 1, z, rx, 0.5, rz);
                case "Void" -> client.world.addParticle(ParticleTypes.DRAGON_BREATH, x, y + 1, z, rx, 0.1, rz);
                case "Glow" -> client.world.addParticle(ParticleTypes.GLOW, x, y + ry, z, rx, 0.1, rz);
                case "Sonic" -> client.world.addParticle(ParticleTypes.SONIC_BOOM, x, y + 1.5, z, 0, 0, 0);
                case "Snow" -> client.world.addParticle(ParticleTypes.SNOWFLAKE, x, y + 1, z, rx, 0.1, rz);
                case "Rain" -> client.world.addParticle(ParticleTypes.RAIN, x, y + 2.5, z, 0, -0.5, 0);
                case "Cloud" -> client.world.addParticle(ParticleTypes.CLOUD, x, y + 1, z, rx, 0.1, rz);
                case "Portal" -> client.world.addParticle(ParticleTypes.PORTAL, x, y + 1, z, rx, 0.5, rz);
                case "Soul" -> client.world.addParticle(ParticleTypes.SOUL, x, y + ry, z, rx, 0.1, rz);
                case "Lava" -> client.world.addParticle(ParticleTypes.LAVA, x, y + 1, z, rx, 0.1, rz);
                case "Totem" -> client.world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, rx, 0.1, rz);
                case "Happy" -> client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y + 1, z, rx, 0.2, rz);
            }
        }
    }

    private Object getSoundObject(String effect) {
        return switch (effect) {
            case "Fire" -> SoundEvents.ENTITY_GENERIC_BURN;
            case "EndRod" -> SoundEvents.BLOCK_END_PORTAL_FRAME_FILL;
            case "Emerald" -> SoundEvents.ENTITY_VILLAGER_YES;
            case "Void" -> SoundEvents.BLOCK_END_PORTAL_SPAWN;
            case "Glow" -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
            case "Sonic" -> SoundEvents.ENTITY_WARDEN_SONIC_BOOM;
            case "Snow" -> SoundEvents.BLOCK_SNOW_BREAK;
            case "Rain" -> SoundEvents.WEATHER_RAIN;
            case "Blood" -> SoundEvents.ENTITY_PLAYER_HURT;
            case "Totem" -> SoundEvents.ITEM_TOTEM_USE;
            case "Lightning" -> SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER;
            case "Dragon" -> SoundEvents.ENTITY_ENDER_DRAGON_GROWL;
            case "Explosion" -> SoundEvents.ENTITY_GENERIC_EXPLODE;
            case "Lava" -> SoundEvents.BLOCK_LAVA_POP;
            case "Happy" -> SoundEvents.ENTITY_PLAYER_LEVELUP;
            case "Portal" -> SoundEvents.BLOCK_PORTAL_TRAVEL;
            case "Soul" -> SoundEvents.PARTICLE_SOUL_ESCAPE;
            case "Cloud" -> SoundEvents.ENTITY_BAT_TAKEOFF;
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
    }

    public static void saveConfig() {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("effect", currentEffect);
            json.addProperty("volume", soundVolume);
            Files.writeString(configFile.toPath(), json.toString());
        } catch (Exception ignored) {}
    }

    private void loadConfig() {
        try {
            if (configFile.exists()) {
                JsonObject json = JsonParser.parseString(Files.readString(configFile.toPath())).getAsJsonObject();
                currentEffect = json.has("effect") ? json.get("effect").getAsString() : "None";
                soundVolume = json.has("volume") ? json.get("volume").getAsFloat() : 1.0f;
            }
        } catch (Exception ignored) {}
    }
}