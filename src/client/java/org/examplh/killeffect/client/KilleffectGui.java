package org.examplh.killeffect.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import java.util.List;
import java.util.ArrayList;

public class KilleffectGui extends Screen {
    private EffectList list;

    public KilleffectGui() {
        super(Text.of("Kill Effects Settings"));
    }

    @Override
    protected void init() {
        // شريط الصوت في الأعلى
        this.addDrawableChild(new SliderWidget(this.width / 2 - 75, 5, 150, 20, Text.of("Volume"), KilleffectClient.soundVolume) {
            @Override protected void updateMessage() { setMessage(Text.of("Volume: " + (int)(this.value * 100) + "%")); }
            @Override protected void applyValue() {
                KilleffectClient.soundVolume = (float) this.value;
                KilleffectClient.saveConfig();
            }
        });

        // القائمة تبدأ من تحت شريط الصوت
        this.list = new EffectList(this.client, this.width, this.height, 30, 25);
        this.addSelectableChild(this.list);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);
        if (this.list != null) {
            this.list.render(context, mouseX, mouseY, delta);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    class EffectList extends ElementListWidget<EffectRowEntry> {
        public EffectList(MinecraftClient client, int width, int height, int top, int itemHeight) {
            super(client, width, height, top, itemHeight);

            // الصف الأول: None و Random تحت الصوت مباشرة
            addRow("None", Items.BARRIER, "Random", Items.EXPERIENCE_BOTTLE);

            // الصف الثاني: Totem و Dragon
            addRow("Totem", Items.TOTEM_OF_UNDYING, "Dragon", Items.DRAGON_BREATH);

            // الصف الثالث: Lightning و Fire
            addRow("Lightning", Items.LIGHTNING_ROD, "Fire", Items.FLINT_AND_STEEL);

            // بقية التأثيرات موزعة اثنين اثنين
            addRow("Explosion", Items.TNT, "Sonic", Items.ECHO_SHARD);
            addRow("Blood", Items.REDSTONE, "Lava", Items.LAVA_BUCKET);
            addRow("Void", Items.OBSIDIAN, "Glow", Items.GLOWSTONE_DUST);
            addRow("Emerald", Items.EMERALD, "Soul", Items.SOUL_LANTERN);
            addRow("Snow", Items.SNOWBALL, "Cloud", Items.WHITE_WOOL);
            addRow("Portal", Items.ENDER_EYE, "Rain", Items.WATER_BUCKET);
            addRow("Happy", Items.WHEAT_SEEDS, "EndRod", Items.END_ROD);
        }

        private void addRow(String name1, net.minecraft.item.Item item1, String name2, net.minecraft.item.Item item2) {
            this.addEntry(new EffectRowEntry(name1, new ItemStack(item1), name2, new ItemStack(item2)));
        }

        @Override public int getRowWidth() { return 260; } // زيادة العرض ليستوعب زرين
    }

    class EffectRowEntry extends ElementListWidget.Entry<EffectRowEntry> {
        private final ButtonWidget button1;
        private final ButtonWidget button2;
        private final ItemStack icon1;
        private final ItemStack icon2;

        public EffectRowEntry(String name1, ItemStack i1, String name2, ItemStack i2) {
            this.icon1 = i1;
            this.icon2 = i2;

            this.button1 = ButtonWidget.builder(Text.of(name1), b -> {
                KilleffectClient.currentEffect = name1;
                KilleffectClient.saveConfig();
            }).dimensions(0, 0, 80, 20).build();

            this.button2 = ButtonWidget.builder(Text.of(name2), b -> {
                KilleffectClient.currentEffect = name2;
                KilleffectClient.saveConfig();
            }).dimensions(0, 0, 80, 20).build();
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
            // الزر الأول (يسار)
            int x1 = x + 25;
            this.button1.setX(x1);
            this.button1.setY(y);
            this.button1.render(context, mouseX, mouseY, tickDelta);
            context.drawItem(icon1, x1 - 22, y + 2);

            // الزر الثاني (يمين)
            int x2 = x + 145;
            this.button2.setX(x2);
            this.button2.setY(y);
            this.button2.render(context, mouseX, mouseY, tickDelta);
            context.drawItem(icon2, x2 - 22, y + 2);
        }

        @Override public List<? extends net.minecraft.client.gui.Element> children() { return List.of(button1, button2); }
        @Override public List<? extends net.minecraft.client.gui.Selectable> selectableChildren() { return List.of(button1, button2); }
    }

    @Override public boolean shouldPause() { return false; }
}