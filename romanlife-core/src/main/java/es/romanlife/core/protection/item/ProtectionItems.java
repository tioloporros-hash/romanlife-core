package es.romanlife.core.protection.item;

import es.romanlife.core.RomanLifeCore;
import net.minecraft.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public final class ProtectionItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RomanLifeCore.MOD_ID);
    public static final RegistryObject<Item> MARTILLO = ITEMS.register("martillo", () -> new Item(new Item.Properties().maxStackSize(1)));
    private ProtectionItems() {}
}
