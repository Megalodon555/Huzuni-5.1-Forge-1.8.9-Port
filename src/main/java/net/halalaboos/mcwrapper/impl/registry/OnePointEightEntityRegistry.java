package net.halalaboos.mcwrapper.impl.registry;

import net.halalaboos.mcwrapper.api.registry.EntityRegistry;
import net.minecraft.entity.EntityList;

import java.util.HashMap;
import java.util.Map;

public class OnePointEightEntityRegistry implements EntityRegistry {
	private final Map<Class<?>, Integer> entityIds = new HashMap<>();

	public OnePointEightEntityRegistry() {
		EntityList.stringToClassMapping.forEach((name, type) -> entityIds.put(type, EntityList.getIDFromString(name)));
	}

	@Override
	public int getID(Class type) {
		return entityIds.getOrDefault(type, 666);
	}
}
