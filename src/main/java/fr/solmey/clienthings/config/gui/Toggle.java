package fr.solmey.clienthings.config.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public final class Toggle {
    private Toggle() {
    }

    public static CheckboxWidget create(int x, int y, int width, int height, Text message, boolean checked, Consumer<Boolean> onChange) {
        return CheckboxWidget.builder(message, MinecraftClient.getInstance().textRenderer)
                .pos(x, y)
                .checked(checked)
                .callback((checkbox, value) -> {
                    if (onChange != null) onChange.accept(value);
                })
                .build();
    }
}
