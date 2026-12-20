package hu.drugz.recipes;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class RecipeMenu {

    private RecipeMenu() {
    }

    /** A fomenu slotjai, a Recipes.ALL sorrendjeben (13 db). */
    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24};

    /** Jelzi, hogy az inventory a mi menunk. A recipe == null a fomenu. */
    public static final class Holder implements InventoryHolder {
        public final RecipeDef recipe;
        private Inventory inventory;

        public Holder(RecipeDef recipe) {
            this.recipe = recipe;
        }

        void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public static void openMain(Player player) {
        Holder holder = new Holder(null);
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Receptek"));
        holder.setInventory(inv);
        for (int i = 0; i < SLOTS.length && i < Recipes.ALL.size(); i++) {
            inv.setItem(SLOTS[i], new ItemStack(Recipes.ALL.get(i).result, 1));
        }
        player.openInventory(inv);
    }

    public static void openRecipe(Player player, RecipeDef def) {
        Holder holder = new Holder(def);
        Inventory inv = Bukkit.createInventory(holder, InventoryType.WORKBENCH, Component.text("Recept: " + def.name));
        holder.setInventory(inv);
        inv.setItem(0, new ItemStack(def.result, 1)); // eredmeny slot
        for (int i = 0; i < 9; i++) {
            RecipeDef.Ing ing = def.grid[i];
            if (ing != null) {
                inv.setItem(i + 1, displayItem(ing));
            }
        }
        player.openInventory(inv);
    }

    /** A fomenu nyers slot-szamabol a recept, vagy null. */
    public static RecipeDef defAtSlot(int rawSlot) {
        for (int i = 0; i < SLOTS.length && i < Recipes.ALL.size(); i++) {
            if (SLOTS[i] == rawSlot) {
                return Recipes.ALL.get(i);
            }
        }
        return null;
    }

    private static ItemStack displayItem(RecipeDef.Ing ing) {
        ItemStack item = new ItemStack(ing.material(), ing.amount());
        if (ing.ominous()) {
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text("Ominous Banner"));
            item.setItemMeta(meta);
        }
        return item;
    }
}
