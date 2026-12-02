package net.halalaboos.mcwrapper.impl.registry;

import net.halalaboos.mcwrapper.api.item.Item;
import net.halalaboos.mcwrapper.api.registry.ItemRegistry;
import net.minecraft.item.ItemBlock;

import java.util.ArrayList;
import java.util.Collection;

public class OnePointEightItemRegistry implements ItemRegistry {

	private Collection<Item> registered;

	@Override
	public Item getItem(String name) {
		return (Item) net.minecraft.item.Item.getByNameOrId(name);
	}

	@Override
	public Item getItem(int id) {
		return (Item) net.minecraft.item.Item.getItemById(id);
	}

	@Override
	public Collection<Item> getRegisteredItems() {
		if (registered == null) {
			Collection<Item> out = new ArrayList<>();
			for (net.minecraft.item.Item item : net.minecraft.item.Item.itemRegistry) {
				if (!(item instanceof ItemBlock)) {
					out.add((Item)item);
				}
			}
			registered = out;
		}
		return registered;
	}
}
