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

    static class WifeModel extends BipedEntityModel<WifeEntity> {
        private final ModelPart tail, tip;
        WifeModel(ModelPart root) {
            super(root);
            tail = root.getChild("body").getChild("tail");
            tip = root.getChild("body").getChild("tailtip");
            ModelPart face = root.getChild("head").getChild("face");
            face.xScale = face.yScale = face.zScale = 0.5f;
        }
        @Override public void setAngles(WifeEntity e, float limb, float dist, float age, float yaw, float pitch) {
            super.setAngles(e, limb, dist, age, yaw, pitch);
            ModelPart b = body;
            boolean skirted = e.outfit() == 0 || e.outfit() == 3;
            b.getChild("skirt").visible = skirted;
            b.getChild("apron").visible = e.outfit() == 0;
            b.getChild("gown").visible = e.outfit() == 3;
            float k = 0.9f + 0.1f * e.build();
            for (String n : new String[] {"hips", "seat", "chest"}) b.getChild(n).xScale = b.getChild(n).zScale = k;
            if (e.action() == 1) head.pitch = hat.pitch = 0.45f;
            if (e.action() == 2) {
                leftArm.pitch = rightArm.pitch = -1.4f;
                leftArm.yaw = 0.45f;
                rightArm.yaw = -0.45f;
            }
            tail.yaw = tip.yaw = (float) Math.sin(age * 0.15f) * 0.3f;
        }
    }

    static TexturedModelData model() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        ModelPartData head = data.getRoot().getChild("head");
        ModelPartData body = data.getRoot().getChild("body");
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
        head.addChild("face", ModelPartBuilder.create().uv(0, 128).cuboid(-8f, -16f, -8.15f, 16, 16, 0), ModelTransform.NONE);
        head.addChild("cap", ModelPartBuilder.create().uv(32, 128).cuboid(-4.5f, -9f, -4.5f, 9, 2, 9), ModelTransform.NONE);
        head.addChild("backhair", ModelPartBuilder.create().uv(72, 128).cuboid(-5f, -8f, 3.5f, 10, 18, 2), ModelTransform.NONE);
        head.addChild("llock", ModelPartBuilder.create().uv(100, 128).cuboid(4.1f, -7f, -3.5f, 1, 12, 3), ModelTransform.NONE);
        head.addChild("rlock", ModelPartBuilder.create().uv(100, 128).cuboid(-5.1f, -7f, -3.5f, 1, 12, 3), ModelTransform.NONE);
        head.addChild("bangs", ModelPartBuilder.create().uv(0, 150).cuboid(-4.5f, -7f, -4.6f, 9, 2, 1), ModelTransform.NONE);
        data.getRoot().getChild("left_leg").addChild("thigh", ModelPartBuilder.create().uv(32, 150).cuboid(-2.5f, 0f, -2.5f, 5, 6, 5), ModelTransform.NONE);
        data.getRoot().getChild("right_leg").addChild("thigh", ModelPartBuilder.create().uv(32, 150).cuboid(-2.5f, 0f, -2.5f, 5, 6, 5), ModelTransform.NONE);
        body.addChild("seat", ModelPartBuilder.create().uv(56, 150).cuboid(-4.5f, 9f, 1f, 9, 4, 3), ModelTransform.NONE);
        head.addChild("muzzle", ModelPartBuilder.create().uv(0, 160).cuboid(-1.5f, -3f, -6.5f, 3f, 2.2f, 2.5f), ModelTransform.NONE);
        head.addChild("muzzle2", ModelPartBuilder.create().uv(0, 160).cuboid(-1f, -2.8f, -9f, 2f, 1.8f, 2.5f), ModelTransform.NONE);
        head.addChild("nose", ModelPartBuilder.create().uv(40, 160).cuboid(-0.6f, -2.8f, -10f, 1.2f, 1.1f, 1f), ModelTransform.NONE);
        head.addChild("bridge", ModelPartBuilder.create().uv(0, 160).cuboid(-0.7f, 0f, -6f, 1.4f, 1f, 6f), ModelTransform.of(0, -4.4f, -3.8f, 0.24f, 0, 0));
        body.addChild("gown", ModelPartBuilder.create().uv(0, 176).cuboid(-4.5f, 13f, -3f, 9f, 10f, 6f), ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 192);
    }

    static FeatureRenderer<WifeEntity, BipedEntityModel<WifeEntity>> tint(
            FeatureRendererContext<WifeEntity, BipedEntityModel<WifeEntity>> owner, String name, int fallback,
            java.util.function.ToIntFunction<WifeEntity> color) {
        return new FeatureRenderer<>(owner) {
            @Override public void render(MatrixStack m, VertexConsumerProvider v, int light, WifeEntity e,
                    float a, float b, float c, float d, float f, float g) {
                String suffix = name.equals("eyes") ? "" : e.outfit() == 1 ? "_leo" : e.outfit() == 2 ? "_swim" : "";
                Identifier tex = new Identifier("wolfwife", "textures/entity/" + name + suffix + ".png");
                int id = color.applyAsInt(e);
                float[] rgb = id >= 0 ? DyeColor.byId(id).getColorComponents() : new float[] {
                    (fallback >> 16 & 255) / 255f, (fallback >> 8 & 255) / 255f, (fallback & 255) / 255f};
                if (!e.isInvisible()) renderModel(getContextModel(), tex, m, v, light, e, rgb[0], rgb[1], rgb[2]);
            }
        };
    }

    @Override
    public void onInitializeClient() {
        net.minecraft.client.gui.screen.ingame.HandledScreens.register(WolfWife.MENU, WifeScreen::new);
        EntityModelLayerRegistry.registerModelLayer(LAYER, WolfWifeClient::model);
        EntityRendererRegistry.register(WolfWife.WIFE, ctx ->
            new MobEntityRenderer<WifeEntity, BipedEntityModel<WifeEntity>>(ctx,
                    new WifeModel(ctx.getPart(LAYER)), 0.6f) {
                {
                    addFeature(new HeldItemFeatureRenderer<>(this, ctx.getHeldItemRenderer()));
                    addFeature(tint(this, "dress", 0x849E74, WifeEntity::dressColor));
                    addFeature(tint(this, "fur", 0xC48A55, WifeEntity::furColor));
                    addFeature(tint(this, "eyes", 0xD69632, WifeEntity::eyeColor));
                }
                @Override public Identifier getTexture(WifeEntity e) {
                    return new Identifier("wolfwife", "textures/entity/wife.png");
                }
                @Override protected void scale(WifeEntity e, MatrixStack m, float delta) { m.scale(1.35f, 1.35f, 1.35f); }
            });
    }
}
