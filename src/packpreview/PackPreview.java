package server.backpack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.floodgate.api.FloodgateApi;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.server.*;

public final class PackPreview extends JavaPlugin implements Listener {
    private final Set<UUID> tables = ConcurrentHashMap.newKeySet();
    private final PacketListenerAbstract outbound = new PacketListenerAbstract(PacketListenerPriority.HIGH) {
        @Override public void onPacketSend(PacketSendEvent event) {
            var type = event.getPacketType();
            if ((type!=PacketType.Play.Server.SET_SLOT && type!=PacketType.Play.Server.WINDOW_ITEMS)
                    || event.isCancelled() || tables.isEmpty()) return;
            UUID id = event.getUser().getUUID();
            if (id==null || !tables.contains(id)) return;
            if (type==PacketType.Play.Server.SET_SLOT) {
                var packet = new WrapperPlayServerSetSlot(event);
                if (packet.getWindowId()<=0 || packet.getSlot()!=0) return;
                ItemStack changed = preview(packet.getItem());
                if (changed==null) return;
                packet.setItem(changed);
            } else {
                var packet = new WrapperPlayServerWindowItems(event);
                if (packet.getWindowId()<=0 || packet.getItems().size()!=46) return;
                ItemStack changed = preview(packet.getItems().get(0));
                if (changed==null) return;
                var items = new ArrayList<>(packet.getItems());
                items.set(0,changed);
                packet.setItems(items);
            }
            event.markForReEncode(true);
        }
    };

    // A packet copy only. Paper owns the actual result, item ID, inventory and cost.
    private static ItemStack preview(ItemStack item) {
        if (item==null || !item.is(ItemTypes.PLAYER_HEAD) || !item.hasComponent(ComponentTypes.PROFILE)) return null;
        var values = item.getComponent(ComponentTypes.CUSTOM_DATA)
                .map(data -> data.getCompoundTagOrNull("PublicBukkitValues")).orElse(null);
        if (values==null) return null;
        String tier=values.getStringTagValueOrNull("backpacksplus:name");
        if (!"Advanced".equals(tier) && !"Mega".equals(tier)) return null;
        ItemStack copy = item.copy();
        copy.unsetComponent(ComponentTypes.PROFILE);
        return copy;
    }

    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void open(InventoryOpenEvent e) {
        UUID id=e.getPlayer().getUniqueId();
        if (e.getView().getType()==InventoryType.WORKBENCH && FloodgateApi.getInstance().isFloodgatePlayer(id))
            tables.add(id);
        else tables.remove(id);
    }
    @EventHandler public void close(InventoryCloseEvent e) { tables.remove(e.getPlayer().getUniqueId()); }
    @EventHandler public void leave(PlayerQuitEvent e) { tables.remove(e.getPlayer().getUniqueId()); }
    @Override public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this,this);
        PacketEvents.getAPI().getEventManager().registerListener(outbound);
    }
    @Override public void onDisable() {
        PacketEvents.getAPI().getEventManager().unregisterListener(outbound);
        tables.clear();
    }
}
