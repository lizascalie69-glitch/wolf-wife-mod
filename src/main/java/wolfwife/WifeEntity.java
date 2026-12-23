package wolfwife;

import net.minecraft.entity.*;
import net.minecraft.entity.data.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.ItemTags;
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
import net.minecraft.util.math.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.*;

public class WifeEntity extends TameableEntity {
    private int careCooldown, snackCooldown, talkCooldown;
    private static final String[] SWEET = {
        "Staring again, dear? I don't mind.",
        "Come closer. You look like you need a long hug.",
        "*winks and swishes her tail*",
        "Welcome home, dear. You must be tired.",
        "Oh my... you're staying close today.",
        "Please sit. I'll take care of the rest.",
        "I saved you the warm bread.",
        "Do be careful, won't you? For me."};

    private static final TrackedData<Integer> DRESS = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FUR = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);

    @Override protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(DRESS, -1);
        dataTracker.startTracking(FUR, -1);
        dataTracker.startTracking(EYES, -1);
        dataTracker.startTracking(OUTFIT, 0);
        dataTracker.startTracking(BUILD, 5);
        dataTracker.startTracking(SPECIES, 0);
        dataTracker.startTracking(HAIRSTYLE, 0);
        dataTracker.startTracking(HAIRDYE, -1);
        dataTracker.startTracking(ACTION, 0);
    }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Eyes", eyeColor());
        nbt.putInt("Species", species());
        nbt.putInt("Hairstyle", hair());
        nbt.putInt("HairDye", hairColor());
        nbt.putInt("Outfit", outfit());
        nbt.putInt("Build", build());
        nbt.put("Bag", bag.toNbtList());
        nbt.putInt("Dress", dataTracker.get(DRESS));
        nbt.putInt("Fur", dataTracker.get(FUR));
    }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Species")) dataTracker.set(SPECIES, nbt.getInt("Species"));
        if (nbt.contains("Hairstyle")) dataTracker.set(HAIRSTYLE, nbt.getInt("Hairstyle"));
        if (nbt.contains("HairDye")) dataTracker.set(HAIRDYE, nbt.getInt("HairDye"));
        if (nbt.contains("Eyes")) dataTracker.set(EYES, nbt.getInt("Eyes"));
        if (nbt.contains("Outfit")) dataTracker.set(OUTFIT, nbt.getInt("Outfit"));
        if (nbt.contains("Build")) dataTracker.set(BUILD, nbt.getInt("Build"));
        bag.readNbtList(nbt.getList("Bag", 10));
        if (nbt.contains("Dress")) dataTracker.set(DRESS, nbt.getInt("Dress"));
        if (nbt.contains("Fur")) dataTracker.set(FUR, nbt.getInt("Fur"));
    }
    private static final TrackedData<Integer> EYES = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> OUTFIT = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> BUILD = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> ACTION = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> SPECIES = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HAIRSTYLE = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HAIRDYE = DataTracker.registerData(WifeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private net.minecraft.entity.LivingEntity held;
    private int holdTicks, grabWait;
    public int species() { return Math.floorMod(dataTracker.get(SPECIES), 4); }
    public int hair() { return Math.floorMod(dataTracker.get(HAIRSTYLE), 5); }
    public int hairColor() { return dataTracker.get(HAIRDYE); }
    public final net.minecraft.inventory.SimpleInventory bag = new net.minecraft.inventory.SimpleInventory(9);
    private int actionTicks;
    public int eyeColor() { return dataTracker.get(EYES); }
    public int outfit() { return dataTracker.get(OUTFIT); }
    public int build() { return dataTracker.get(BUILD); }
    public int action() { return dataTracker.get(ACTION); }

    private void openMenu(PlayerEntity player) {
        player.openHandledScreen(new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory() {
            @Override public void writeScreenOpeningData(net.minecraft.server.network.ServerPlayerEntity p, net.minecraft.network.PacketByteBuf buf) { buf.writeInt(getId()); }
            @Override public Text getDisplayName() { return Text.literal("Your Wife"); }
            @Override public net.minecraft.screen.ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory inv, PlayerEntity p) {
                return new WifeMenu(syncId, inv, getId());
            }
        });
    }

    private void cycle(TrackedData<Integer> data, int min, int max) {
        int next = dataTracker.get(data) + 1;
        dataTracker.set(data, next > max ? min : next);
    }

    public void command(PlayerEntity p, int id) {
        if (id >= 100 && id <= 110) {
            dataTracker.set(BUILD, id - 100);
            return;
        }
        switch (id) {
            case 0, 8 -> {
                boolean stay = id == 8 || !isSitting();
                setSitting(stay);
                setInSittingPose(stay);
                navigation.stop();
                if (id == 8) { hearts(8); p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200)); }
                say(p, id == 8 ? "Come rest against me, dear." : stay ? "I'll wait right here." : "Coming, love.");
            }
            case 1 -> {
                cycle(OUTFIT, 0, 6);
                say(p, new String[] {"Sundress", "Evening gown", "Witch", "Maid", "Office", "Leotard", "Swimsuit"}[Math.floorMod(outfit(), 7)]);
            }
            case 2 -> cycle(FUR, -1, 15);
            case 3 -> cycle(DRESS, -1, 15);
            case 4 -> cycle(EYES, -1, 15);
            case 9 -> {
                cycle(SPECIES, 0, 3);
                say(p, new String[] {"Wolf", "Goat", "Dragon", "Horse"}[species()]);
            }
            case 10 -> {
                cycle(HAIRSTYLE, 0, 4);
                say(p, new String[] {"Long and straight", "Side braid", "Loose waves", "High ponytail", "Swept bangs"}[hair()]);
            }
            case 11 -> cycle(HAIRDYE, -1, 15);
            case 12 -> {
                ((net.minecraft.server.network.ServerPlayerEntity) p).closeHandledScreen();
                setSitting(false);
                setInSittingPose(false);
                p.startRiding(this, true);
                say(p, "Up you go. Sneak when you want down.");
            }
            case 6, 7 -> {
                dataTracker.set(ACTION, id == 6 ? 1 : 2);
                actionTicks = 50;
                getLookControl().lookAt(p, 60, 60);
                hearts(id == 6 ? 10 : 6);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100));
                say(p, id == 6 ? "*kisses you softly*" : "*wraps you in a long, warm hug*");
                ((net.minecraft.server.network.ServerPlayerEntity) p).closeHandledScreen();
            }
            default -> {}
        }
    }

    @Override protected void dropInventory() {
        super.dropInventory();
        for (int i = 0; i < bag.size(); i++) dropStack(bag.removeStack(i));
    }

    public int dressColor() { return dataTracker.get(DRESS); }
    public int furColor() { return dataTracker.get(FUR); }

    private boolean receive(PlayerEntity player, ItemStack stack) {
        EquipmentSlot slot = null;
        if (stack.getItem() instanceof DyeItem dye) {
            dataTracker.set(player.isSneaking() ? FUR : DRESS, dye.getColor().getId());
            say(player, "Oh, what a lovely color.");
        } else if (stack.getItem() instanceof ToolItem) slot = EquipmentSlot.MAINHAND;
        else if (stack.getItem() instanceof ArmorItem armor) slot = armor.getSlotType();
        else if (stack.isOf(Items.SHEARS)) {
            for (EquipmentSlot s : EquipmentSlot.values()) {
                if (!getEquippedStack(s).isEmpty()) dropStack(getEquippedStack(s).copy());
                equipStack(s, ItemStack.EMPTY);
            }
            say(player, "Here, you can have these back.");
            return true;
        } else if (stack.isIn(ItemTags.FLOWERS)) say(player, "For me? How sweet of you.");
        else if (stack.isFood()) { heal(10); say(player, "Thank you, that was delicious."); }
        else return false;
        if (slot != null) {
            if (!getEquippedStack(slot).isEmpty()) dropStack(getEquippedStack(slot).copy());
            equipStack(slot, stack.copyWithCount(1));
            setEquipmentDropChance(slot, 2.0f);
            say(player, "I'll put it to good use.");
        }
        hearts(5);
        if (!player.getAbilities().creativeMode && !stack.isOf(Items.SHEARS)) stack.decrement(1);
        return true;
    }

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
            if (receive(player, player.getStackInHand(hand))) return ActionResult.SUCCESS;
            if (player.isSneaking()) {
                openMenu(player);
            } else {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
                hearts(6);
                say(player, SWEET[random.nextInt(SWEET.length)]);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    @Override public boolean tryAttack(net.minecraft.entity.Entity target) {
        swingHand(Hand.MAIN_HAND);
        if (held != null) return false;
        if (grabWait <= 0 && !hasPassengers() && target instanceof net.minecraft.entity.LivingEntity living
                && !(living instanceof PlayerEntity) && living.getMaxHealth() <= 60 && living.getWidth() < 1.6f) {
            held = living;
            holdTicks = 24;
            grabWait = 160;
            dataTracker.set(ACTION, 3);
            actionTicks = 0;
            return true;
        }
        return super.tryAttack(target);
    }

    private void tickGrab() {
        if (grabWait > 0) grabWait--;
        if (held == null) return;
        if (!held.isAlive() || !isAlive() || squaredDistanceTo(held) > 64) {
            held = null;
            dataTracker.set(ACTION, 0);
            return;
        }
        held.requestTeleport(getX(), getY() + 2.9, getZ());
        held.setVelocity(Vec3d.ZERO);
        held.fallDistance = 0;
        if (--holdTicks <= 0) {
            Vec3d aim = Vec3d.fromPolar(0, bodyYaw);
            held.damage(getDamageSources().mobAttack(this), 14);
            held.setVelocity(aim.x * 1.8, 0.9, aim.z * 1.8);
            held.velocityModified = true;
            ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 2.5, getZ(), 20, 0.5, 0.3, 0.5, 0.1);
            held = null;
            dataTracker.set(ACTION, 4);
            actionTicks = 10;
        }
    }

    @Override public void updatePassengerPosition(net.minecraft.entity.Entity passenger, net.minecraft.entity.Entity.PositionUpdater updater) {
        if (!hasPassenger(passenger)) return;
        Vec3d front = Vec3d.fromPolar(0, bodyYaw).multiply(0.7);
        updater.accept(passenger, getX() + front.x, getY() + 0.9, getZ() + front.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient) tickGrab();
        if (!getWorld().isClient && actionTicks > 0 && --actionTicks == 0) dataTracker.set(ACTION, 0);
        if (getWorld().isClient) {
            if (getPose() == EntityPose.SLEEPING) bodyYaw = headYaw = getYaw();
        } else if (isAlive()) cuddleSleep();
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

    private void cuddleSleep() {
        boolean lying = getPose() == EntityPose.SLEEPING;
        if (!(getOwner() instanceof PlayerEntity p) || !p.isSleeping()) {
            if (lying) setPose(EntityPose.STANDING);
            return;
        }
        Direction d = p.getSleepingDirection();
        if (lying || d == null || squaredDistanceTo(p) > 256) return;
        for (Direction side : new Direction[] {d.rotateYClockwise(), d.rotateYCounterclockwise()}) {
            double x = p.getX() + side.getOffsetX() - d.getOffsetX() * 1.8;
            double z = p.getZ() + side.getOffsetZ() - d.getOffsetZ() * 1.8;
            if (!getWorld().isSpaceEmpty(new Box(x - 0.3, p.getY() + 0.6, z - 0.3, x + 0.3, p.getY() + 1, z + 0.3))) continue;
            float yaw = switch (d) { case SOUTH -> 90f; case NORTH -> 270f; case EAST -> 180f; default -> 0f; };
            getNavigation().stop();
            setTarget(null);
            refreshPositionAndAngles(x, p.getY() + 0.1, z, yaw, 0);
            bodyYaw = headYaw = yaw;
            setVelocity(Vec3d.ZERO);
            setPose(EntityPose.SLEEPING);
            hearts(5);
            return;
        }
    }

    @Override protected boolean isImmobile() {
        return super.isImmobile() || getPose() == EntityPose.SLEEPING;
    }

    @Override public boolean damage(DamageSource source, float amount) {
        if (getPose() == EntityPose.SLEEPING) setPose(EntityPose.STANDING);
        return super.damage(source, amount);
    }

    private void say(PlayerEntity p, String line) { p.sendMessage(Text.literal("\u2665 " + line), true); }

    private void hearts(int count) {
        ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.HEART, getX(), getY() + 2.3, getZ(), count, 0.5, 0.3, 0.5, 0);
    }

    @Override public PassiveEntity createChild(ServerWorld world, PassiveEntity other) { return null; }
    @Override public boolean isBreedingItem(net.minecraft.item.ItemStack stack) { return false; }
    @Override public EntityView method_48926() { return getWorld(); }
}
