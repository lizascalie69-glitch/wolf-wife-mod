package wolfwife;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.*;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;

public class WolfWife implements ModInitializer {
    public static final EntityType<WifeEntity> WIFE = Registry.register(Registries.ENTITY_TYPE,
        new Identifier("wolfwife", "wife"),
        FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, WifeEntity::new)
            .dimensions(EntityDimensions.fixed(0.75f, 2.45f)).build());

    public static final net.minecraft.screen.ScreenHandlerType<WifeMenu> MENU = Registry.register(Registries.SCREEN_HANDLER,
        new Identifier("wolfwife", "menu"), new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType<>(
            (syncId, inv, buf) -> new WifeMenu(syncId, inv, buf.readInt())));

    @Override
    public void onInitialize() {
        Abilities.init();
        FabricDefaultAttributeRegistry.register(WIFE, WifeEntity.attributes());
        Item egg = Registry.register(Registries.ITEM, new Identifier("wolfwife", "wife_spawn_egg"),
            new SpawnEggItem(WIFE, 0x8a8f99, 0xf2e9dc, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(g -> g.add(egg));
        // Wake up feeling looked after if she is nearby
        EntitySleepEvents.STOP_SLEEPING.register((entity, pos) -> {
            boolean near = !entity.getWorld().getEntitiesByClass(WifeEntity.class,
                entity.getBoundingBox().expand(10), w -> w.isOwner(entity)).isEmpty();
            if (near && entity instanceof net.minecraft.entity.player.PlayerEntity p)
                p.sendMessage(net.minecraft.text.Text.literal("\u2665 She kisses your forehead. Good morning, dear."), true);
            if (near) entity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 1));
        });
    }
}
