package hu.drugz.recipes;

import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;

import java.util.Map;
import java.util.UUID;

public final class Listeners implements Listener {

    private final DrugzRecipes plugin;

    public Listeners(DrugzRecipes plugin) {
        this.plugin = plugin;
    }

    // ================================================================== craftolas

    private RecipeDef definitionOf(Object recipe) {
        if (recipe instanceof Keyed keyed) {
            return plugin.definitionFor(keyed.getKey());
        }
        return null;
    }

    /** Az ominous banner egy feher banner 7-8 mintaval (loomban legfeljebb 6 minta rakhato ra). */
    private static boolean isOminousBanner(ItemStack item) {
        return item.getType() == Material.WHITE_BANNER
                && item.getItemMeta() instanceof BannerMeta banner
                && banner.numberOfPatterns() >= 7;
    }

    private static boolean matrixMatches(RecipeDef def, ItemStack[] matrix) {
        if (matrix == null || matrix.length < 9) {
            return false;
        }
        for (int i = 0; i < 9; i++) {
            RecipeDef.Ing need = def.grid[i];
            ItemStack have = matrix[i];
            if (have == null || have.getType() != need.material() || have.getAmount() < need.amount()) {
                return false;
            }
            if (need.ominous() && !isOminousBanner(have)) {
                return false;
            }
        }
        return true;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        RecipeDef def = definitionOf(e.getRecipe());
        if (def == null) {
            return;
        }
        CraftingInventory inv = e.getInventory();
        if (plugin.hasActive(def.id) || !matrixMatches(def, inv.getMatrix())) {
            inv.setResult(null);
            return;
        }
        inv.setResult(plugin.createItem(def, UUID.randomUUID().toString()));
    }

    @EventHandler
    public void onCraft(CraftItemEvent e) {
        RecipeDef def = definitionOf(e.getRecipe());
        if (def == null) {
            return;
        }
        // Kezzel csinaljuk vegig, mert a darabszamok levonasat a vanilla nem tudja.
        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player)) {
            return;
        }
        CraftingInventory inv = e.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (plugin.hasActive(def.id) || !matrixMatches(def, matrix)) {
            return;
        }

        String uuid = UUID.randomUUID().toString();
        ItemStack crafted = plugin.createItem(def, uuid);

        ClickType click = e.getClick();
        if (click.isShiftClick()) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(crafted);
            if (!leftover.isEmpty()) {
                return; // nincs hely, nem csinal semmit
            }
        } else if (click == ClickType.LEFT || click == ClickType.RIGHT) {
            ItemStack cursor = e.getCursor();
            if (cursor != null && !cursor.getType().isAir()) {
                return;
            }
            player.setItemOnCursor(crafted);
        } else {
            return;
        }

        for (int i = 0; i < 9; i++) {
            int cost = def.grid[i].amount();
            int left = matrix[i].getAmount() - cost;
            if (left <= 0) {
                matrix[i] = null;
            } else {
                matrix[i].setAmount(left);
            }
        }
        inv.setMatrix(matrix);

        plugin.setActive(def.id, uuid);
        Bukkit.broadcastMessage("§6§lValaki megkraftolta a " + def.accusative + "!");

        Bukkit.getScheduler().runTask(plugin, player::updateInventory);
    }

    @EventHandler
    public void onCrafterCraft(CrafterCraftEvent e) {
        // A Crafter blokk nem tudja a darabszamokat, ezert ott ezeket nem lehet craftolni.
        if (e.getRecipe() instanceof Keyed keyed && plugin.definitionFor(keyed.getKey()) != null) {
            e.setCancelled(true);
        }
    }

    // ================================================================== megsemmisules

    @EventHandler
    public void onItemEntityRemove(EntityRemoveEvent e) {
        if (!(e.getEntity() instanceof Item item)) {
            return;
        }
        EntityRemoveEvent.Cause cause = e.getCause();
        if (cause != EntityRemoveEvent.Cause.DEATH
                && cause != EntityRemoveEvent.Cause.DESPAWN
                && cause != EntityRemoveEvent.Cause.OUT_OF_WORLD) {
            return;
        }
        String[] tag = plugin.readTag(item.getItemStack());
        if (tag != null) {
            plugin.clearActive(tag[0], tag[1]);
        }
    }

    @EventHandler
    public void onItemBreak(PlayerItemBreakEvent e) {
        String[] tag = plugin.readTag(e.getBrokenItem());
        if (tag != null) {
            plugin.clearActive(tag[0], tag[1]);
        }
    }

    // ================================================================== /recipe GUI

    private static RecipeMenu.Holder menuOf(Inventory top) {
        return top.getHolder() instanceof RecipeMenu.Holder holder ? holder : null;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        RecipeMenu.Holder holder = menuOf(top);
        if (holder == null) {
            return;
        }
        e.setCancelled(true); // semmit nem lehet kivenni, betenni vagy athelyezni

        if (holder.recipe != null || !(e.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (e.getClickedInventory() != top) {
            return;
        }
        RecipeDef def = RecipeMenu.defAtSlot(e.getRawSlot());
        if (def != null) {
            Bukkit.getScheduler().runTask(plugin, () -> RecipeMenu.openRecipe(player, def));
        }
    }

    @EventHandler
    public void onMenuCreativeClick(InventoryCreativeEvent e) {
        if (menuOf(e.getView().getTopInventory()) != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMenuDrag(InventoryDragEvent e) {
        if (menuOf(e.getView().getTopInventory()) != null) {
            e.setCancelled(true);
        }
    }
}
