package wolfwife;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.world.*;

public class WifeEntity extends TameableEntity {
    private int careCooldown, snackCooldown, talkCooldown;
    private static final String[] SWEET = {
        "Stay close, sweetheart. I've got you.",
        "You've been working so hard. I'm proud of you.",
        "Have you had some water today?",
        "Come here, you. Fluffy hug.",
        "Don't worry about the monsters. That's my job."};

    public WifeEntity(EntityType<? extends TameableEntity> type, World world) { super(type, world); }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 80)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
            .add(EntityAttributes.GENERIC_ARMOR, 8)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new SitGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.add(3, new FollowOwnerGoal(this, 1.1, 6f, 2f, false));
        goalSelector.add(4, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        targetSelector.add(1, new TrackOwnerAttackerGoal(this));
        targetSelector.add(2, new AttackWithOwnerGoal(this));
        targetSelector.add(3, new RevengeGoal(this));
        // She leaves creepers alone so she doesn't set one off beside you
        targetSelector.add(4, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false,
            e -> isTamed() && !(e instanceof CreeperEntity)));
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (!isTamed()) {
            if (!player.getStackInHand(hand).isOf(Items.CAKE)) {
                player.sendMessage(Text.literal("She sniffs curiously. Maybe she'd like a cake?"), true);
                return ActionResult.SUCCESS;
            }
            if (!player.getAbilities().creativeMode) player.getStackInHand(hand).decrement(1);
            setOwner(player);
            setPersistent();
            hearts(12);
            say(player, "For me? Then I'm yours. I'll take good care of you.");
        } else if (isOwner(player)) {
            if (player.isSneaking()) {
                boolean stay = !isSitting();
                setSitting(stay);
                setInSittingPose(stay);
                setTarget(null);
                navigation.stop();
                say(player, stay ? "I'll wait right here." : "Coming, love.");
            } else {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
                hearts(6);
                say(player, SWEET[random.nextInt(SWEET.length)]);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !isAlive()) return;
        if (age % 100 == 0) heal(2);
        if (age % 20 != 0 || !(getOwner() instanceof PlayerEntity p) || squaredDistanceTo(p) > 64) return;
        careCooldown -= 20; snackCooldown -= 20; talkCooldown -= 20;
        if (p.isOnFire()) p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 200));
        if (p.getHealth() < p.getMaxHealth() * 0.6f && careCooldown <= 0) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
            careCooldown = 600;
            hearts(8);
            say(p, "You're hurt! Hold still, let me patch you up.");
        } else if (p.getHungerManager().getFoodLevel() <= 14 && snackCooldown <= 0) {
            p.getHungerManager().add(6, 0.6f);
            snackCooldown = 1200;
            say(p, "You look hungry. I made you a snack.");
        } else if (talkCooldown <= 0) {
            if (talkCooldown > -100) say(p, SWEET[random.nextInt(SWEET.length)]);
            talkCooldown = 2400;
        }
    }

    private void say(PlayerEntity p, String line) { p.sendMessage(Text.literal("\u2665 " + line), true); }

    private void hearts(int count) {
        ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.HEART, getX(), getY() + 2.3, getZ(), count, 0.5, 0.3, 0.5, 0);
    }

    @Override public PassiveEntity createChild(ServerWorld world, PassiveEntity other) { return null; }
    @Override public boolean isBreedingItem(net.minecraft.item.ItemStack stack) { return false; }
    @Override public EntityView method_48926() { return getWorld(); }
}
