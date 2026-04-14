package net.grxmrexper;

import net.grxmrexper.entity.ThrownDaggerEntity;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.*;

public class Dagger extends Item {

	public static final int THROW_COOLDOWN_TICKS    = 200;
	public static final int TELEPORT_COOLDOWN_TICKS = 140;

	public Dagger(Settings settings) {
		super(settings);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(stack, world, entity, slot);

		if (entity instanceof PlayerEntity player) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, false, false, true));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, false, false, true));
		}
	}

	@Override
	public ActionResult use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		return player.isSneaking()
				? handleThrow(stack, world, player)
				: handleTeleport(stack, world, player);
	}

	private ActionResult handleThrow(ItemStack stack, World world, PlayerEntity player) {
		if (world.isClient()) return ActionResult.SUCCESS;

		long now = world.getTime();
		long lastThrow = stack.getOrDefault(DaggerMod.LAST_THROW_KEY, 0L);

		if (now - lastThrow < THROW_COOLDOWN_TICKS) {
			player.sendMessage(Text.literal("Throw on cooldown"), true);
			return ActionResult.FAIL;
		}

		ServerWorld serverWorld = (ServerWorld) world;
		ThrownDaggerEntity dagger = new ThrownDaggerEntity(world, player);

		Vec3d look = player.getRotationVec(1.0f).normalize().multiply(2.0);
		dagger.setVelocity(look.x, look.y, look.z);

		serverWorld.spawnEntity(dagger);
		stack.set(DaggerMod.LAST_THROW_KEY, now);

		return ActionResult.SUCCESS;
	}

	private ActionResult handleTeleport(ItemStack stack, World world, PlayerEntity player) {
		if (world.isClient()) return ActionResult.SUCCESS;

		long now = world.getTime();
		long lastTeleport = stack.getOrDefault(DaggerMod.LAST_TELEPORT_KEY, 0L);

		if (now - lastTeleport < TELEPORT_COOLDOWN_TICKS) {
			player.sendMessage(Text.literal("Teleport on cooldown"), true);
			return ActionResult.FAIL;
		}

		Vec3d eye = player.getEyePos();
		Vec3d look = player.getRotationVec(1.0f);
		Vec3d target = eye.add(look.multiply(64.0));

		HitResult hit = world.raycast(new RaycastContext(
				eye, target,
				RaycastContext.ShapeType.OUTLINE,
				RaycastContext.FluidHandling.NONE,
				player
		));

		Vec3d dest = (hit.getType() == HitResult.Type.BLOCK)
				? ((BlockHitResult) hit).getPos()
				: target;

		player.requestTeleport(dest.x, dest.y, dest.z);
		player.fallDistance = 0.0f;

		stack.set(DaggerMod.LAST_TELEPORT_KEY, now);

		return ActionResult.SUCCESS;
	}
}