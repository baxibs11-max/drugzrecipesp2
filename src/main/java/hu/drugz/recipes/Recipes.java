package hu.drugz.recipes;

import org.bukkit.Material;

import java.util.List;

public final class Recipes {

    private Recipes() {
    }

    private static final Material T = Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE;
    private static final Material I = Material.NETHERITE_INGOT;
    private static final Material D = Material.DIAMOND;
    private static final Material NS = Material.NETHER_STAR;
    private static final Material EA = Material.ENCHANTED_GOLDEN_APPLE;
    private static final Material EE = Material.ENDER_EYE;
    private static final Material GT = Material.GHAST_TEAR;
    private static final Material BZ = Material.BLAZE_ROD;
    private static final Material BR = Material.BREEZE_ROD;
    private static final Material ER = Material.END_ROD;

    private static RecipeDef.Ing s(Material m) {
        return new RecipeDef.Ing(m, 1, false);
    }

    private static RecipeDef.Ing s(Material m, int amount) {
        return new RecipeDef.Ing(m, amount, false);
    }

    private static RecipeDef.Ing banner() {
        return new RecipeDef.Ing(Material.WHITE_BANNER, 1, true);
    }

    private static RecipeDef.Ing[] grid(RecipeDef.Ing... slots) {
        return slots;
    }

    /** A GUI-ban ebben a sorrendben jelennek meg. */
    public static final List<RecipeDef> ALL = List.of(
            // --- az elozo plugin receptjei (csak megjelenitesre, azokat nem ez a plugin regisztralja)
            new RecipeDef("golden_apple", Material.GOLDEN_APPLE, "aranyalma", "aranyalmát", false, grid(
                    s(Material.GOLD_NUGGET), s(Material.GOLD_NUGGET), s(Material.GOLD_NUGGET),
                    s(Material.GOLD_NUGGET), s(Material.APPLE), s(Material.GOLD_NUGGET),
                    s(Material.GOLD_NUGGET), s(Material.GOLD_NUGGET), s(Material.GOLD_NUGGET))),
            new RecipeDef("cobweb", Material.COBWEB, "pókháló", "pókhálót", false, grid(
                    s(Material.STRING), null, s(Material.STRING),
                    null, s(Material.STRING), null,
                    s(Material.STRING), null, s(Material.STRING))),
            new RecipeDef("mace", Material.MACE, "buzogány", "buzogányt", false, grid(
                    null, s(Material.DIAMOND_SWORD), null,
                    s(Material.GOLDEN_APPLE, 32), s(BR), s(Material.GOLDEN_APPLE, 32),
                    null, s(BR), null)),

            // --- netherite cuccok
            new RecipeDef("netherite_sword", Material.NETHERITE_SWORD, "netherite kard", "netherite kardot", true, grid(
                    s(T), s(I), s(EA),
                    s(D), s(I), s(D),
                    s(BZ), s(BR), s(BZ))),
            new RecipeDef("netherite_helmet", Material.NETHERITE_HELMET, "netherite sisak", "netherite sisakot", true, grid(
                    s(EE, 2), s(NS, 3), s(EA),
                    s(D, 5), s(T, 2), s(I, 2),
                    s(I, 2), banner(), s(EE, 2))),
            new RecipeDef("netherite_pickaxe", Material.NETHERITE_PICKAXE, "netherite csákány", "netherite csákányt", true, grid(
                    s(I), s(I), s(I),
                    s(T), s(BR), s(EE),
                    s(T), s(BR), s(EE))),
            new RecipeDef("netherite_chestplate", Material.NETHERITE_CHESTPLATE, "netherite mellvért", "netherite mellvértet", true, grid(
                    s(NS), s(I, 2), s(NS),
                    s(EE, 2), s(T, 2), s(EE, 2),
                    s(I, 2), s(EA, 2), s(I, 2))),
            new RecipeDef("netherite_boots", Material.NETHERITE_BOOTS, "netherite cipő", "netherite cipőt", true, grid(
                    s(GT, 2), s(NS), s(GT, 2),
                    s(D, 2), s(T), s(D, 2),
                    s(EE, 2), s(I), s(EE, 2))),
            new RecipeDef("netherite_spear", Material.NETHERITE_SPEAR, "netherite lándzsa", "netherite lándzsát", true, grid(
                    s(D), s(ER), s(I),
                    s(GT), s(BR), s(ER),
                    s(BZ), s(GT), s(D))),
            new RecipeDef("netherite_hoe", Material.NETHERITE_HOE, "netherite kapa", "netherite kapát", true, grid(
                    s(I), s(I), s(ER),
                    s(D), s(BZ), s(EA),
                    s(D), s(BR), s(T))),
            new RecipeDef("netherite_shovel", Material.NETHERITE_SHOVEL, "netherite ásó", "netherite ásót", true, grid(
                    s(D), s(I), s(D),
                    s(T), s(BZ), s(GT),
                    s(NS), s(BR), s(GT))),
            new RecipeDef("netherite_axe", Material.NETHERITE_AXE, "netherite balta", "netherite baltát", true, grid(
                    s(I), s(I), s(GT),
                    s(I), s(BZ), s(GT),
                    s(T), s(BZ), s(EA))),
            new RecipeDef("netherite_leggings", Material.NETHERITE_LEGGINGS, "netherite nadrág", "netherite nadrágot", true, grid(
                    s(D, 2), s(EA), s(D, 2),
                    s(GT, 2), s(NS), s(GT, 2),
                    s(I, 2), s(T, 2), s(I, 2)))
    );
}
