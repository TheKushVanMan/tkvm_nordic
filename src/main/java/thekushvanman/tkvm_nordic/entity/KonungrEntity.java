package thekushvanman.tkvm_nordic.entity;

import thekushvanman.tkvm_nordic.entity.ai.NordicHurtByTargetGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import thekushvanman.tkvm_nordic.init.ModSounds;

import net.minecraftforge.common.ForgeMod;

import thekushvanman.tkvm_nordic.init.ModItems;

public class KonungrEntity extends Monster implements NordicFaction {

    private float lastDamageAmount = 0.0F;

    public KonungrEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);

        // Never drop spawn equipment on death.
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.0F);
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.HAND_AXE.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.HAND_AXE.get()));
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.GALLOWGLASS_HELMET.get()));

        ItemStack gambeson = new ItemStack(ModItems.GALLOWGLASS_GAMBESON.get());
        if (gambeson.getItem() instanceof DyeableLeatherItem dyeable) {
            dyeable.setColor(gambeson, 0xE8D9A0); // off-white / pale yellow
        }
        this.setItemSlot(EquipmentSlot.CHEST, gambeson);

        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.HAUBERK_LEGGINGS.get()));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(1, new NordicHurtByTargetGoal(this));
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        this.lastDamageAmount = pAmount;
        return super.hurt(pSource, pAmount);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        if (lastDamageAmount >= 30.0F) {
            return ModSounds.VIKING_HIGH_PAIN.get();
        } else if (lastDamageAmount >= 20.0F) {
            return ModSounds.VIKING_MEDIUM_PAIN.get();
        } else {
            return ModSounds.VIKING_LOW_PAIN.get();
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VIKING_DEATH.get();
    }

    // ---- No drops: no loot-table items, no equipment, no experience ----

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // Skips the whole despawn check, including other mods forcing a despawn through Forge's event.
    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        NordicFaction.logDiscard(this, reason);
        super.remove(reason);
    }

}