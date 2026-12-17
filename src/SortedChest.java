package local;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import java.util.Arrays;
import java.util.Comparator;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.event.*;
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
        sort(inv);
    }
    private void sort(Inventory inv) {
        ItemStack[] contents=inv.getContents();
        Arrays.sort(contents,Comparator.nullsLast(Comparator.comparing(i -> i.getType().name())));
        inv.setContents(contents);
    }

    // Each physical chest owns its own second page, including halves of a double chest.
    private final NamespacedKey page=new NamespacedKey(this,"page");
    private final Map<Location,Inventory> open=new HashMap<>();
    private final Map<Inventory,Location> owners=new HashMap<>();

    @EventHandler(priority=EventPriority.HIGHEST)
    public void use(PlayerInteractEvent e) {
        var p=e.getPlayer();
        if(e.getHand()!=EquipmentSlot.HAND || e.getAction()!=Action.RIGHT_CLICK_BLOCK ||
           e.useInteractedBlock()==Event.Result.DENY || !p.isSneaking() ||
           p.getGameMode()!=GameMode.SURVIVAL || e.getClickedBlock().getType()!=Material.CHEST ||
           !(e.getClickedBlock().getState() instanceof Chest c) || c.isLocked() ||
           c.isBlocked() || c.getLootTable()!=null) return;
        var hand=p.getInventory().getItemInMainHand();
        var loc=c.getLocation();
        var data=c.getPersistentDataContainer();
        if(hand.getType()==Material.STICK) {
            e.setCancelled(true);
            var inv=c.getInventory();
            if(inv.getViewers().isEmpty()) {
                sort(inv);
                p.sendMessage("Đã sắp xếp rương.");
            }
            return;
        }
        if(!data.has(page)) {
            if(hand.getType()!=Material.DIAMOND || hand.hasItemMeta() ||
               e.useItemInHand()==Event.Result.DENY) return;
            e.setCancelled(true);
            data.set(page,PersistentDataType.BYTE_ARRAY,new byte[0]);
            if(c.update(false,false)) {
                hand.setAmount(hand.getAmount()-1);
                p.sendMessage("Đã thêm 27 ô. Cúi và mở bằng tay trống để vào ngăn phụ.");
            }
            return;
        }
        if(!hand.getType().isAir()) return;
        e.setCancelled(true);
        if(open.containsKey(loc)) {
            p.sendMessage("Ngăn phụ đang được sử dụng.");
            return;
        }
        var inv=Bukkit.createInventory(null,27,net.kyori.adventure.text.Component.text("Ngăn phụ"));
        byte[] raw=data.get(page,PersistentDataType.BYTE_ARRAY);
        if(raw.length>0) inv.setContents(ItemStack.deserializeItemsFromBytes(raw));
        loc.getChunk().addPluginChunkTicket(this);
        open.put(loc,inv);
        owners.put(inv,loc);
        if(p.openInventory(inv)==null) release(inv);
    }
    private void release(Inventory inv) {
        Location loc=owners.remove(inv);
        if(loc==null) return;
        open.remove(loc);
        if(open.keySet().stream().noneMatch(l->l.getChunk().equals(loc.getChunk())))
            loc.getChunk().removePluginChunkTicket(this);
    }
    private void save(Inventory inv,boolean closing) {
        var loc=owners.get(inv);
        if(loc==null) return;
        if(!(loc.getBlock().getState() instanceof Chest c) || !c.getPersistentDataContainer().has(page))
            throw new IllegalStateException("Missing upgraded chest at "+loc);
        if(closing && tagged(c)) sort(inv);
        byte[] bytes=inv.isEmpty()?new byte[0]:ItemStack.serializeItemsAsBytes(inv.getContents());
        c.getPersistentDataContainer().set(page,PersistentDataType.BYTE_ARRAY,bytes);
        if(!c.update(false,false)) throw new IllegalStateException("Cannot save chest at "+loc);
        if(closing) release(inv);
    }
    private void changed(Inventory inv) {
        if(owners.containsKey(inv)) Bukkit.getScheduler().runTask(this,()->save(inv,false));
    }
    @EventHandler(ignoreCancelled=true,priority=EventPriority.MONITOR)
    public void click(InventoryClickEvent e) { changed(e.getInventory()); }
    @EventHandler(ignoreCancelled=true,priority=EventPriority.MONITOR)
    public void drag(InventoryDragEvent e) { changed(e.getInventory()); }
    @EventHandler(priority=EventPriority.HIGHEST)
    public void closePage(InventoryCloseEvent e) { save(e.getInventory(),true); }
    public void onDisable() {
        for(var inv:List.copyOf(owners.keySet())) {
            for(var p:List.copyOf(inv.getViewers())) p.closeInventory();
            save(inv,true);
        }
    }
    private boolean protect(Block b) {
        if(b.getType()!=Material.CHEST) return false;
        if(open.containsKey(b.getLocation())) return true;
        byte[] raw=((Chest)b.getState()).getPersistentDataContainer().get(page,PersistentDataType.BYTE_ARRAY);
        return raw!=null && raw.length>0;
    }
    @EventHandler(ignoreCancelled=true)
    public void destroy(BlockBreakEvent e) {
        if(protect(e.getBlock())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("Hãy lấy hết đồ và đóng ngăn phụ trước.");
        }
    }
    @EventHandler(ignoreCancelled=true)
    public void blast(EntityExplodeEvent e) { e.blockList().removeIf(this::protect); }
    @EventHandler(ignoreCancelled=true)
    public void blast(BlockExplodeEvent e) { e.blockList().removeIf(this::protect); }
}
