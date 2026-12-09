package mod.wl114514.armored_iron_golem.client.layer.iron_golem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mod.wl114514.armored_iron_golem.method.GetArmorModelAndTextureMethod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.registries.ForgeRegistries;

public class IronGolemArmorLayer extends RenderLayer<IronGolem, IronGolemModel<IronGolem>> {
    private final HumanoidModel<?> innerModel;
    private final HumanoidModel<?> outerModel;
    public IronGolemArmorLayer(RenderLayerParent<IronGolem, IronGolemModel<IronGolem>> parent,HumanoidModel<?> innerModel,HumanoidModel<?> outerModel) {
        super(parent);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, IronGolem entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        this.getParentModel().setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        renderArmorSlot(poseStack, bufferSource, packedLight, entity, EquipmentSlot.HEAD,this.getArmorModel(EquipmentSlot.HEAD));
        renderArmorSlot(poseStack, bufferSource, packedLight, entity, EquipmentSlot.CHEST,this.getArmorModel(EquipmentSlot.CHEST));
        renderArmorSlot(poseStack, bufferSource, packedLight, entity, EquipmentSlot.LEGS,this.getArmorModel(EquipmentSlot.LEGS));
        renderArmorSlot(poseStack, bufferSource, packedLight, entity, EquipmentSlot.FEET,this.getArmorModel(EquipmentSlot.FEET));
    }

    private void renderArmorSlot(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, IronGolem entity, EquipmentSlot slot,HumanoidModel<?> model) {
        ItemStack armorStack = entity.getItemBySlot(slot);
        if (armorStack.isEmpty())
            return;
        var armorModel = getArmorModelHook(entity,armorStack,slot,model);

        if (armorModel == null)
            return;
        ResourceLocation texture = GetArmorModelAndTextureMethod.getArmorResource(entity, armorStack, slot, null);
        poseStack.pushPose();

        IronGolemModel<IronGolem> parentModel = this.getParentModel();

        if(armorModel instanceof HumanoidModel<?> humanoidModel) {
            setModelVisibility(humanoidModel, slot);
        }
        applyTransformations(poseStack, slot,entity.getItemBySlot(slot));

        if(armorModel instanceof HumanoidModel<?>){
            copyIronGolemPropertiesToHumanoid(parentModel, (HumanoidModel) armorModel);
        }
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(bufferSource, RenderType.armorCutoutNoCull(texture), false, armorStack.hasFoil());

        armorModel.renderToBuffer(poseStack, vertexConsumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0f), 1.0f, 1.0f, 1.0f, 1.0f);

        poseStack.popPose();
    }

    private void copyIronGolemPropertiesToHumanoid(IronGolemModel<IronGolem> source, HumanoidModel<IronGolem> target) {
        target.head.xRot = source.head.xRot;
        target.head.yRot = source.head.yRot;
        target.head.zRot = source.head.zRot;

        target.hat.xRot = source.head.xRot;
        target.hat.yRot = source.head.yRot;
        target.hat.zRot = source.head.zRot;

        target.body.xRot = source.root.xRot;
        target.body.yRot = source.root.yRot;
        target.body.zRot = source.root.zRot;

        target.rightArm.xRot = source.rightArm.xRot;
        target.rightArm.yRot = source.rightArm.yRot;
        target.rightArm.zRot = source.rightArm.zRot;

        target.leftArm.xRot = source.leftArm.xRot;
        target.leftArm.yRot = source.leftArm.yRot;
        target.leftArm.zRot = source.leftArm.zRot;

        target.rightLeg.xRot = source.rightLeg.xRot;
        target.rightLeg.yRot = source.rightLeg.yRot;
        target.rightLeg.zRot = source.rightLeg.zRot;

        target.leftLeg.xRot = source.leftLeg.xRot;
        target.leftLeg.yRot = source.leftLeg.yRot;
        target.leftLeg.zRot = source.leftLeg.zRot;

        target.attackTime = source.attackTime;
        target.riding = source.riding;
        target.young = source.young;
    }


    protected Model getArmorModelHook(IronGolem entity, ItemStack itemStack, EquipmentSlot slot, HumanoidModel<?> model) {
        return ForgeHooksClient.getArmorModel(entity, itemStack, slot, model);
    }

    private void setModelVisibility(HumanoidModel<?> model, EquipmentSlot slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD:
                model.head.visible = true;
                break;
            case CHEST:
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
                break;
            case LEGS:
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
            case FEET:
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
        }
    }

    private HumanoidModel<?> getArmorModel(EquipmentSlot slot) {
        return this.usesInnerModel(slot) ? this.innerModel : this.outerModel;
    }

    private boolean usesInnerModel(EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS;
    }

    public static void applyTransformations(PoseStack poseStack, EquipmentSlot slot,ItemStack itemStack) {
        // - == +
        float scaleX;
        float scaleY;
        float scaleZ;
        float translateX = 0;
        float translateY = 0;
        float translateZ = 0;
        switch (slot) {
            case HEAD:
                scaleX = 1.15f;
                scaleY = 1.15f;
                scaleZ = 1.15f;
                translateY = -0.59f;
                translateZ = -0.25f;
                break;
            case CHEST:
                scaleX = 1.8f;
                scaleY = 2.0f;
                scaleZ = 2.2f;
                translateY = -0.35f;
                break;
            case LEGS:
                scaleX = 1.9f;
                scaleY = 1.9f;
                scaleZ = 1.7f;
                translateY = -0.6f;
                break;
            case FEET:
                scaleX = 1.9f;
                scaleY = 1.9f;
                scaleZ = 1.9f;
                translateY = -0.6f;
                break;
            default:
                scaleX = 1.0f;
                scaleY = 1.0f;
                scaleZ = 1.0f;
        }

        poseStack.scale(scaleX, scaleY, scaleZ);
        poseStack.translate(translateX, translateY, translateZ);
    }
}