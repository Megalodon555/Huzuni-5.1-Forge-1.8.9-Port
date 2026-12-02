package net.halalaboos.mcwrapper.impl.mixin.client;

import net.halalaboos.mcwrapper.api.MCWrapper;
import net.halalaboos.mcwrapper.api.client.Controller;
import net.halalaboos.mcwrapper.api.entity.Entity;
import net.halalaboos.mcwrapper.api.entity.living.player.GameType;
import net.halalaboos.mcwrapper.api.entity.living.player.Hand;
import net.halalaboos.mcwrapper.api.event.player.BlockDigEvent;
import net.halalaboos.mcwrapper.api.item.ItemStack;
import net.halalaboos.mcwrapper.api.util.enums.ActionResult;
import net.halalaboos.mcwrapper.api.util.enums.ClickType;
import net.halalaboos.mcwrapper.api.util.enums.Face;
import net.halalaboos.mcwrapper.api.util.math.Vector3d;
import net.halalaboos.mcwrapper.api.util.math.Vector3i;
import net.halalaboos.mcwrapper.impl.Convert;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP implements Controller {

	@Shadow private float curBlockDamageMP;
	@Shadow private int blockHitDelay;
	@Shadow private boolean isHittingBlock;
	@Shadow public abstract float getBlockReachDistance();
	@Shadow public abstract void resetBlockRemoving();
	@Shadow public abstract void updateController();
	@Shadow public abstract WorldSettings.GameType getCurrentGameType();
	@Shadow public abstract boolean onPlayerDestroyBlock(BlockPos pos, EnumFacing side);

	@Shadow public abstract boolean onPlayerRightClick(EntityPlayerSP player, WorldClient worldIn, net.minecraft.item.ItemStack stack, BlockPos pos, EnumFacing direction, Vec3 vec);

	@Shadow public abstract net.minecraft.item.ItemStack windowClick(int windowId, int slotId, int mouseButton, int mode, EntityPlayer player);

	@Shadow public abstract boolean func_178894_a(EntityPlayer player, net.minecraft.entity.Entity target, MovingObjectPosition ray);
	@Shadow public abstract boolean interactWithEntitySendPacket(EntityPlayer player, net.minecraft.entity.Entity target);

	@Shadow public abstract void attackEntity(EntityPlayer playerIn, net.minecraft.entity.Entity targetEntity);

	@Shadow public abstract boolean sendUseItem(EntityPlayer player, World worldIn, net.minecraft.item.ItemStack stack);

	private BlockDigEvent blockDigEvent;

	@Inject(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;curBlockDamageMP:F", ordinal = 0, shift = At.Shift.BEFORE))
	public void addBlockDigEvent(BlockPos pos, EnumFacing facing, CallbackInfoReturnable<Boolean> ci) {
		this.blockDigEvent = new BlockDigEvent(Convert.from(pos), this.curBlockDamageMP, facing.ordinal());
		MCWrapper.getEventManager().publish(this.blockDigEvent);
		this.curBlockDamageMP = this.blockDigEvent.progress;
	}

	@Redirect(method = "onPlayerDamageBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getPlayerRelativeBlockHardness(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/BlockPos;)F"))
	public float getModifiedHardness(Block block, EntityPlayer player, World worldIn, BlockPos pos) {
		return block.getPlayerRelativeBlockHardness(player, worldIn, pos) * blockDigEvent.multiplier;
	}

	@Override
	public float getBlockDamage() {
		return curBlockDamageMP;
	}

	@Override
	public void setBlockDamage(float damage) {
		this.curBlockDamageMP = damage;
	}

	@Override
	public int getHitDelay() {
		return blockHitDelay;
	}

	@Override
	public void setHitDelay(int hitDelay) {
		this.blockHitDelay = hitDelay;
	}

	@Override
	public boolean isHittingBlock() {
		return isHittingBlock;
	}

	@Override
	public float getBlockReach() {
		return getBlockReachDistance();
	}

	@Override
	public void resetDigging() {
		resetBlockRemoving();
	}

	@Override
	public void update() {
		updateController();
	}

	@Override
	public GameType getGameType() {
		return GameType.values()[getCurrentGameType().ordinal()];
	}

	@Override
	public boolean onBlockDestroy(Vector3i blockPosition) {
		MovingObjectPosition hit = Convert.mouseOver();
		EnumFacing side = hit != null && hit.sideHit != null ? hit.sideHit : EnumFacing.DOWN;
		return onPlayerDestroyBlock(Convert.to(blockPosition), side);
	}

	@Override
	public ActionResult rightClickBlock(Vector3i pos, Face direction, Vector3d vec, Hand hand) {
		return hand == Hand.MAIN ? Convert.from(onPlayerRightClick(Convert.player(), Convert.world(),
				Convert.player().getHeldItem(), Convert.to(pos), Convert.to(direction), Convert.to(vec))) : ActionResult.PASS;
	}

	@Override
	public ItemStack clickSlot(int windowId, int slot, int mouseButton, ClickType type) {
		return Convert.from(windowClick(windowId, slot, mouseButton, type.ordinal(), Convert.player()));
	}

	@Override
	public ActionResult interactWith(Entity target, Hand hand) {
		if (hand != Hand.MAIN) return ActionResult.PASS;
		net.minecraft.entity.Entity entity = (net.minecraft.entity.Entity) target;
		MovingObjectPosition hit = Convert.mouseOver();
		if (hit != null && hit.entityHit == entity && func_178894_a(Convert.player(), entity, hit)) {
			return ActionResult.SUCCESS;
		}
		return Convert.from(interactWithEntitySendPacket(Convert.player(), entity));
	}

	@Override
	public void attack(Entity target) {
		attackEntity(Convert.player(), (net.minecraft.entity.Entity)target);
	}

	@Override
	public ActionResult rightClick(Hand hand) {
		net.minecraft.item.ItemStack held = Convert.player().getHeldItem();
		return hand == Hand.MAIN && held != null ? Convert.from(sendUseItem(Convert.player(), Convert.world(), held)) : ActionResult.PASS;
	}
}
