package com.venommod.item;

import com.venommod.VenomMod;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class VenomItems {
	/** Symbiote essence: right click with it to bond with the symbiote. */
	public static final Item SYMBIOTE_ESSENCE = new Item(new Item.Settings());

	private VenomItems() {
	}

	public static void register() {
		Registry.register(Registries.ITEM, new Identifier(VenomMod.MOD_ID, "symbiote_essence"), SYMBIOTE_ESSENCE);
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
				.register(entries -> entries.add(new ItemStack(SYMBIOTE_ESSENCE)));
	}
}
