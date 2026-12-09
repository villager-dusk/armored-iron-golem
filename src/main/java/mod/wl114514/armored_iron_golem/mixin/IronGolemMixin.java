package mod.wl114514.armored_iron_golem.mixin;

import mod.wl114514.armored_iron_golem.method.Method_114514;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

@Mixin(IronGolem.class)
public class IronGolemMixin {
    private static int pickupCooldown = 0;
    private IronGolem ironGolem = (IronGolem) (Object)this;
    private int seeTime;
    private final double speedModifier = 1;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;
    public int attackTime = - 1;

    /*
    /**
     * @author 114514
     * @reason more clever


    @Overwrite
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.FOLLOW_RANGE,45f).add(Attributes.ARMOR,5f);
    }
    */

    @Inject(
            method = "createAttributes",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void ooo(CallbackInfoReturnable<AttributeSupplier.Builder> cir){
        cir.cancel();
        cir.setReturnValue(Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.FOLLOW_RANGE,45f).add(Attributes.ARMOR,5f));
    }

    @Inject(
            method = "aiStep",
            at = @At("HEAD")
    )
    private void sb3(CallbackInfo ci) {
        if (pickupCooldown > 0) {
            pickupCooldown--;
            return;
        }
        if(ironGolem.isAlive()) {
            final Vec3 box = new Vec3(ironGolem.getX(), ironGolem.getY(), ironGolem.getZ());
            List<ItemEntity> entityInBox = ironGolem.level.getEntitiesOfClass(ItemEntity.class, new AABB(box, box).inflate(4 / 2d), e -> e != null && e.isAlive() && !e.getItem().isEmpty()).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(box))).toList();
            for (ItemEntity entityiterator : entityInBox) {
                ItemStack itemStack = entityiterator.getItem();
                if (entityiterator.distanceToSqr(ironGolem) > 4.0) continue;
                if (itemStack.getItem() instanceof ArmorItem armorItem) {
                    EquipmentSlot slot = armorItem.getEquipmentSlot();
                    ItemStack currentArmor = ironGolem.getItemBySlot(slot);
                    if (currentArmor.isEmpty()) {
                        ironGolem.setItemSlot(slot, itemStack.copy());
                        entityiterator.discard();
                        pickupCooldown = 5;
                        ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                        break;
                    }
                } else if (isItem(itemStack)) {
                    ItemStack mainHand = ironGolem.getMainHandItem();
                    if (mainHand.isEmpty()) {
                        ironGolem.setItemSlot(EquipmentSlot.MAINHAND, itemStack.copy());
                        entityiterator.discard();
                        pickupCooldown = 5;
                        ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                        break;
                    } else {
                        ItemStack offHand = ironGolem.getOffhandItem();
                        if (offHand.isEmpty()) {
                            ironGolem.setItemSlot(EquipmentSlot.OFFHAND, itemStack.copy());
                            entityiterator.discard();
                            pickupCooldown = 5;
                            ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                            break;
                        }
                    }
                }
            }
        }
    }

    private boolean isItem(ItemStack stack) {
        return !(stack.getItem() instanceof ArmorItem);
    }

    @Inject(
            method = "doHurtTarget",
            at = @At("HEAD"),
            cancellable = true
    )
    private void byd(Entity target, CallbackInfoReturnable<Boolean> cir){
        if(ironGolem.level instanceof ServerLevel && !ironGolem.getMainHandItem().isEmpty() || ironGolem.level instanceof ServerLevel && !ironGolem.getOffhandItem().isEmpty()) {
            if(!hasRangedWeapon(ironGolem)) {
                if (Math.random() > 0.1) {
                    ((ServerLevel) ironGolem.level()).sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), new Random().nextInt(15), 0.1, 0.0, 0.1, 0.2);
                }
                double d0 = -Mth.sin(ironGolem.getYRot() * 0.017453292F);
                double d1 = Mth.cos(ironGolem.getYRot() * 0.017453292F);
                if (Math.random() > 0.1 && ironGolem.getMainHandItem().getItem() instanceof SwordItem || Math.random() > 0.1 && ironGolem.getOffhandItem().getItem() instanceof SwordItem) {
                    Method_114514.play_sound(ironGolem, "entity.player.attack.sweep", 2f, 1f);
                    ((ServerLevel) ironGolem.level()).sendParticles(ParticleTypes.SWEEP_ATTACK, ironGolem.getX() + d0, ironGolem.getY(0.5), ironGolem.getZ() + d1, 0, d0, 0.0, d1, 0.0);
                    final Vec3 box = new Vec3(target.getX(), target.getY(), target.getZ());
                    List<Entity> entityInBox = ironGolem.level.getEntitiesOfClass(Entity.class, new AABB(box, box).inflate(4 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(box))).toList();
                    for (Entity entityiterator : entityInBox) {
                        if (entityiterator instanceof LivingEntity && entityiterator != ironGolem) {
                            entityiterator.hurt(ironGolem.level.damageSources().mobAttack(ironGolem), (float) (((ironGolem.getMainHandItem().isEmpty() ? 0 : ironGolem.getMainHandItem().getDamageValue()) + (ironGolem.getOffhandItem().isEmpty() ? 0 : ironGolem.getOffhandItem().getDamageValue() + ironGolem.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2)) / entityInBox.size()));
                            System.err.println((float) (((ironGolem.getMainHandItem().isEmpty() ? 0 : ironGolem.getMainHandItem().getDamageValue()) + (ironGolem.getOffhandItem().isEmpty() ? 0 : ironGolem.getOffhandItem().getDamageValue()) + ironGolem.getAttributeValue(Attributes.ATTACK_DAMAGE)) / entityInBox.size()));
                        }
                    }
                } else {
                    float damage2 = target instanceof Mob mob ? (float) (mob.getMaxHealth() * 0.1 * new Random().nextFloat(1.25f)) : ironGolem.getMainHandItem().getDamageValue();
                    ((ServerLevel) ironGolem.level).sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), (int) (60 + new Random().nextInt(10) + (ironGolem.getMainHandItem().isEmpty() ? 0 : ironGolem.getMainHandItem().getDamageValue()) + (ironGolem.getOffhandItem().isEmpty() ? 0 : ironGolem.getOffhandItem().getDamageValue()) + ironGolem.getAttributeValue(Attributes.ATTACK_DAMAGE) + damage2), 0, 0, 0, 0.6f + new Random().nextFloat(0.2f));
                    target.hurt(ironGolem.level.damageSources().mobAttack(ironGolem), damage2);
                    Method_114514.play_sound(target, "entity.player.attack.crit", 2f, 1f);
                }
            }
        }
        if(hasRangedWeapon(ironGolem)){
            cir.cancel();
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "doHurtTarget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"),
            cancellable = true
    )
    private void byd2(Entity target, CallbackInfoReturnable<Boolean> cir){
        if(!ironGolem.getMainHandItem().isEmpty() || !ironGolem.getOffhandItem().isEmpty()){
            cir.cancel();
        }
    }

    @Unique
    private int attackCooldown = 0;

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void onAiStep(CallbackInfo ci) {
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (!ironGolem.level().isClientSide && ironGolem.getTarget() != null) {
            LivingEntity target = ironGolem.getTarget();
            if (hasRangedWeapon(ironGolem) && ironGolem.hasLineOfSight(target) && attackCooldown <= 0) {
                performRangedAttack(ironGolem, target);
            }
        }

        if (hasRangedWeapon(ironGolem)) {
            LivingEntity livingentity = ironGolem.getTarget();
            if (livingentity != null) {
                double d0 = ironGolem.distanceToSqr(livingentity.getX(), livingentity.getY(), livingentity.getZ());
                boolean flag = ironGolem.getSensing().hasLineOfSight(livingentity);
                boolean flag1 = this.seeTime > 0;
                if (flag != flag1) {
                    this.seeTime = 0;
                }
                if (flag) {
                    ++this.seeTime;
                } else {
                    --this.seeTime;
                }
                if (!(d0 > 49) && this.seeTime >= 20) {
                    ironGolem.getNavigation().stop();
                    ++this.strafingTime;
                } else {
                    ironGolem.getNavigation().moveTo(livingentity, this.speedModifier);
                    this.strafingTime = -1;
                }

                if (this.strafingTime >= 20) {
                    if ((double) ironGolem.getRandom().nextFloat() < 0.3) {
                        this.strafingClockwise = !this.strafingClockwise;
                    }

                    if ((double) ironGolem.getRandom().nextFloat() < 0.3) {
                        this.strafingBackwards = !this.strafingBackwards;
                    }

                    this.strafingTime = 0;
                }

                if (this.strafingTime > -1) {
                    if (d0 > (double) (49 * 0.75F)) {
                        this.strafingBackwards = false;
                    } else if (d0 < (double) (49 * 0.25F)) {
                        this.strafingBackwards = true;
                    }

                    ironGolem.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
                    Entity entity = ironGolem.getControlledVehicle();
                    if (entity instanceof Mob mob) {
                        mob.lookAt(livingentity, 30.0F, 30.0F);
                    }

                    ironGolem.lookAt(livingentity, 30.0F, 30.0F);
                } else {
                    ironGolem.getLookControl().setLookAt(livingentity, 30.0F, 30.0F);
                }

                if (ironGolem.isUsingItem()) {
                    if (!flag && this.seeTime < -60) {
                        ironGolem.stopUsingItem();
                    } else if (flag) {
                        int i = ironGolem.getTicksUsingItem();
                        if (i >= 20) {
                            ironGolem.stopUsingItem();
                            performRangedAttack(ironGolem, livingentity);
                            //this.attackTime = this.attackIntervalMin;
                        }
                    }
                } else if (--this.attackTime <= 0 && this.seeTime >= -60) {
                    ironGolem.startUsingItem(InteractionHand.MAIN_HAND);
                    ironGolem.startUsingItem(InteractionHand.OFF_HAND);
                }
            }
        }
    }

    @Unique
    private boolean hasRangedWeapon(IronGolem golem) {
        ItemStack mainHand = golem.getMainHandItem();
        ItemStack offHand = golem.getOffhandItem();
        return mainHand.is(Items.BOW) || offHand.is(Items.BOW) || mainHand.is(Items.CROSSBOW) || offHand.is(Items.CROSSBOW);
    }

    @Unique
    private void performRangedAttack(IronGolem golem, LivingEntity target) {
        if(golem.isAlive()) {
            golem.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            if (golem.getOffhandItem().getItem() instanceof BowItem || golem.getOffhandItem().getItem() instanceof CrossbowItem) {
                Arrow arrow2 = new Arrow(golem.level(), golem);
                double dx2 = target.getX() - (golem.getX() + Math.cos(golem.yBodyRot * Math.PI / 180.0) * 0.5);
                double dz2 = target.getZ() - (golem.getZ() + Math.sin(golem.yBodyRot * Math.PI / 180.0) * 0.5);
                double dy2 = target.getY(0.333) - arrow2.getY();
                double horizontalDist2 = Math.sqrt(dx2 * dx2 + dz2 * dz2);

                golem.playSound((golem.getOffhandItem().getItem() instanceof BowItem || golem.getMainHandItem().getItem() instanceof BowItem) ? SoundEvents.SKELETON_SHOOT : SoundEvents.CROSSBOW_SHOOT, 1.0f, 1.0f);
                arrow2.shoot(dx2, dy2 + horizontalDist2 * 0.2, dz2, 1.6f, 2.0f);
                arrow2.setBaseDamage(8.0);
                arrow2.setOwner(golem);
                golem.level().addFreshEntity(arrow2);

                golem.swing(InteractionHand.OFF_HAND);
            }

            if (golem.getMainHandItem().getItem() instanceof BowItem || golem.getMainHandItem().getItem() instanceof CrossbowItem) {
                Arrow arrow3 = new Arrow(golem.level(), golem);
                double dx3 = target.getX() - (golem.getX() - Math.cos(golem.yBodyRot * Math.PI / 180.0) * 0.5);
                double dz3 = target.getZ() - (golem.getZ() - Math.sin(golem.yBodyRot * Math.PI / 180.0) * 0.5);
                double dy3 = target.getY(0.333) - arrow3.getY();
                double horizontalDist3 = Math.sqrt(dx3 * dx3 + dz3 * dz3);

                golem.playSound((golem.getOffhandItem().getItem() instanceof BowItem || golem.getMainHandItem().getItem() instanceof BowItem) ? SoundEvents.SKELETON_SHOOT : SoundEvents.CROSSBOW_SHOOT, 1.0f, 1.0f);
                arrow3.shoot(dx3, dy3 + horizontalDist3 * 0.2, dz3, 1.6f, 2.0f);
                arrow3.setBaseDamage(8.0);
                arrow3.setOwner(golem);
                golem.level().addFreshEntity(arrow3);

                golem.swing(InteractionHand.MAIN_HAND);
            }

            attackCooldown = 50;
        }
    }
}