package net.grxmrexper.entity;

import net.grxmrexper.DaggerMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class ThrownDaggerEntity extends ThrownItemEntity {

    private static final float MIN_DAMAGE = 5.0f;
    private static final float MAX_DAMAGE = 20.0f;
    private static final float MAX_RANGE  = 10.0f;

    private double originX;
    private double originY;
    private double originZ;

    // Required by EntityType registry
    public ThrownDaggerEntity(EntityType<? extends ThrownDaggerEntity> type, World world) {
        super(type, world);
    }

    // Used when throwing from a player
    public ThrownDaggerEntity(World world, LivingEntity owner) {
        super(DaggerMod.THROWN_DAGGER_ENTITY, world);
        this.setOwner(owner);
        this.setPosition(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        this.originX = owner.getX();
        this.originY = owner.getEyeY();
        this.originZ = owner.getZ();
    }

    @Override
    protected Item getDefaultItem() {
        return DaggerMod.DAGGER_ITEM;
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        // getEntityWorld() is the Yarn name in 1.21.9+ (was getWorld() before)
        if (!(this.getEntityWorld() instanceof ServerWorld serverWorld)) return;

        if (entityHitResult.getEntity() instanceof LivingEntity target) {
            double dist = Math.sqrt(
                    Math.pow(this.getX() - originX, 2) +
                            Math.pow(this.getY() - originY, 2) +
                            Math.pow(this.getZ() - originZ, 2)
            );
            double clamped = Math.min(dist, MAX_RANGE);
            float damage = MIN_DAMAGE + (float)(clamped / MAX_RANGE) * (MAX_DAMAGE - MIN_DAMAGE);
            target.damage(serverWorld, serverWorld.getDamageSources().thrown(this, this.getOwner()), damage);
        }
        this.discard();
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            this.discard();
        }
    }
}