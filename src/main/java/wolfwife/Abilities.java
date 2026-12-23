package wolfwife;

import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

/** Player supers and abilities: charge up, then unleash. */
public class Abilities {
    public static final Identifier USE = new Identifier("wolfwife", "use_ability");
    public static final Identifier SYNC = new Identifier("wolfwife", "ability_state");
    public static final String[] NAMES = {"Hearthfire Slam", "Warding Dome", "Storm Stride"};

    private static class State {
        int charge, grenade, dodge, chosen, dome, storm, slam;
        Vec3d domeAt;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static State state(ServerPlayerEntity p) { return STATES.computeIfAbsent(p.getUuid(), k -> new State()); }

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(USE, (server, player, handler, buf, sender) -> {
            int ability = buf.readInt();
            server.execute(() -> use(player, ability));
        });
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killed) -> {
            if (killer instanceof ServerPlayerEntity p && killed instanceof HostileEntity) {
                state(p).charge = Math.min(100, state(p).charge + 8);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) tick(p, server.getTicks());
        });
    }

    private static void use(ServerPlayerEntity p, int ability) {
        if (!p.isAlive() || p.isSpectator()) return;
        State s = state(p);
        ServerWorld w = p.getServerWorld();
        if (ability == 1) {
            s.chosen = (s.chosen + 1) % NAMES.length;
            p.sendMessage(Text.literal("Super: " + NAMES[s.chosen]), true);
        } else if (ability == 0) {
            if (s.charge < 100 && !p.getAbilities().creativeMode) {
                p.sendMessage(Text.literal("Your super is still charging (" + s.charge + "%)"), true);
                return;
            }
            s.charge = 0;
            p.sendMessage(Text.literal(NAMES[s.chosen] + "!"), true);
            sound(w, p, SoundEvents.BLOCK_BEACON_ACTIVATE);
            if (s.chosen == 0) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 4));
                p.setVelocity(p.getVelocity().x, 0.9, p.getVelocity().z);
                p.velocityModified = true;
                s.slam = 1;
            } else if (s.chosen == 1) {
                s.dome = 200;
                s.domeAt = p.getPos();
            } else {
                s.storm = 160;
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 2));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 160, 1));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 2));
            }
        } else if (ability == 2 && s.grenade <= 0) {
            HitResult hit = p.raycast(24, 0f, false);
            Vec3d at = hit.getPos();
            for (int i = 1; i < 12; i++) {
                Vec3d step = p.getEyePos().lerp(at, i / 12.0);
                particles(w, ParticleTypes.END_ROD, step, 1, 0.0);
            }
            particles(w, ParticleTypes.EXPLOSION, at, 3, 1.0);
            sound(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE);
            blast(p, at, 4, 10, 0.5);
            s.grenade = 15 * 20;
        } else if (ability == 3 && s.dodge <= 0) {
            float yaw = (float) Math.toRadians(p.getYaw());
            p.setVelocity(-Math.sin(yaw) * 1.4, 0.25, Math.cos(yaw) * 1.4);
            p.velocityModified = true;
            particles(w, ParticleTypes.CLOUD, p.getPos().add(0, 0.5, 0), 12, 0.3);
            s.dodge = 5 * 20;
        }
    }

    private static void tick(ServerPlayerEntity p, int time) {
        State s = state(p);
        ServerWorld w = p.getServerWorld();
        if (s.grenade > 0) s.grenade--;
        if (s.dodge > 0) s.dodge--;
        if (time % 20 == 0 && s.charge < 100) s.charge++;

        if (s.slam > 0) {
            s.slam++;
            if (s.slam == 8) {
                p.setVelocity(p.getVelocity().x, -1.6, p.getVelocity().z);
                p.velocityModified = true;
            }
            p.fallDistance = 0;
            if (s.slam > 10 && (p.isOnGround() || s.slam > 60)) {
                s.slam = 0;
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI / 24;
                    particles(w, ParticleTypes.FLAME, p.getPos().add(Math.cos(a) * 5, 0.2, Math.sin(a) * 5), 4, 0.3);
                }
                particles(w, ParticleTypes.EXPLOSION_EMITTER, p.getPos(), 1, 0.0);
                sound(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE);
                for (HostileEntity m : near(w, p.getPos(), 7)) m.setOnFireFor(6);
                blast(p, p.getPos(), 7, 30, 0.8);
            }
        }
        if (s.dome > 0) {
            s.dome--;
            if (s.dome % 4 == 0) {
                for (int i = 0; i < 40; i++) {
                    double a = w.random.nextDouble() * Math.PI * 2, up = w.random.nextDouble() * Math.PI / 2;
                    particles(w, ParticleTypes.DRAGON_BREATH,
                        s.domeAt.add(Math.cos(a) * Math.cos(up) * 5, Math.sin(up) * 5, Math.sin(a) * Math.cos(up) * 5), 1, 0.0);
                }
                for (HostileEntity m : near(w, s.domeAt, 5)) {
                    Vec3d away = m.getPos().subtract(s.domeAt).normalize();
                    m.setVelocity(away.x * 0.7, 0.2, away.z * 0.7);
                    m.velocityModified = true;
                }
                if (p.getPos().distanceTo(s.domeAt) < 5.5) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20, 2));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 1));
                }
            }
        }
        if (s.storm > 0) {
            s.storm--;
            particles(w, ParticleTypes.ELECTRIC_SPARK, p.getPos().add(0, 1, 0), 3, 0.4);
            if (s.storm % 12 == 0) {
                List<HostileEntity> targets = near(w, p.getPos(), 8);
                if (!targets.isEmpty()) {
                    HostileEntity m = targets.get(w.random.nextInt(targets.size()));
                    LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
                    if (bolt != null) {
                        bolt.refreshPositionAfterTeleport(m.getPos());
                        bolt.setCosmetic(true);
                        w.spawnEntity(bolt);
                    }
                    m.damage(w.getDamageSources().playerAttack(p), 9);
                }
            }
        }
        if (time % 10 == 0) {
            var buf = PacketByteBufs.create();
            buf.writeInt(s.charge);
            buf.writeInt((s.grenade + 19) / 20);
            buf.writeInt((s.dodge + 19) / 20);
            buf.writeInt(s.chosen);
            ServerPlayNetworking.send(p, SYNC, buf);
        }
    }

    private static List<HostileEntity> near(ServerWorld w, Vec3d at, double r) {
        return w.getEntitiesByClass(HostileEntity.class,
            new net.minecraft.util.math.Box(at.x - r, at.y - r, at.z - r, at.x + r, at.y + r, at.z + r),
            m -> m.isAlive() && m.getPos().distanceTo(at) <= r);
    }

    private static void blast(ServerPlayerEntity p, Vec3d at, double radius, float damage, double lift) {
        for (HostileEntity m : near(p.getServerWorld(), at, radius)) {
            m.damage(p.getServerWorld().getDamageSources().playerAttack(p), damage);
            m.addVelocity(0, lift, 0);
            m.velocityModified = true;
        }
    }

    private static void particles(ServerWorld w, ParticleEffect type, Vec3d at, int count, double spread) {
        w.spawnParticles(type, at.x, at.y, at.z, count, spread, spread, spread, 0);
    }

    private static void sound(ServerWorld w, ServerPlayerEntity p, SoundEvent sound) {
        w.playSound(null, p.getBlockPos(), sound, SoundCategory.PLAYERS, 1f, 1f);
    }
}
