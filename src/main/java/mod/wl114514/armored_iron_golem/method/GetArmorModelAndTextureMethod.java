package mod.wl114514.armored_iron_golem.method;

import com.google.common.collect.Maps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.Map;

public class GetArmorModelAndTextureMethod {
    public static boolean usesInnerModel(EquipmentSlot p_117129_) {
        return p_117129_ == EquipmentSlot.LEGS;
    }
    public static final Map<String, ResourceLocation> ARMOR_LOCATION_CACHE = Maps.newHashMap();
    public static ResourceLocation getArmorResource(Entity entity, ItemStack stack, EquipmentSlot slot, @Nullable String type) {
        ArmorItem item = (ArmorItem)stack.getItem();
        String texture = item.getMaterial().getName();
        String domain = "minecraft";
        int idx = texture.indexOf(58);
        if (idx != -1) {
            domain = texture.substring(0, idx);
            texture = texture.substring(idx + 1);
        }

        String s1 = String.format(Locale.ROOT, "%s:textures/models/armor/%s_layer_%d%s.png", domain, texture, usesInnerModel(slot) ? 2 : 1, type == null ? "" : String.format(Locale.ROOT, "_%s", type));
        s1 = ForgeHooksClient.getArmorTexture(entity, stack, s1, slot, type);
        ResourceLocation resourcelocation = ARMOR_LOCATION_CACHE.get(s1);
        if (resourcelocation == null) {
            resourcelocation = new ResourceLocation(s1);
            ARMOR_LOCATION_CACHE.put(s1, resourcelocation);
        }

        return resourcelocation;
    }

    /*--------------------------------------------------------*/
    public static HumanoidModel<?> getArmorModel(LivingEntity entity, ItemStack itemStack, EquipmentSlot slot, HumanoidModel<?> baseModel) {
        
        if (itemStack.isEmpty() || !(itemStack.getItem() instanceof ArmorItem)) {
            return null;
        }

        Minecraft mc = Minecraft.getInstance();
        EntityModelSet modelSet = mc.getEntityModels();
        
        if (baseModel == null) {
            if (slot == EquipmentSlot.LEGS) {
                baseModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
            } else {
                baseModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
            }
        }
        
        baseModel.young = entity.isBaby();
        baseModel.crouching = entity.isCrouching();
        baseModel.riding = entity.isVehicle();
        baseModel.swimAmount = entity.getSwimAmount(0);
        //HumanoidModel<?> entityModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.PLAYER));
        //entityModel.copyPropertiesTo(baseModel);
        baseModel.setAllVisible(false);
        switch (slot) {
            case HEAD:
                baseModel.head.visible = true;
                break;
            case CHEST:
                baseModel.body.visible = true;
                baseModel.rightArm.visible = true;
                baseModel.leftArm.visible = true;
                break;
            case LEGS:
                baseModel.body.visible = true;
                baseModel.rightLeg.visible = true;
                baseModel.leftLeg.visible = true;
                break;
            case FEET:
                baseModel.rightLeg.visible = true;
                baseModel.leftLeg.visible = true;
                break;
        }
        return baseModel;
    }
}
