package com.stinkymod;

import com.stinkymod.entity.FlyEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class FlyEntityRenderer extends EntityRenderer<FlyEntity> {
    public static final EntityModelLayer FLY_LAYER = new EntityModelLayer(Identifier.of(StinkyMod.MOD_ID, "fly"), "main");
    private static final Identifier TEXTURE = Identifier.of(StinkyMod.MOD_ID, "textures/entity/fly.png");
    private final FlyEntityModel model;

    public FlyEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new FlyEntityModel(context.getPart(FLY_LAYER));
        this.shadowRadius = 0.1F;
    }

    @Override
    public void render(FlyEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        // Move to entity position and scale down to tiny fly size
        matrices.scale(0.2F, 0.2F, 0.2F);

        // Rotate to face movement direction
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));

        // Animate wings
        float animProgress = (entity.age + tickDelta) * 0.5F;
        this.model.setAngles(entity, 0, 0, animProgress, 0, 0);

        // Get vertex consumer and render
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        this.model.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV, 0xFF222222);

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(FlyEntity entity) {
        return TEXTURE;
    }
}
