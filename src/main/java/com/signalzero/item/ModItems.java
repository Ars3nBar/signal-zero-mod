package com.signalzero.item;

import com.signalzero.SignalZeroMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item FUEL_CANISTER = registerItem("fuel_canister", new FuelCanisterItem(new Item.Settings().maxDamage(5)));
    public static final Item EMPTY_CANISTER = registerItem("empty_canister", new Item(new Item.Settings().maxCount(16)));
    public static final Item FUSE = registerItem("fuse", new Item(new Item.Settings().maxCount(16)));
    public static final Item BTR_AMMO = registerItem("btr_ammo", new Item(new Item.Settings().maxCount(64)));
    public static final Item NAVIGATOR = registerItem("navigator", new NavigatorItem(new Item.Settings().maxCount(1)));
    public static final Item FREQUENCY_INVERTER = registerItem("frequency_inverter", new Item(new Item.Settings().maxCount(1)));
    public static final Item SECRET_ORDER = registerItem("secret_order", new SecretOrderItem(new Item.Settings().maxCount(1)));

    public static final ItemGroup SIGNAL_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(SignalZeroMod.MOD_ID, "main"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.signalzero.main"))
                    .icon(() -> new ItemStack(FUEL_CANISTER))
                    .entries((displayContext, entries) -> {
                        entries.add(FUEL_CANISTER);
                        entries.add(EMPTY_CANISTER);
                        entries.add(FUSE);
                        entries.add(BTR_AMMO);
                        entries.add(NAVIGATOR);
                        entries.add(FREQUENCY_INVERTER);
                        entries.add(SECRET_ORDER);
                    }).build()
    );

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(SignalZeroMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
        SignalZeroMod.LOGGER.info("Регистрация предметов Сигнал-0...");
    }
}
