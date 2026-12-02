package net.halalaboos.mcwrapper.impl.registry;

import net.halalaboos.mcwrapper.api.item.ItemStack;
import net.halalaboos.mcwrapper.api.potion.Potion;
import net.halalaboos.mcwrapper.api.potion.PotionEffect;
import net.halalaboos.mcwrapper.api.registry.PotionRegistry;
import net.halalaboos.mcwrapper.impl.Convert;
import net.minecraft.item.ItemPotion;

import java.util.List;
import java.util.Collections;

public class OnePointEightPotionRegistry implements PotionRegistry {
	@Override
	public List<PotionEffect> getEffects(ItemStack stack) {
		net.minecraft.item.ItemStack nativeStack = Convert.to(stack);
		if (nativeStack == null || !(nativeStack.getItem() instanceof ItemPotion)) return Collections.emptyList();
		List<?> effects = ((ItemPotion) nativeStack.getItem()).getEffects(nativeStack);
		return effects == null ? Collections.emptyList() : (List<PotionEffect>) effects;
	}

	@Override
	public Potion getPotion(String name) {
		return (Potion) net.minecraft.potion.Potion.getPotionFromResourceLocation(name);
	}
}
