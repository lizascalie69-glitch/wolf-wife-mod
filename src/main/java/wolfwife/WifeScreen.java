package wolfwife;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class WifeScreen extends HandledScreen<WifeMenu> {
    public WifeScreen(WifeMenu menu, PlayerInventory inv, Text title) {
        super(menu, inv, title);
        backgroundHeight = 152;
        playerInventoryTitleY = 59;
    }

    @Override protected void init() {
        super.init();
        x -= 40;
        String[] names = {"Stay / Follow", "Outfit", "Fur color", "Outfit color", "Eye color", "Build", "Kiss", "Hug", "Cuddle"};
        for (int i = 0; i < names.length; i++) {
            final int id = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(names[i]), b -> client.interactionManager.clickButton(handler.syncId, id))
                .dimensions(x + 180, y + i * 17, 80, 16).build());
        }
    }

    @Override protected void drawBackground(DrawContext ctx, float delta, int mx, int my) {
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFC6C6C6);
        for (Slot s : handler.slots) ctx.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF8B8B8B);
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        super.render(ctx, mx, my, delta);
        drawMouseoverTooltip(ctx, mx, my);
    }
}
