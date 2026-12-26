package com.ronaldorp.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RonaldoRpScreen extends Screen {
    private final Screen parent;
    private final List<String> packNames = new ArrayList<>();
    private String selectedCategory = "Все паки";
    private String status = "Выбери категорию или открой папку ресурс-паков";

    public RonaldoRpScreen(Screen parent) {
        super(Text.literal("RONALDO RP"));
        this.parent = parent;
        refreshPackList();
    }

    @Override
    protected void init() {
        int left = Math.max(12, this.width / 2 - 150);
        int top = Math.max(35, this.height / 2 - 85);
        addDrawableChild(ButtonWidget.builder(Text.literal("Небо"), b -> choose("Небо"))
                .dimensions(left, top, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Оружие"), b -> choose("Оружие"))
                .dimensions(left + 98, top, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Броня"), b -> choose("Броня"))
                .dimensions(left + 196, top, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Тотемы"), b -> choose("Тотемы"))
                .dimensions(left, top + 26, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Частицы"), b -> choose("Частицы"))
                .dimensions(left + 98, top + 26, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Интерфейс"), b -> choose("Интерфейс"))
                .dimensions(left + 196, top + 26, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Открыть папку паков"), b -> openPackFolder())
                .dimensions(left, top + 62, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Обновить список"), b -> refreshPackList())
                .dimensions(left + 151, top + 62, 137, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> close())
                .dimensions(this.width / 2 - 50, this.height - 32, 100, 20).build());
    }

    private void choose(String category) {
        selectedCategory = category;
        status = "Категория «" + category + "» выбрана. Паки включаются в меню Ресурс-паки Minecraft.";
    }

    private void refreshPackList() {
        packNames.clear();
        Path folder = MinecraftClient.getInstance().runDirectory.toPath().resolve("resourcepacks");
        try {
            Files.createDirectories(folder);
            try (var files = Files.list(folder)) {
                files.filter(p -> Files.isDirectory(p) || p.getFileName().toString().toLowerCase().endsWith(".zip"))
                        .map(p -> p.getFileName().toString())
                        .sorted(Comparator.naturalOrder())
                        .forEach(packNames::add);
            }
            status = "Найдено ресурс-паков: " + packNames.size();
        } catch (IOException e) {
            status = "Не удалось прочитать папку resourcepacks";
        }
    }

    private void openPackFolder() {
        try {
            Path folder = MinecraftClient.getInstance().runDirectory.toPath().resolve("resourcepacks");
            Files.createDirectories(folder);
            Util.getOperatingSystem().open(folder.toFile());
            status = "Открыта папка resourcepacks";
        } catch (IOException e) {
            status = "Не удалось открыть папку resourcepacks";
        }
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int center = this.width / 2;
        int top = Math.max(12, this.height / 2 - 115);
        context.fill(center - 165, top, center + 165, top + 205, 0xE8171717);
        context.drawBorder(center - 165, top, 330, 205, 0xFFFFC629);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("RONALDO RP  •  CR7 №7"), center, top + 10, 0xFFFFC629);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("MINECRAFT JAVA 1.21.4"), center, top + 25, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Категория: " + selectedCategory), center - 150, top + 94, 0xFFFFD65A);
        context.drawTextWithShadow(this.textRenderer, Text.literal(status), center - 150, top + 119, 0xFFFFFFFF);
        int shown = Math.min(packNames.size(), 4);
        for (int i = 0; i < shown; i++) {
            String name = packNames.get(i);
            if (name.length() > 42) name = name.substring(0, 39) + "...";
            context.drawTextWithShadow(this.textRenderer, Text.literal("• " + name), center - 150, top + 139 + i * 12, 0xFFDDDDDD);
        }
        if (packNames.size() > 4) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("и ещё " + (packNames.size() - 4) + "..."), center - 150, top + 187, 0xFFFFC629);
        }
        super.render(context, mouseX, mouseY, delta);
    }
}
