package local;
import java.util.Arrays;
import java.util.Comparator;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class SortedChest extends JavaPlugin implements Listener {
    private final NamespacedKey marker = new NamespacedKey(this,"sorted");
    public void onEnable() {
        var item = new ItemStack(Material.CHEST);
        item.editMeta(m -> {
            m.customName(net.kyori.adventure.text.Component.text("Sorting Chest"));
            m.getPersistentDataContainer().set(marker,PersistentDataType.BYTE,(byte)1);
        });
        var recipe = new ShapedRecipe(marker,item);
        recipe.shape(" I ","ICI"," I ").setIngredient('I',Material.IRON_INGOT)
              .setIngredient('C',Material.CHEST);
        Bukkit.addRecipe(recipe);
        Bukkit.getPluginManager().registerEvents(this,this);
    }
    @EventHandler(ignoreCancelled=true,priority=EventPriority.HIGHEST)
    public void place(BlockPlaceEvent e) {
        if (e.getBlockPlaced().getState() instanceof Chest chest &&
            e.getItemInHand().getPersistentDataContainer().has(marker)) {
            chest.getPersistentDataContainer().set(marker,PersistentDataType.BYTE,(byte)1);
            chest.update(false,false);
        }
    }
    private boolean tagged(InventoryHolder h) {
        return h instanceof Chest c && c.getPersistentDataContainer().has(marker);
    }
    @EventHandler
    public void close(InventoryCloseEvent e) {
        Inventory inv=e.getInventory();
        if(inv.getViewers().stream().anyMatch(p -> !p.equals(e.getPlayer()))) return;
        InventoryHolder h=inv.getHolder();
        if(!tagged(h) && !(h instanceof DoubleChest d &&
            (tagged(d.getLeftSide()) || tagged(d.getRightSide())))) return;
        ItemStack[] contents=inv.getContents();
        Arrays.sort(contents,Comparator.nullsLast(Comparator.comparing(i -> i.getType().name())));
        inv.setContents(contents);
    }
}
