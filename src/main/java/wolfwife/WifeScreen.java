package wolfwife;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

public class WifeScreen extends HandledScreen<WifeMenu> {
    private SliderWidget curves;

    public WifeScreen(WifeMenu menu, PlayerInventory inv, Text title) {
        super(menu, inv, title);
        backgroundHeight = 152;
        playerInventoryTitleY = 59;
    }

    private void click(int id) { client.interactionManager.clickButton(handler.syncId, id); }

    @Override protected void init() {
        super.init();
        String[] names = {"Stay/Follow", "Carry me", "Kiss", "Hug", "Cuddle", "Species",
            "Outfit", "Hairstyle", "Hair color", "Fur color", "Dress color", "Eye color"};
        int[] ids = {0, 12, 6, 7, 8, 9, 1, 10, 11, 2, 3, 4};
        for (int i = 0; i < names.length; i++) {
            final int id = ids[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(names[i]), b -> click(id))
                .dimensions(x + 180 + (i / 6) * 72, y + (i % 6) * 18, 70, 16).build());
        }
        double start = handler.wife == null ? 0.5 : handler.wife.build() / 10.0;
        curves = new SliderWidget(x - 78, y + 154, 74, 16, Text.empty(), start) {
            private int sent = (int) Math.round(value * 10);
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal("Curves " + Math.round(value * 10)));
            }
            @Override protected void applyValue() {
                int step = (int) Math.round(value * 10);
                if (step != sent) {
                    sent = step;
                    click(100 + step);
                }
            }
        };
        addDrawableChild(curves);
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0 && getFocused() == curves && curves.mouseDragged(mx, my, button, dx, dy)) return true;
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override protected void drawBackground(DrawContext ctx, float delta, int mx, int my) {
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFC6C6C6);
        for (Slot s : handler.slots) ctx.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF8B8B8B);
        ctx.fill(x - 78, y, x - 4, y + 152, 0xFF30303A);
        if (handler.wife != null) {
            InventoryScreen.drawEntity(ctx, x - 41, y + 142, 42, (float) (x - 41) - mx, (float) (y + 50) - my, handler.wife);
        }
    }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        super.render(ctx, mx, my, delta);
        drawMouseoverTooltip(ctx, mx, my);
    }
}
