package com.stinkymod;

import com.stinkymod.entity.FlyEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class FlyEntityModel extends EntityModel<FlyEntity> {
    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public FlyEntityModel(ModelPart root) {
        this.body = root.getChild("body");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        // Body - tiny black cube
        modelPartData.addChild("body",
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        // Left wing - flat plane
        modelPartData.addChild("left_wing",
            ModelPartBuilder.create()
                .uv(0, 3)
                .cuboid(0.0F, 0.0F, -0.5F, 1.5F, 0.1F, 1.0F),
            ModelTransform.pivot(0.5F, -0.3F, 0.0F));

        // Right wing - flat plane
        modelPartData.addChild("right_wing",
            ModelPartBuilder.create()
                .uv(0, 3)
                .cuboid(-1.5F, 0.0F, -0.5F, 1.5F, 0.1F, 1.0F),
            ModelTransform.pivot(-0.5F, -0.3F, 0.0F));

        return TexturedModelData.of(modelData, 8, 8);
    }

    @Override
    public void setAngles(FlyEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Fast wing flapping
        float flapAngle = (float)Math.sin(animationProgress * 2.0F) * 0.7F;
        leftWing.roll = -0.3F - flapAngle;
        rightWing.roll = 0.3F + flapAngle;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        body.render(matrices, vertices, light, overlay, color);
        leftWing.render(matrices, vertices, light, overlay, color);
        rightWing.render(matrices, vertices, light, overlay, color);
    }
}
