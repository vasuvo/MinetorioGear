package io.vasuvo.minetoriogear;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Reflection into Minetorio, which has no API and isn't publicly available to compile against. */
final class MinetorioHook {

    /** What a machine is making and has, as Minetorio itself worked out the last time the machine ran. */
    record Machine(Object device, Inventory inventory, List<Integer> inputSlots,
                   Map<ItemStack, Integer> needs, Map<?, Integer> minetorioNeeds,
                   Map<ItemStack, Integer> shownStock) {}

    private final Class<?> assembler;
    private final Class<?> crafter;
    private final Method devices;
    private final Method inputSlots;
    private final Method inputClones;
    private final Method outputSlot;
    private final Method total;
    private final Method extractMinetorio;
    private final Method selectedRecipe;
    private final Method recipeById;
    private final Method recipeResult;
    private final Field inventory;
    private final Field assemblerResult;
    private final Field assemblerNeeds;
    private final Field assemblerMinetorioNeeds;
    private final Field assemblerStock;
    private final Field crafterNeeds;
    private final Field crafterStock;

    MinetorioHook(ClassLoader loader) throws ReflectiveOperationException {
        String root = "com.MT.xxxtrigger50xxx.";
        Class<?> device = Class.forName(root + "Devices.Device", true, loader);
        assembler = Class.forName(root + "Devices.Manufactoring.CrudeAssembler", true, loader); // also Basic and Advanced
        crafter = Class.forName(root + "Devices.Manufactoring.Crafter2", true, loader);
        devices = device.getMethod("getDevicesREADONLY");
        inputSlots = device.getMethod("getInSlots");
        inputClones = device.getMethod("getInputItemsAsClones");
        outputSlot = device.getMethod("getOutputSlot");
        total = device.getMethod("getTotaledStacks", ArrayList.class);
        extractMinetorio = assembler.getMethod("extractMTPDCItems", java.util.HashMap.class);
        selectedRecipe = assembler.getMethod("getSelectedRecipeID");
        recipeById = Class.forName(root + "Recipes.RecipeUtils", true, loader).getMethod("getRecipe", String.class);
        recipeResult = Class.forName(root + "Recipes.MTRecipe", true, loader).getMethod("getResult");
        inventory = device.getField("inv");
        assemblerResult = assembler.getField("lastResult");
        assemblerNeeds = field(assembler, "lastIngredients");
        assemblerMinetorioNeeds = field(assembler, "lastIngredients2");
        assemblerStock = field(assembler, "lastStored");
        crafterNeeds = field(crafter, "lastIngredients");
        crafterStock = field(crafter, "lastStored");
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    List<?> devices() throws ReflectiveOperationException {
        return (List<?>) devices.invoke(null);
    }

    /** The machine, or null if it doesn't craft, holds no gear, or hasn't worked out its recipe yet. */
    @SuppressWarnings("unchecked")
    Machine machine(Object device) throws ReflectiveOperationException {
        boolean assembles = assembler.isInstance(device);
        if (!assembles && !crafter.isInstance(device)) {
            return null;
        }
        Inventory items = (Inventory) inventory.get(device);
        if (items == null || Arrays.stream(items.getContents()).noneMatch(ValhallaGear::isGear)) {
            return null; // the usual case, so get it out of the way first
        }
        var needs = (Map<ItemStack, Integer>) (assembles ? assemblerNeeds : crafterNeeds).get(device);
        var stock = (Map<ItemStack, Integer>) (assembles ? assemblerStock : crafterStock).get(device);
        if (needs == null || needs.isEmpty() || stock == null) {
            return null;
        }
        Map<?, Integer> minetorioNeeds = Map.of();
        if (assembles) {
            if (assemblerMinetorioNeeds.get(device) instanceof Map<?, ?> map) {
                minetorioNeeds = (Map<?, Integer>) map;
            }
            // Someone may have picked another recipe since
            Object recipe = recipeById.invoke(null, selectedRecipe.invoke(device));
            if (recipe == null || !recipeResult.invoke(recipe).equals(assemblerResult.get(device))) {
                return null;
            }
        }
        return new Machine(device, items, (List<Integer>) inputSlots.invoke(device), needs, minetorioNeeds, stock);
    }

    /** What is in the machine now: ordinary items, and Minetorio's own by their key. */
    record Stock(Map<ItemStack, Integer> items, Map<?, Integer> minetorioItems) {}

    @SuppressWarnings("unchecked")
    Stock stock(Machine machine) throws ReflectiveOperationException {
        Object items = total.invoke(null, inputClones.invoke(machine.device()));
        // Assemblers count Minetorio's items apart; this moves them out of the first map
        Map<?, Integer> own = assembler.isInstance(machine.device())
            ? (Map<?, Integer>) extractMinetorio.invoke(null, items) : Map.of();
        return new Stock((Map<ItemStack, Integer>) items, own);
    }

    boolean hasOutputSpace(Machine machine) throws ReflectiveOperationException {
        return (int) outputSlot.invoke(machine.device()) != -1;
    }
}
