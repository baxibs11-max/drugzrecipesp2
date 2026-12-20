package hu.drugz.recipes;

import org.bukkit.Material;

/** Egy recept: 3x3-as racs (0 1 2 / 3 4 5 / 6 7 8), mennyisegekkel. */
public final class RecipeDef {

    /** Egy racshely: anyag + darabszam. Az "ominous" az ominous bannert jelenti. */
    public record Ing(Material material, int amount, boolean ominous) {
    }

    public final String id;
    public final Material result;
    /** Alapalak, pl. "kard" (a GUI cimehez). */
    public final String name;
    /** Targyeset, pl. "kardot" (a kiirashoz). */
    public final String accusative;
    /** Ha true, ez a plugin regisztralja a receptet es korlatozza a craftolast; ha false, csak a GUI-ban jelenik meg. */
    public final boolean registered;
    public final Ing[] grid;

    public RecipeDef(String id, Material result, String name, String accusative, boolean registered, Ing[] grid) {
        if (grid.length != 9) {
            throw new IllegalArgumentException("A recept racsa 9 elemu kell legyen: " + id);
        }
        this.id = id;
        this.result = result;
        this.name = name;
        this.accusative = accusative;
        this.registered = registered;
        this.grid = grid;
    }
}
