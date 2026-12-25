package thekushvanman.tkvm_nordic.entity;

import thekushvanman.tkvm_nordic.entity.ai.NordicHurtByTargetGoal;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import thekushvanman.tkvm_nordic.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.common.ForgeMod;
import thekushvanman.tkvm_nordic.entity.ai.PatrolRoadGoal;
import thekushvanman.tkvm_nordic.init.ModItems;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

public class KriegsmanEntity extends Monster implements NordicFaction {

    private static final RegistryObject<Item>[] WEAPON_POOL = new RegistryObject[] {
            ModItems.NORSE_LONGSWORD,
            ModItems.NORSE_SWORD,
            ModItems.HAND_AXE,
            ModItems.SHORT_SPEAR
    };

    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(KriegsmanEntity.class, EntityDataSerializers.INT);

    public static final int VARIANT_COUNT = 3;

    public KriegsmanEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);

        // Never drop spawn equipment on death.
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.0F);
        }

        RegistryObject<Item> weapon = WEAPON_POOL[this.random.nextInt(WEAPON_POOL.length)];
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon.get()));

        if (this.random.nextFloat() < 0.5F) { // 50% chance to carry a shield
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.ROUNDSHIELD.get()));
        }

        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.NASAL_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.HAUBERK.get()));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, variant);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData,
                                        @Nullable CompoundTag tag) {
        this.setVariant(this.random.nextInt(VARIANT_COUNT));
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setVariant(tag.getInt("Variant"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new PatrolRoadGoal(this, 0.8D, 100, 200));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(1, new NordicHurtByTargetGoal(this));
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

    // ---- Voice: shares the male Nordic villager voice set ----

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.NORDIC_MALE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NORDIC_MALE_DEATH.get();
    }
}
