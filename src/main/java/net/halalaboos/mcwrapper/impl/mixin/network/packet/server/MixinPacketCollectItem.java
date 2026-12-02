package net.halalaboos.mcwrapper.impl.mixin.network.packet.server;

import net.halalaboos.mcwrapper.api.network.packet.server.ItemPickupPacket;
import net.halalaboos.mcwrapper.impl.mixin.network.packet.MixinPacket;
import net.halalaboos.mcwrapper.impl.Convert;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(S0DPacketCollectItem.class)
public abstract class MixinPacketCollectItem implements MixinPacket, ItemPickupPacket {

	@Shadow public abstract int getCollectedItemEntityID();
	@Shadow public abstract int getEntityID();

	@Override
	public int getCollector() {
		return getEntityID();
	}

	@Override
	public int getQuantity() {
		Entity entity = Convert.world() == null ? null : Convert.world().getEntityByID(getCollectedItemEntityID());
		return entity instanceof EntityItem ? ((EntityItem) entity).getEntityItem().stackSize : 1;
	}

	@Override
	public int getCollected() {
		return getCollectedItemEntityID();
	}
}
