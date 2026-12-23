package wolfwife;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class WolfWifeClient implements ClientModInitializer {
    static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier("wolfwife", "wife"), "main");

    // Default colours, one column per species: wolf, goat, dragon, horse
    private static final int[] FUR = {0xC48856, 0x988C8E, 0x528A92, 0x945C3C};
    private static final int[] CREAM = {0xF2E6D2, 0xECE6E0, 0xCCE6DC, 0xDAC0A2};
    private static final int[] HAIR = {0x803424, 0xE6D6C0, 0x8ED4BC, 0x302224};
    private static final int[] IRIS = {0xE2783C, 0xDC5674, 0xF0AA30, 0x7C54B0};
    private static final int[] HORN = {0x26181E, 0x4E3C36, 0x2E2834, 0x26181E};
    private static final int[] SPECIES_DRESS = {0x3E5846, 0x66426E, 0x423C58, 0x843236};

    private static int superCharge, grenadeWait, dodgeWait, chosenSuper;

    private static int dress(WifeEntity e) {
        return switch (e.outfit()) {
            case 1 -> 0x6E283C;
            case 2 -> 0x463264;
            case 3 -> 0x2D2832;
            case 4 -> 0x302E36;
            default -> SPECIES_DRESS[e.species()];
        };
    }

    static float[] rgb(int dye, int fallback) {
        if (dye >= 0) return DyeColor.byId(dye).getColorComponents();
        return new float[] {(fallback >> 16 & 255) / 255f, (fallback >> 8 & 255) / 255f, (fallback & 255) / 255f};
    }

    private static FeatureRenderer<WifeEntity, WifeModel> layer(FeatureRendererContext<WifeEntity, WifeModel> owner,
            String name, java.util.function.Function<WifeEntity, float[]> color) {
        Identifier tex = new Identifier("wolfwife", "textures/entity/" + name + ".png");
        return new FeatureRenderer<>(owner) {
            @Override public void render(MatrixStack m, VertexConsumerProvider v, int light, WifeEntity e,
                    float a, float b, float c, float d, float f, float g) {
                if (e.isInvisible()) return;
                float[] c3 = color.apply(e);
                renderModel(getContextModel(), tex, m, v, light, e, c3[0], c3[1], c3[2]);
            }
        };
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.wolfwife." + name,
            InputUtil.Type.KEYSYM, code, "category.wolfwife"));
    }

    private static void send(int ability) {
        var buf = PacketByteBufs.create();
        buf.writeInt(ability);
        ClientPlayNetworking.send(Abilities.USE, buf);
    }

    @Override
    public void onInitializeClient() {
        HandledScreens.register(WolfWife.MENU, WifeScreen::new);
        EntityModelLayerRegistry.registerModelLayer(LAYER, WifeModel::data);
        EntityRendererRegistry.register(WolfWife.WIFE, ctx ->
            new MobEntityRenderer<WifeEntity, WifeModel>(ctx, new WifeModel(ctx.getPart(LAYER)), 0.6f) {
                {
                    addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
                    addFeature(layer(this, "fur", e -> rgb(e.furColor(), FUR[e.species()])));
                    addFeature(layer(this, "cream", e -> rgb(-1, CREAM[e.species()])));
                    addFeature(layer(this, "hair", e -> rgb(e.hairColor(), HAIR[e.species()])));
                    addFeature(layer(this, "dress", e -> rgb(e.dressColor(), dress(e))));
                    addFeature(layer(this, "iris", e -> rgb(e.eyeColor(), IRIS[e.species()])));
                    addFeature(layer(this, "horn", e -> rgb(-1, HORN[e.species()])));
                }
                @Override public Identifier getTexture(WifeEntity e) {
                    return new Identifier("wolfwife", "textures/entity/base.png");
                }
                @Override protected void scale(WifeEntity e, MatrixStack m, float delta) { m.scale(1.1f, 1.1f, 1.1f); }
            });

        KeyBinding cast = key("super", GLFW.GLFW_KEY_G);
        KeyBinding swap = key("swap", GLFW.GLFW_KEY_H);
        KeyBinding grenade = key("grenade", GLFW.GLFW_KEY_V);
        KeyBinding dodge = key("dodge", GLFW.GLFW_KEY_R);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cast.wasPressed()) send(0);
            while (swap.wasPressed()) send(1);
            while (grenade.wasPressed()) send(2);
            while (dodge.wasPressed()) send(3);
        });

        ClientPlayNetworking.registerGlobalReceiver(Abilities.SYNC, (client, handler, buf, sender) -> {
            int charge = buf.readInt(), g = buf.readInt(), d = buf.readInt(), s = buf.readInt();
            client.execute(() -> {
                superCharge = charge;
                grenadeWait = g;
                dodgeWait = d;
                chosenSuper = s;
            });
        });

        HudRenderCallback.EVENT.register((ctx, delta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int x = 8, y = mc.getWindow().getScaledHeight() - 48;
            int color = new int[] {0xFFF07A22, 0xFF9B59E0, 0xFF4FD6F0}[chosenSuper];
            ctx.drawTextWithShadow(mc.textRenderer, Abilities.NAMES[chosenSuper], x, y, color);
            ctx.fill(x, y + 11, x + 102, y + 17, 0xAA000000);
            ctx.fill(x + 1, y + 12, x + 1 + superCharge, y + 16, color);
            String line = (superCharge >= 100 ? "[G] SUPER READY" : "Super " + superCharge + "%")
                + "  [V] " + (grenadeWait > 0 ? grenadeWait + "s" : "ready")
                + "  [R] " + (dodgeWait > 0 ? dodgeWait + "s" : "ready");
            ctx.drawTextWithShadow(mc.textRenderer, line, x, y + 20, 0xFFFFFFFF);
        });
    }
}
