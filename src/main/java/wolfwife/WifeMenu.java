package wolfwife;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class WifeMenu extends ScreenHandler {
    static final EquipmentSlot[] GEAR = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    final WifeEntity wife;

    public WifeMenu(int syncId, PlayerInventory inv, int entityId) {
        super(WolfWife.MENU, syncId);
        wife = inv.player.getWorld().getEntityById(entityId) instanceof WifeEntity w ? w : null;
        boolean client = inv.player.getWorld().isClient;
        Inventory gear = client || wife == null ? new SimpleInventory(5) : new SimpleInventory(5) {
            @Override public ItemStack getStack(int i) { return wife.getEquippedStack(GEAR[i]); }
            @Override public void setStack(int i, ItemStack s) { wife.equipStack(GEAR[i], s); }
            @Override public ItemStack removeStack(int i, int n) { return getStack(i).split(n); }
            @Override public ItemStack removeStack(int i) { ItemStack s = getStack(i); setStack(i, ItemStack.EMPTY); return s; }
        };
        for (int i = 0; i < 5; i++) {
            final int n = i;
            addSlot(new Slot(gear, i, 8 + i * 18, 18) {
                @Override public boolean canInsert(ItemStack s) {
                    return n == 0 || s.getItem() instanceof ArmorItem a && a.getSlotType() == GEAR[n];
                }
            });
        }
        Inventory bag = client || wife == null ? new SimpleInventory(9) : wife.bag;
        for (int i = 0; i < 9; i++) addSlot(new Slot(bag, i, 8 + i * 18, 40));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 70 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 128));
    }

    @Override public boolean canUse(PlayerEntity p) { return wife != null && wife.isAlive() && p.squaredDistanceTo(wife) < 64; }

    @Override public boolean onButtonClick(PlayerEntity p, int id) {
        if (wife == null || !wife.isOwner(p)) return false;
        wife.command(p, id);
        return true;
    }

    @Override public ItemStack quickMove(PlayerEntity p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (!(index < 14 ? insertItem(stack, 14, 50, true) : insertItem(stack, 5, 14, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty();
        return copy;
    }
}
