package mod.wl114514.armored_iron_golem.client.layer.iron_golem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.IronGolem;

public class EnchantGolemLayer extends RenderLayer<IronGolem, IronGolemModel<IronGolem>> {
    public EnchantGolemLayer(RenderLayerParent<IronGolem, IronGolemModel<IronGolem>> p_117346_) {
        super(p_117346_);
    }
    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, IronGolem entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isInvisible() && entity.getItemBySlot(EquipmentSlot.MAINHAND).hasFoil()) {
            VertexConsumer glintBuffer = bufferSource.getBuffer(RenderType.entityGlint());
            this.getParentModel().renderToBuffer(poseStack, glintBuffer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0f), 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
