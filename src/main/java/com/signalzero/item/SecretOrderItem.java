package com.signalzero.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class SecretOrderItem extends Item {
    public SecretOrderItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.sendMessage(Text.literal("§8=========================================="), false);
            user.sendMessage(Text.literal("§6§l[ЗАСЕКРЕЧЕННЫЙ ПРИКАЗ №0]"), false);
            user.sendMessage(Text.literal("§7На папке стоит гриф «СОВЕРШЕННО СЕКРЕТНО». Открыв её, вы узнаете правду о секторе, но обратного пути не будет."), false);

            MutableText readBtn = Text.literal("  [ ПРОЧИТАТЬ — СЕКРЕТНАЯ КОНЦОВКА ]  ")
                    .formatted(Formatting.GREEN, Formatting.BOLD)
                    .styled(style -> style
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/signal secret_ending"))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("§aЗапечатать бункер и остаться жить здесь (пути назад нет)"))));

            MutableText ignoreBtn = Text.literal("  [ НЕ ЧИТАТЬ И ПРОДОЛЖИТЬ ПО СЮЖЕТУ ]  ")
                    .formatted(Formatting.RED, Formatting.BOLD)
                    .styled(style -> style
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/signal ignore_order"))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("§cОтложить папку и вернуться к активации 10 тарелок"))));

            user.sendMessage(readBtn, false);
            user.sendMessage(ignoreBtn, false);
            user.sendMessage(Text.literal("§8=========================================="), false);
            user.getItemCooldownManager().set(this, 40);
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
