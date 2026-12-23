package wolfwife;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.DyeColor;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WolfWifeClient implements ClientModInitializer {
    static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier("wolfwife", "wife"), "main");

    static TexturedModelData model() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        ModelPartData head = data.getRoot().getChild("head");
        ModelPartData body = data.getRoot().getChild("body");
        head.addChild("muzzle", ModelPartBuilder.create().uv(64, 0).cuboid(-1.5f, -3f, -11f, 3, 2, 7), ModelTransform.NONE);
        head.addChild("hair", ModelPartBuilder.create().uv(76, 20).cuboid(-4f, -8f, 4f, 8, 8, 1), ModelTransform.NONE);
        body.addChild("braid", ModelPartBuilder.create().uv(64, 20).cuboid(1.5f, 0f, -5f, 2, 11, 2), ModelTransform.NONE);
        body.addChild("chest", ModelPartBuilder.create().uv(64, 34).cuboid(-3.5f, 2f, -4f, 7, 3, 2), ModelTransform.NONE);
        body.addChild("hips", ModelPartBuilder.create().uv(64, 42).cuboid(-5f, 9f, -3f, 10, 4, 6), ModelTransform.NONE);
        body.addChild("skirt", ModelPartBuilder.create().uv(64, 56).cuboid(-5.5f, 13f, -3.5f, 11, 7, 7), ModelTransform.NONE);
        body.addChild("apron", ModelPartBuilder.create().uv(100, 0).cuboid(-3f, 9f, -4.5f, 6, 10, 1), ModelTransform.NONE);
        body.addChild("tail", ModelPartBuilder.create().uv(96, 20).cuboid(-2.5f, 0f, 0f, 5, 13, 5),
            ModelTransform.of(0, 9, 3, 0.7f, 0, 0));
        head.addChild("lear", ModelPartBuilder.create().uv(64, 12).cuboid(-1f, -5f, 0f, 2, 5, 1), ModelTransform.of(2.5f, -8f, 1f, -0.9f, 0f, 0.25f));
        head.addChild("lcheek", ModelPartBuilder.create().uv(0, 72).cuboid(-0.5f, 0f, 0f, 1, 5, 3), ModelTransform.of(4.2f, -3f, -2f, 0f, 0f, -0.25f));
        body.addChild("lruff", ModelPartBuilder.create().uv(12, 72).cuboid(-1.5f, 0f, -1f, 3, 4, 2), ModelTransform.of(2.5f, -0.5f, -2.5f, 0f, 0f, 0.35f));
        head.addChild("rear", ModelPartBuilder.create().uv(64, 12).cuboid(-1f, -5f, 0f, 2, 5, 1), ModelTransform.of(-2.5f, -8f, 1f, -0.9f, 0f, -0.25f));
        head.addChild("rcheek", ModelPartBuilder.create().uv(0, 72).cuboid(-0.5f, 0f, 0f, 1, 5, 3), ModelTransform.of(-4.2f, -3f, -2f, 0f, 0f, 0.25f));
        body.addChild("rruff", ModelPartBuilder.create().uv(12, 72).cuboid(-1.5f, 0f, -1f, 3, 4, 2), ModelTransform.of(-2.5f, -0.5f, -2.5f, 0f, 0f, -0.35f));
        data.getRoot().getChild("left_leg").addChild("paw", ModelPartBuilder.create().uv(24, 72).cuboid(-2.5f, 10f, -4f, 5, 2, 3), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        data.getRoot().getChild("left_leg").addChild("feather", ModelPartBuilder.create().uv(42, 72).cuboid(-1.5f, 6f, 2f, 3, 5, 2), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        data.getRoot().getChild("right_leg").addChild("paw", ModelPartBuilder.create().uv(24, 72).cuboid(-2.5f, 10f, -4f, 5, 2, 3), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        data.getRoot().getChild("right_leg").addChild("feather", ModelPartBuilder.create().uv(42, 72).cuboid(-1.5f, 6f, 2f, 3, 5, 2), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        data.getRoot().getChild("left_arm").addChild("cuff", ModelPartBuilder.create().uv(54, 72).cuboid(-1.5f, 5f, -2.5f, 5, 2, 5), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        data.getRoot().getChild("right_arm").addChild("cuff", ModelPartBuilder.create().uv(54, 72).cuboid(-3.5f, 5f, -2.5f, 5, 2, 5), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
        body.addChild("tailtip", ModelPartBuilder.create().uv(76, 72).cuboid(-2f, 9f, 6f, 4, 9, 4), ModelTransform.of(0f, 9f, 3f, 0.25f, 0f, 0f));
        return TexturedModelData.of(data, 128, 128);
    }

    static FeatureRenderer<WifeEntity, BipedEntityModel<WifeEntity>> tint(
            FeatureRendererContext<WifeEntity, BipedEntityModel<WifeEntity>> owner, String name, int fallback, boolean dress) {
        Identifier tex = new Identifier("wolfwife", "textures/entity/" + name + ".png");
        return new FeatureRenderer<>(owner) {
            @Override public void render(MatrixStack m, VertexConsumerProvider v, int light, WifeEntity e,
                    float a, float b, float c, float d, float f, float g) {
                int id = dress ? e.dressColor() : e.furColor();
                float[] rgb = id >= 0 ? DyeColor.byId(id).getColorComponents() : new float[] {
                    (fallback >> 16 & 255) / 255f, (fallback >> 8 & 255) / 255f, (fallback & 255) / 255f};
                if (!e.isInvisible()) renderModel(getContextModel(), tex, m, v, light, e, rgb[0], rgb[1], rgb[2]);
            }
        };
    }

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, WolfWifeClient::model);
        EntityRendererRegistry.register(WolfWife.WIFE, ctx ->
            new MobEntityRenderer<WifeEntity, BipedEntityModel<WifeEntity>>(ctx,
                    new BipedEntityModel<>(ctx.getPart(LAYER)), 0.6f) {
                {
                    addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
                    addFeature(tint(this, "dress", 0x849E74, true));
                    addFeature(tint(this, "fur", 0xC48A55, false));
                }
                @Override public Identifier getTexture(WifeEntity e) {
                    return new Identifier("wolfwife", "textures/entity/wife.png");
                }
                @Override protected void scale(WifeEntity e, MatrixStack m, float delta) { m.scale(1.25f, 1.25f, 1.25f); }
            });
    }
}
