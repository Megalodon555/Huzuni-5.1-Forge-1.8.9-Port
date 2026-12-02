package net.halalaboos.mcwrapper.impl.mixin.item;

import net.halalaboos.mcwrapper.api.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(net.minecraft.item.Item.class)
public abstract class MixinItem implements Item {

	@Shadow
	public abstract String getUnlocalizedName();

	@Override
	public int getId() {
		return net.minecraft.item.Item.getIdFromItem((net.minecraft.item.Item)(Object)this);
	}

	@Override
	public String name() {
		return getUnlocalizedName();
	}
}
