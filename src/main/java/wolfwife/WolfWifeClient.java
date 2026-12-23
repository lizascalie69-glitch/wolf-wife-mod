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
        head.addChild("left_ear", ModelPartBuilder.create().uv(0, 32).cuboid(1, -12, -1, 3, 4, 2), ModelTransform.NONE);
        head.addChild("right_ear", ModelPartBuilder.create().uv(0, 32).cuboid(-4, -12, -1, 3, 4, 2), ModelTransform.NONE);
        head.addChild("snout", ModelPartBuilder.create().uv(16, 32).cuboid(-2, -3, -7, 4, 3, 3), ModelTransform.NONE);
        body.addChild("tail", ModelPartBuilder.create().uv(32, 32).cuboid(-2, 0, 0, 4, 12, 4),
            ModelTransform.of(0, 9, 2, 0.6f, 0, 0));
        body.addChild("skirt", ModelPartBuilder.create().uv(0, 48).cuboid(-4.5f, 11, -2.5f, 9, 7, 5), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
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
