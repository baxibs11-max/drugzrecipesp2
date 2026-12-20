package hu.drugz.recipes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

public final class DrugzRecipes extends JavaPlugin implements CommandExecutor {

    private NamespacedKey tagKey;
    private final Map<NamespacedKey, RecipeDef> registered = new HashMap<>();

    private File dataFile;
    private YamlConfiguration data;

    @Override
    public void onEnable() {
        tagKey = new NamespacedKey(this, "nedi_tag");

        loadData();
        registerRecipes();

        getServer().getPluginManager().registerEvents(new Listeners(this), this);
        if (getCommand("recipe") != null) {
            getCommand("recipe").setExecutor(this);
        }
    }

    @Override
    public void onDisable() {
        for (NamespacedKey key : registered.keySet()) {
            Bukkit.removeRecipe(key);
        }
        saveData();
    }

    // ------------------------------------------------------------------ receptek

    private void registerRecipes() {
        for (RecipeDef def : Recipes.ALL) {
            if (!def.registered) {
                continue;
            }
            NamespacedKey key = new NamespacedKey(this, def.id);
            ShapedRecipe recipe = new ShapedRecipe(key, new ItemStack(def.result, 1));
            recipe.shape("abc", "def", "ghi");
            for (int i = 0; i < 9; i++) {
                recipe.setIngredient((char) ('a' + i), def.grid[i].material());
            }
            Bukkit.addRecipe(recipe);
            registered.put(key, def);
        }
    }

    /** A recepthez tartozo definicio, vagy null ha nem ennek a pluginnak a receptje. */
    public RecipeDef definitionFor(NamespacedKey key) {
        return registered.get(key);
    }

    // ------------------------------------------------------------------ allapot (melyik cucc letezik)

    private void loadData() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        dataFile = new File(getDataFolder(), "data.yml");
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void saveData() {
        try {
            data.save(dataFile);
        } catch (IOException ex) {
            getLogger().warning("Nem sikerult menteni a data.yml-t: " + ex.getMessage());
        }
    }

    public boolean hasActive(String id) {
        String s = data.getString("active." + id);
        return s != null && !s.isBlank();
    }

    public void setActive(String id, String uuid) {
        data.set("active." + id, uuid);
        saveData();
    }

    /** Csak akkor torli az allapotot, ha pont az aktualis peldany semmisult meg. */
    public void clearActive(String id, String uuid) {
        String current = data.getString("active." + id);
        if (current != null && current.equals(uuid)) {
            data.set("active." + id, null);
            saveData();
        }
    }

    /** Admin visszaallitas: attol fuggetlenul torli az allapotot, hogy melyik peldany semmisult meg. */
    public void forceClearActive(String id) {
        data.set("active." + id, null);
        saveData();
    }

    // ------------------------------------------------------------------ cimkezett cuccok

    public ItemStack createItem(RecipeDef def, String uuid) {
        ItemStack item = new ItemStack(def.result, 1);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(tagKey, PersistentDataType.STRING, def.id + "|" + uuid);
        item.setItemMeta(meta);
        return item;
    }

    /** {recept-id, uuid} a megkraftolt cuccon, vagy null (nem cimkezett / /give-vel kapott). */
    public String[] readTag(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return null;
        }
        String tag = item.getItemMeta().getPersistentDataContainer().get(tagKey, PersistentDataType.STRING);
        if (tag == null) {
            return null;
        }
        int sep = tag.indexOf('|');
        if (sep < 0) {
            return null;
        }
        return new String[]{tag.substring(0, sep), tag.substring(sep + 1)};
    }

    // ------------------------------------------------------------------ /recipe

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("restore")) {
            return handleRestore(sender, args);
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Ezt a parancsot csak jatekos hasznalhatja.");
            return true;
        }
        RecipeMenu.openMain(player);
        return true;
    }

    /** /recipe restore <cucc> - csak OP-knak (drugzrecipes.restore). */
    private boolean handleRestore(CommandSender sender, String[] args) {
        if (!sender.hasPermission("drugzrecipes.restore")) {
            sender.sendMessage("§cEhhez nincs jogod.");
            return true;
        }

        StringJoiner ids = new StringJoiner(", ");
        for (RecipeDef d : Recipes.ALL) {
            if (d.registered) {
                ids.add(d.id);
            }
        }

        if (args.length < 2) {
            sender.sendMessage("§cHasználat: /recipe restore <cucc>, pl. /recipe restore netherite_spear");
            sender.sendMessage("§7Elérhető: " + ids);
            return true;
        }

        String id = args[1].toLowerCase(Locale.ROOT);
        RecipeDef def = null;
        for (RecipeDef d : Recipes.ALL) {
            if (d.registered && d.id.equals(id)) {
                def = d;
                break;
            }
        }
        if (def == null) {
            sender.sendMessage("§cIsmeretlen cucc: " + args[1]);
            sender.sendMessage("§7Elérhető: " + ids);
            return true;
        }

        if (!hasActive(def.id)) {
            sender.sendMessage("§eEbből most is lehet craftolni, nincs mit visszaállítani.");
            return true;
        }

        forceClearActive(def.id);
        sender.sendMessage("§aA(z) " + def.name + " újra craftolható.");
        return true;
    }
}
