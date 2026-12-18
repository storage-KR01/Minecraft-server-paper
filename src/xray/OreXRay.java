package local;

import java.util.*;
import io.papermc.paper.math.Position;
import io.papermc.paper.math.BlockPosition;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;

/** Personal client overlay. Never modifies the world, drops, or attributes. */
public final class OreXRay extends JavaPlugin implements Listener {
    private static final int RANGE=6;
    private static final Set<Material> ROCK=EnumSet.of(
        Material.STONE,Material.DEEPSLATE,Material.TUFF,Material.GRANITE,
        Material.DIORITE,Material.ANDESITE,Material.CALCITE,Material.DIRT,
        Material.GRAVEL,Material.SAND,Material.SANDSTONE,Material.NETHERRACK,
        Material.BASALT,Material.SMOOTH_BASALT,Material.BLACKSTONE,
        Material.SOUL_SOIL,Material.END_STONE,Material.DRIPSTONE_BLOCK);
    private final Map<UUID,Set<BlockPosition>> views=new HashMap<>();
    private BlockData glass;
    public void onEnable() {
        glass=Material.GLASS.createBlockData();
        Bukkit.getPluginManager().registerEvents(this,this);
        Bukkit.getScheduler().runTaskTimer(this,()->{
            for(Player p:Bukkit.getOnlinePlayers()){
                if(!views.containsKey(p.getUniqueId())) continue;
                if(p.isDead() || !p.hasPermission("orexray.use")) stop(p);
                else render(p);
            }
        },10,10);
    }
    public void onDisable(){
        for(Player p:Bukkit.getOnlinePlayers()) stop(p);
        views.clear();
    }
    @EventHandler public void quit(PlayerQuitEvent e){views.remove(e.getPlayer().getUniqueId());}
    @EventHandler public void death(PlayerDeathEvent e){stop(e.getEntity());}
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void teleport(PlayerTeleportEvent e){stop(e.getPlayer());}
    @EventHandler public void changed(PlayerChangedWorldEvent e){views.remove(e.getPlayer().getUniqueId());}

    public boolean onCommand(CommandSender sender,Command cmd,String label,String[] args){
        if(!(sender instanceof Player p)){
            sender.sendMessage("Dùng /xray trong game.");
            return true;
        }
        UUID id=p.getUniqueId();
        boolean active=views.containsKey(id);
        if(args.length>1) return false;
        String mode=args.length==0?(active?"off":"on"):args[0].toLowerCase(Locale.ROOT);
        switch(mode){
            case "on" -> {
                if(!active && !p.isDead()){
                    views.put(id,new HashSet<>());
                    render(p);
                }
            }
            case "off" -> stop(p);
            case "status" -> {}
            default -> {return false;}
        }
        p.sendMessage(views.containsKey(id)?"X-Ray đã bật · 6 block · /xray off để tắt":"X-Ray đang tắt");
        return true;
    }
    public List<String> onTabComplete(CommandSender s,Command c,String l,String[] a){
        return a.length==1?List.of("on","off","status").stream().filter(k->k.startsWith(a[0])).toList():List.of();
    }
    private void restore(Player p,Set<BlockPosition> old,Map<BlockPosition,BlockData> changes){
        World w=p.getWorld();
        for(var b:old){
            if(w.isChunkLoaded(b.blockX()>>4,b.blockZ()>>4))
                changes.put(b,w.getBlockAt(b.blockX(),b.blockY(),b.blockZ()).getBlockData());
        }
        if(!changes.isEmpty()) p.sendMultiBlockChange(changes);
    }
    private void stop(Player p){
        var old=views.remove(p.getUniqueId());
        if(old!=null){
            restore(p,old,new HashMap<>());
            p.sendActionBar(Component.empty());
        }
    }
    private void render(Player p){
        var old=views.get(p.getUniqueId());
        var next=new HashSet<BlockPosition>();
        var changes=new HashMap<BlockPosition,BlockData>();
        var eye=p.getEyeLocation();
        World w=p.getWorld();
        int best=Integer.MAX_VALUE;
        String ore="X-Ray · Không có quặng trong 6 block";
        for(int dx=-RANGE;dx<=RANGE;dx++) for(int dz=-RANGE;dz<=RANGE;dz++){
            int x=eye.getBlockX()+dx,z=eye.getBlockZ()+dz;
            if(!w.isChunkLoaded(x>>4,z>>4)) continue;
            for(int dy=-RANGE;dy<=RANGE;dy++){
                int dist=dx*dx+dy*dy+dz*dz,y=eye.getBlockY()+dy;
                if(dist>RANGE*RANGE || y<w.getMinHeight() || y>=w.getMaxHeight()) continue;
                Material m=w.getBlockAt(x,y,z).getType();
                if(ROCK.contains(m)){
                    var b=Position.block(x,y,z);
                    next.add(b);
                    if(!old.remove(b)) changes.put(b,glass);
                } else if(dist<best && (m.name().endsWith("_ORE") || m==Material.ANCIENT_DEBRIS)){
                    best=dist;
                    ore=m.name().replace('_',' ')+" · XYZ "+x+" "+y+" "+z;
                }
            }
        }
        restore(p,old,changes);
        views.put(p.getUniqueId(),next);
        p.sendActionBar(Component.text(ore));
    }
}
