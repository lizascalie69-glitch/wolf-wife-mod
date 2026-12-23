package wolfwife;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WolfWifeClient implements ClientModInitializer {
    static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier("wolfwife", "wife"), "main");

    static TexturedModelData model() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        ModelPartData head = data.getRoot().getChild("head");
        ModelPartData body = data.getRoot().getChild("body");
        head.addChild("left_ear", ModelPartBuilder.create().uv(64, 12).cuboid(1f, -13f, 0f, 2, 5, 1), ModelTransform.NONE);
        head.addChild("right_ear", ModelPartBuilder.create().uv(64, 12).cuboid(-3f, -13f, 0f, 2, 5, 1), ModelTransform.NONE);
        head.addChild("muzzle", ModelPartBuilder.create().uv(64, 0).cuboid(-1.5f, -3f, -11f, 3, 2, 7), ModelTransform.NONE);
        head.addChild("hair", ModelPartBuilder.create().uv(76, 20).cuboid(-4f, -8f, 4f, 8, 8, 1), ModelTransform.NONE);
        body.addChild("braid", ModelPartBuilder.create().uv(64, 20).cuboid(1.5f, 0f, -5f, 2, 11, 2), ModelTransform.NONE);
        body.addChild("chest", ModelPartBuilder.create().uv(64, 34).cuboid(-3.5f, 2f, -4f, 7, 3, 2), ModelTransform.NONE);
        body.addChild("hips", ModelPartBuilder.create().uv(64, 42).cuboid(-5f, 9f, -3f, 10, 4, 6), ModelTransform.NONE);
        body.addChild("skirt", ModelPartBuilder.create().uv(64, 56).cuboid(-5.5f, 13f, -3.5f, 11, 7, 7), ModelTransform.NONE);
        body.addChild("apron", ModelPartBuilder.create().uv(100, 0).cuboid(-3f, 9f, -4.5f, 6, 10, 1), ModelTransform.NONE);
        body.addChild("tail", ModelPartBuilder.create().uv(96, 20).cuboid(-2.5f, 0f, 0f, 5, 13, 5),
            ModelTransform.of(0, 9, 3, 0.7f, 0, 0));
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, WolfWifeClient::model);
        EntityRendererRegistry.register(WolfWife.WIFE, ctx ->
            new MobEntityRenderer<WifeEntity, BipedEntityModel<WifeEntity>>(ctx,
                    new BipedEntityModel<>(ctx.getPart(LAYER)), 0.6f) {
                @Override public Identifier getTexture(WifeEntity e) {
                    return new Identifier("wolfwife", "textures/entity/wife.png");
                }
                @Override protected void scale(WifeEntity e, MatrixStack m, float delta) { m.scale(1.25f, 1.25f, 1.25f); }
            });
    }
}
