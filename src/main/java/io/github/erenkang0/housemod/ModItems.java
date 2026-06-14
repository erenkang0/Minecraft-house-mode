package io.github.erenkang0.housemod;

import java.util.List;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

/**
 * Registers the mod's items — one Builder's Wand per {@link WandMode} — and a
 * dedicated "House Mod" creative tab so they can be grabbed directly from the
 * inventory.
 */
public final class ModItems {
	public static final Item FENCE_WAND = registerWand("fence_wand", WandMode.FENCE);
	public static final Item BRIDGE_WAND = registerWand("bridge_wand", WandMode.BRIDGE);
	public static final Item WALL_WAND = registerWand("wall_wand", WandMode.WALL);
	public static final Item FLOOR_WAND = registerWand("floor_wand", WandMode.FLOOR);
	public static final Item ROOM_WAND = registerWand("room_wand", WandMode.ROOM);
	public static final Item TOWER_WAND = registerWand("tower_wand", WandMode.TOWER);
	public static final Item CLEAR_WAND = registerWand("clear_wand", WandMode.CLEAR);

	/** All wands, in display/give order. */
	public static final List<Item> WANDS = List.of(
			FENCE_WAND, BRIDGE_WAND, WALL_WAND, FLOOR_WAND, ROOM_WAND, TOWER_WAND, CLEAR_WAND);

	public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(),
			Identifier.fromNamespaceAndPath(HouseMod.MOD_ID, "general"));

	public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ROOM_WAND))
			.title(Component.translatable("itemGroup.housemod"))
			.displayItems((params, output) -> WANDS.forEach(output::accept))
			.build();

	private ModItems() {
	}

	private static Item registerWand(String name, WandMode mode) {
		return register(name, properties -> new WandItem(properties, mode), new Item.Properties().stacksTo(1));
	}

	private static <T extends Item> T register(String name, Function<Item.Properties, T> factory,
	                                           Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(
				Registries.ITEM, Identifier.fromNamespaceAndPath(HouseMod.MOD_ID, name));
		T item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	/** Loads this class (registering its items) and registers the creative tab. */
	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, TAB);
	}
}
