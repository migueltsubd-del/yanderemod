package com.yanderemod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Companera yandere: te sigue, te protege con furia y te dice cosas inquietantes.
 */
public class YandereEntity extends TamableAnimal {

    private static final EntityDataAccessor<Integer> CHARACTER =
            SynchedEntityData.defineId(YandereEntity.class, EntityDataSerializers.INT);

    private static final int LINE_COUNT = 8;
    private int lineCooldown = 600;

    public YandereEntity(EntityType<? extends YandereEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2D, 4.0F, 2.0F, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // Protege al dueno: ataca a lo que lo dane o a lo que el ataque.
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHARACTER, 0);
    }

    public YandereCharacter getCharacter() {
        return YandereCharacter.byIndex(this.entityData.get(CHARACTER));
    }

    public void setCharacter(YandereCharacter character) {
        this.entityData.set(CHARACTER, character.ordinal());
        this.setCustomName(Component.literal(character.displayName));
        this.setCustomNameVisible(true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("YandereCharacter", this.entityData.get(CHARACTER));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(CHARACTER, tag.getInt("YandereCharacter"));
    }

    /** Nunca ataca a su dueno. */
    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isOwnedBy(target) && super.canAttack(target);
    }

    /** El dueno no puede lastimarla (ella lo ama, el no puede dejarla). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && this.isOwnedBy(attacker)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LivingEntity owner = this.getOwner();
        if (owner == null) {
            return;
        }

        // Furia yandere: si el dueno tiene poca vida, se vuelve mucho mas fuerte.
        if (this.tickCount % 20 == 0 && owner.getHealth() < owner.getMaxHealth() * 0.5F) {
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 1));
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
            serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    this.getX(), this.getY() + 2.0D, this.getZ(), 3, 0.3D, 0.2D, 0.3D, 0.0D);
        }

        // Corazones cuando esta cerca de su dueno.
        if (this.tickCount % 40 == 0 && this.distanceToSqr(owner) < 9.0D) {
            serverLevel.sendParticles(ParticleTypes.HEART,
                    this.getX(), this.getY() + 2.0D, this.getZ(), 1, 0.3D, 0.2D, 0.3D, 0.0D);
        }

        // Frases inquietantes de vez en cuando.
        if (--this.lineCooldown <= 0) {
            this.lineCooldown = 1200 + this.random.nextInt(1200);
            if (owner instanceof ServerPlayer player) {
                Component line = Component.translatable(
                        "yandere.line." + this.random.nextInt(LINE_COUNT), player.getName());
                player.sendSystemMessage(Component.empty()
                        .append(Component.literal(this.getCharacter().displayName)
                                .withStyle(ChatFormatting.LIGHT_PURPLE))
                        .append(Component.literal(": "))
                        .append(line.copy().withStyle(ChatFormatting.RED)));
            }
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }
}
