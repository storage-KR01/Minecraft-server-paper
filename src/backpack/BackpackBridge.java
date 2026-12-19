package server.backpack;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.*;
import java.util.logging.Level;
import static org.bukkit.Material.*;

public final class BackpackBridge extends JavaPlugin implements Listener {
    private static final NamespacedKey NAME = key("name"), ID = key("id"), USED = key("used"), CONTENT = key("content");
    private final Map<UUID,Long> notices = new HashMap<>(), cooldown = new HashMap<>();
    // Paper calls PrepareItemCraftEvent synchronously even on a private crafting matrix.
    private UUID computing;
    private static NamespacedKey key(String name) {
        return Objects.requireNonNull(NamespacedKey.fromString("backpacksplus:" + name));
    }
    private static <T> T tag(ItemStack s, NamespacedKey k, PersistentDataType<T,T> type) {
        if (s == null || s.getType() != PLAYER_HEAD || !s.hasItemMeta()) return null;
        var data = s.getItemMeta().getPersistentDataContainer();
        return data.has(k,type) ? data.get(k,type) : null;
    }
    private static String text(ItemStack s, NamespacedKey k) {
        return tag(s,k,PersistentDataType.STRING);
    }
    private static String next(String name) {
        if ("Basic".equals(name)) return "Advanced";
        if ("Advanced".equals(name)) return "Mega";
        return null;
    }
    @Override public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this,this);
        getLogger().info("Ready for Basic -> Advanced -> Mega using Paper crafting and Floodgate");
    }
    @EventHandler public void quit(PlayerQuitEvent e) {
        notices.remove(e.getPlayer().getUniqueId());
        cooldown.remove(e.getPlayer().getUniqueId());
    }
    @EventHandler(priority=EventPriority.HIGHEST)
    public void prepare(PrepareItemCraftEvent e) {
        if (!(e.getView().getPlayer() instanceof Player p) || p.getUniqueId().equals(computing)) return;
        var inv = e.getInventory();
        String result = text(inv.getResult(), NAME);
        if (!"Advanced".equals(result) && !"Mega".equals(result)) return;
        ItemStack[] grid = inv.getMatrix();
        if (grid.length != 9 || !result.equals(next(text(grid[4], NAME)))) return;
        UUID id = p.getUniqueId();
        if (!FloodgateApi.getInstance().isFloodgatePlayer(id) && !p.hasPermission("backpackbridge.protect")) return;
        inv.setResult(null);
        long now = System.currentTimeMillis();
        if (now >= notices.getOrDefault(id,0L)) {
            notices.put(id,now+4000);
            p.sendMessage("§eĐóng bàn chế tạo, cầm balo trên tay rồi gõ §f/bpupgrade§e để nâng cấp an toàn.");
        }
    }
    private static boolean nearTable(Player p) {
        var l = p.getLocation();
        var w = l.getWorld();
        for (int x=l.getBlockX()-4; x<=l.getBlockX()+4; x++)
            for (int z=l.getBlockZ()-4; z<=l.getBlockZ()+4; z++) {
                if (!w.isChunkLoaded(x>>4,z>>4)) continue;
                for (int y=Math.max(w.getMinHeight(),l.getBlockY()-4); y<=Math.min(w.getMaxHeight()-1,l.getBlockY()+4); y++) {
                    double dx=x+.5-l.getX(), dy=y+.5-l.getY(), dz=z+.5-l.getZ();
                    if (dx*dx+dy*dy+dz*dz<=16 && w.getBlockAt(x,y,z).getType()==CRAFTING_TABLE) return true;
                }
            }
        return false;
    }
    private static ItemStack[] copy(ItemStack[] a) {
        return Arrays.stream(a).map(i -> i==null ? null : i.clone()).toArray(ItemStack[]::new);
    }
    @Override public boolean onCommand(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Chỉ dùng trong game."); return true; }
        if (args.length != 0) return false;
        try { p.sendMessage(upgrade(p)); }
        catch (RuntimeException ex) {
            getLogger().log(Level.SEVERE, "Upgrade failed for " + p.getUniqueId(),ex);
            p.sendMessage("§cKhông nâng được balo. Hãy báo quản trị viên.");
        }
        return true;
    }
    private String upgrade(Player p) {
        if (computing!=null || !p.isOnline() || p.isDead() || p.getGameMode()!=GameMode.SURVIVAL
            || p.getOpenInventory().getType()!=InventoryType.CRAFTING || !p.getItemOnCursor().getType().isAir())
            return "§eĐóng giao diện và dùng lệnh trong Sinh tồn.";
        if (System.currentTimeMillis()<cooldown.getOrDefault(p.getUniqueId(),0L))
            return "§eVừa nâng cấp xong. Chờ 5 giây trước khi nâng tiếp.";
        PlayerInventory inv = p.getInventory();
        int slot = inv.getHeldItemSlot();
        ItemStack[] original = copy(inv.getStorageContents());
        ItemStack bag = original[slot];
        String source = text(bag,NAME), target = next(source);
        if (target==null || bag.getAmount()!=1) return "§eCầm một balo Basic hoặc Advanced ở tay chính.";
        String id=text(bag,ID);
        if (id==null || !UUID.fromString(id).toString().equalsIgnoreCase(id))
            return "§eHãy mở balo một lần, đóng lại rồi thử tiếp.";
        if (Arrays.stream(inv.getContents()).filter(i->id.equals(text(i,ID))).count()!=1)
            return "§cCó nhiều balo trùng ID. Hãy liên hệ quản trị viên.";
        if (!p.hasPermission("backpacks.craft."+target.toLowerCase(Locale.ROOT))
            || !p.hasPermission("backpacks.use."+target.toLowerCase(Locale.ROOT))
            || !p.hasPermission("backpacks.use."+source.toLowerCase(Locale.ROOT)))
            return "§cBạn chưa có quyền dùng hoặc chế tạo cấp balo này.";
        if (!nearTable(p)) return "§eĐứng cách bàn chế tạo tối đa 4 block.";
        boolean gold="Advanced".equals(target);
        Material price=gold ? GOLD_INGOT : DIAMOND;
        String cost=gold ? "8 thỏi vàng" : "8 kim cương";
        ItemStack[] changed=copy(original);
        int need=8;
        for (int j=0;j<changed.length && need>0;j++) {
            ItemStack s=changed[j];
            if (s==null || s.getType()!=price || s.hasItemMeta()) continue;
            int n=Math.min(need,s.getAmount());
            need-=n;
            if (n==s.getAmount()) changed[j]=null; else s.setAmount(s.getAmount()-n);
        }
        if (need!=0) return "§eCần "+cost+" thường trong túi đồ. Còn thiếu "+need+".";
        ItemStack[] grid=new ItemStack[9];
        for (int j=0;j<9;j++) grid[j]=(j==4 ? bag.clone() : new ItemStack(price));
        ItemStack result;
        computing=p.getUniqueId();
        try {
            result=Bukkit.craftItemResult(grid,p.getWorld(),p).getResult();
        } finally { computing=null; }
        if (!target.equals(text(result,NAME)) || result.getAmount()!=1 || !id.equals(text(result,ID))
            || !Objects.equals(text(bag,CONTENT),text(result,CONTENT))
            || !Objects.equals(Objects.requireNonNullElse(tag(bag,USED,PersistentDataType.INTEGER),0),
                              Objects.requireNonNullElse(tag(result,USED,PersistentDataType.INTEGER),0)))
            return "§cCông thức hoặc dữ liệu balo không khớp. Chưa trừ nguyên liệu.";
        if (!p.isOnline() || p.isDead() || inv.getHeldItemSlot()!=slot || !Arrays.equals(original,inv.getStorageContents()))
            return "§eTúi đồ vừa thay đổi. Vui lòng thử lại.";
        changed[slot]=result;
        // One synchronous inventory update. No command grants, drops, SQL writes or separate bag creation.
        try {
            inv.setStorageContents(changed);
            if (!Arrays.equals(changed,inv.getStorageContents())) throw new IllegalStateException("Inventory readback mismatch");
        } catch (RuntimeException failure) {
            inv.setStorageContents(original);
            p.updateInventory();
            throw failure;
        }
        cooldown.put(p.getUniqueId(),System.currentTimeMillis()+5000);
        p.updateInventory();
        getLogger().info("Upgraded "+source+" -> "+target+" for "+p.getUniqueId()+" using 8 "+price);
        return "§aĐã nâng lên "+target+(gold?" (45 ô)":" (108 ô)")+". Đã dùng "+cost+".";
    }
}
