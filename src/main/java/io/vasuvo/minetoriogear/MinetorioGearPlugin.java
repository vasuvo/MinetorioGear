package io.vasuvo.minetoriogear;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Minetorio only counts ingredients that equal the vanilla item exactly, and ValhallaMMO puts stats on every
 * crafted tool. Once a machine has everything for its recipe except such a tool, this plugin swaps the
 * tool in the machine for the plain one, and Minetorio uses it up the next time the machine runs.
 */
public final class MinetorioGearPlugin extends JavaPlugin {

    private static final long INTERVAL_TICKS = 10L;

    private MinetorioHook hook;
    private BukkitTask task;

    @Override
    public void onEnable() {
        try {
            hook = new MinetorioHook(getServer().getPluginManager().getPlugin("Minetorio").getClass().getClassLoader());
        } catch (ReflectiveOperationException | RuntimeException e) {
            getLogger().log(Level.SEVERE, "This Minetorio version isn't compatible. ValhallaMMO gear won't work in its recipes.", e);
            return;
        }
        task = getServer().getScheduler().runTaskTimer(this, this::checkMachines, INTERVAL_TICKS, INTERVAL_TICKS);
        getLogger().info("Minetorio's assemblers and crafters now take ValhallaMMO gear.");
    }

    private void checkMachines() {
        try {
            for (Object device : hook.devices()) {
                MinetorioHook.Machine machine = hook.machine(device);
                if (machine != null) {
                    check(machine);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            task.cancel();
            getLogger().log(Level.SEVERE, "Stopped: ValhallaMMO gear no longer works in Minetorio recipes until a restart.", e);
        }
    }

    private void check(MinetorioHook.Machine machine) throws ReflectiveOperationException {
        Inventory inventory = machine.inventory();
        Map<ItemStack, List<Integer>> gearSlots = new HashMap<>();
        for (int slot : machine.inputSlots()) {
            ItemStack item = inventory.getItem(slot);
            if (ValhallaGear.isGear(item)) {
                ItemStack plain = new ItemStack(item.getType());
                if (machine.needs().containsKey(plain) && ValhallaGear.replacesVanilla(item)) {
                    gearSlots.computeIfAbsent(plain, type -> new ArrayList<>()).add(slot);
                }
            }
        }
        if (gearSlots.isEmpty()) {
            return;
        }

        MinetorioHook.Stock stock = hook.stock(machine);
        Map<ItemStack, Integer> available = new HashMap<>();
        gearSlots.forEach((plain, slots) -> available.put(plain, slots.size()));
        Shortfall<ItemStack> shortfall = Shortfall.of(machine.needs(), stock.items(), available);

        // Minetorio's info item in the menu would otherwise list the tool as missing until the rest is there
        shortfall.substitutes().forEach((plain, amount) ->
            machine.shownStock().put(plain, stock.items().getOrDefault(plain, 0) + amount));

        if (!shortfall.covered() || !coversMinetorioItems(machine, stock) || !hook.hasOutputSpace(machine)) {
            return;
        }
        shortfall.substitutes().forEach((plain, amount) -> gearSlots.get(plain).stream()
            .sorted(Comparator.comparingInt(slot -> ValhallaGear.quality(inventory.getItem(slot))))
            .limit(amount)
            .forEach(slot -> inventory.setItem(slot, plain.clone())));
    }

    private static boolean coversMinetorioItems(MinetorioHook.Machine machine, MinetorioHook.Stock stock) {
        return Shortfall.of(machine.minetorioNeeds(), stock.minetorioItems(), Map.of()).covered();
    }
}
