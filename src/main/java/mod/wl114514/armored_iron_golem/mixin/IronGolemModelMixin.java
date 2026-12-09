package mod.wl114514.armored_iron_golem.mixin;

import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IronGolemModel.class)
public class IronGolemModelMixin<T extends IronGolem> {

    @Shadow @Final private ModelPart rightArm;
    @Shadow @Final private ModelPart leftArm;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void onSetupAnim(T golem, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (golem.getMainHandItem().is(Items.BOW) && golem.isAggressive() || golem.getMainHandItem().is(Items.CROSSBOW) && golem.isAggressive()) {
            this.rightArm.xRot = -1.5f;
        }
        if (golem.getOffhandItem().is(Items.BOW) && golem.isAggressive() || golem.getOffhandItem().is(Items.CROSSBOW) && golem.isAggressive()) {
            this.leftArm.xRot = -1.5f;
        }
    }
}