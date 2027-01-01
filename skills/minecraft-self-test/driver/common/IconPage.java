package selftest.driver;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The mod's items at twice their size with their names, on Minecraft's own grey. */
final class IconPage extends Screen {
    static final int PER_PAGE = 48;
    private final List<Item> items;

    IconPage(List<Item> items) {
        super(Component.literal("icons"));
        this.items = items;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0xFF8B8B8B);
        int columns = 8, w = width / columns, h = Math.max(46, height / 6);
        for (int i = 0; i < items.size(); i++) {
            int x = i % columns * w, y = i / columns * h;
            ItemStack stack = new ItemStack(items.get(i));
            g.pose().pushPose();
            g.pose().translate(x + w / 2f - 16, y + 4, 0);
            g.pose().scale(2, 2, 1);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
            g.pose().pushPose();
            g.pose().translate(x + 2, y + 39, 200);
            g.pose().scale(0.5f, 0.5f, 1);
            g.drawString(font, font.plainSubstrByWidth(stack.getHoverName().getString(), w * 2 - 8), 0, 0, 0xFFFFFF, true);
            g.pose().popPose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
