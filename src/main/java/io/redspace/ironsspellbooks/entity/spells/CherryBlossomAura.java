package io.redspace.ironsspellbooks.entity.spells;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Gentle aura around the caster that emits cherry leaves and pushes back hostile mobs.
 */
public class CherryBlossomAura extends AoeEntity implements io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible {

    public CherryBlossomAura(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setCircular();
        this.reapplicationDelay = 5;
        this.radiusPerTick = 0;
        this.radiusOnUse = 0;
        this.effectDuration = 0;
    }

    public CherryBlossomAura(Level level) {
        this(EntityRegistry.CHERRY_BLOSSOM_AURA.get(), level);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        var owner = getOwner();
        if (!(target instanceof LivingEntity living)) return false;
        if (owner != null && DamageSources.isFriendlyFireBetween(owner, living)) return false;
        return living instanceof Enemy && super.canHitEntity(target);
    }

    @Override
    public void applyEffect(LivingEntity target) {
        var owner = getOwner();
        if (owner == null) return;
        float strength = Math.max(0.1f, getDamage());
        Vec3 push = target.position().subtract(owner.position()).normalize().scale(strength);
        // Preserve some existing motion but bias outward
        target.setDeltaMovement(target.getDeltaMovement().add(push.x, Math.min(0.3, Math.max(0.08, push.y * 0.25)), push.z));
        target.hurtMarked = true;
    }

    @Override
    public float getParticleCount() {
        return 0.4f;
    }

    @Override
    protected float getParticleSpeedModifier() {
        return 0.0f;
    }

    @Override
    protected float particleYOffset() {
        return 0.2f;
    }

    @Override
    public Optional<ParticleOptions> getParticle() {
        // vanilla cherry leaf particle
        return Optional.of(ParticleTypes.CHERRY_LEAVES);
    }

    @Override
    public void tick() {
        super.tick();
        // follow owner tightly
        var owner = getOwner();
        if (owner != null) {
            this.setPos(owner.getX(), owner.getY(), owner.getZ());
        }
    }

    @Override
    public void onAntiMagic(MagicData magicData) {
        discard();
    }
}

