package com.deadorbit.client;

import com.deadorbit.crafting.Station;
import com.deadorbit.crafting.StationCrafting;
import com.deadorbit.crafting.StationRecipe;
import com.deadorbit.network.CraftPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;
import java.util.List;

/** Terminal-style recipe list. Click a lit row to build it; grey rows are missing parts. */
public class StationScreen extends Screen {
    private static final int TEAL = 0xFF2FF3E0, RED = 0xFFE0313B, GREY = 0xFF6A7078, PANEL = 0xEE0B0F12, ROW = 0xFF161C22, ROW_HI = 0xFF1F2A30;
    private static final int W = 300, ROW_H = 22, ROWS = 8;
    private final Station station;
    private final BlockPos pos;
    private List<RecipeHolder<StationRecipe>> recipes = List.of();
    private int scroll;

    public StationScreen(Station station, BlockPos pos) {
        super(Component.literal(station == Station.FABRICATOR ? "FABRICATOR" : "PURIFIER"));
        this.station = station;
        this.pos = pos;
    }

    @Override
    protected void init() {
        if (minecraft.level == null) return;
        recipes = minecraft.level.getRecipeManager().getAllRecipesFor(station.type()).stream()
                .sorted(Comparator.comparing(h -> h.id().getPath())).toList();
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - (ROWS * ROW_H + 30)) / 2; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = left(), y = top();
        g.fill(x - 4, y - 4, x + W + 4, y + ROWS * ROW_H + 26, PANEL);
        g.fill(x - 4, y - 4, x + W + 4, y - 3, TEAL);
        g.drawString(font, title, x, y, TEAL, false);
        g.drawString(font, (scroll + 1) + "-" + Math.min(recipes.size(), scroll + ROWS) + " / " + recipes.size(), x + W - 50, y, GREY, false);
        ItemStack hovered = ItemStack.EMPTY;
        for (int i = 0; i < ROWS && scroll + i < recipes.size(); i++) {
            StationRecipe r = recipes.get(scroll + i).value();
            int ry = y + 14 + i * ROW_H;
            boolean can = StationCrafting.canCraft(minecraft.player, r);
            boolean over = mx >= x && mx < x + W && my >= ry && my < ry + ROW_H - 2;
            g.fill(x, ry, x + W, ry + ROW_H - 2, over ? ROW_HI : ROW);
            g.renderItem(r.result(), x + 2, ry + 1);
            g.renderItemDecorations(font, r.result(), x + 2, ry + 1);
            g.drawString(font, r.result().getHoverName(), x + 22, ry + 6, can ? TEAL : GREY, false);
            int ix = x + W - 18;
            for (int k = r.inputs().size() - 1; k >= 0; k--) {
                SizedIngredient in = r.inputs().get(k);
                ItemStack[] opts = in.ingredient().getItems();
                if (opts.length == 0) continue;
                ItemStack show = opts[(int) (minecraft.level.getGameTime() / 20 % opts.length)].copyWithCount(in.count());
                g.renderItem(show, ix, ry + 1);
                g.renderItemDecorations(font, show, ix, ry + 1);
                boolean have = StationCrafting.available(minecraft.player.getInventory(), in) >= in.count();
                if (!have) g.fill(ix, ry + 16, ix + 16, ry + 17, RED);
                if (mx >= ix && mx < ix + 16 && my >= ry && my < ry + 16) hovered = show;
                ix -= 18;
            }
            if (over && hovered.isEmpty() && mx < x + 20) hovered = r.result();
        }
        g.drawString(font, "Click to craft  -  scroll for more", x, y + 16 + ROWS * ROW_H, GREY, false);
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < ROWS && scroll + i < recipes.size(); i++) {
            int ry = y + 14 + i * ROW_H;
            if (mx >= x && mx < x + W && my >= ry && my < ry + ROW_H - 2) {
                RecipeHolder<StationRecipe> h = recipes.get(scroll + i);
                if (StationCrafting.canCraft(minecraft.player, h.value())) {
                    PacketDistributor.sendToServer(new CraftPayload(h.id(), pos));
                    minecraft.player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.4f);
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll = Math.max(0, Math.min(Math.max(0, recipes.size() - ROWS), scroll - (int) Math.signum(dy)));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
