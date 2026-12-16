package local;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Bright surface overlays for Java and visible-face particles for Floodgate. */
public final class GlowingOres extends JavaPlugin implements Listener {
    private static final BlockFace[] SIDES = {BlockFace.UP,BlockFace.DOWN,BlockFace.NORTH,
        BlockFace.SOUTH,BlockFace.EAST,BlockFace.WEST};
    private static final Set<Material> ORES = EnumSet.noneOf(Material.class);
    static {
        for (Material m : Material.values())
            if (m.name().endsWith("_ORE") || m == Material.ANCIENT_DEBRIS) ORES.add(m);
    }
    private final Map<Location,BlockDisplay> overlays = new HashMap<>();
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this,this);
        Bukkit.getScheduler().runTaskTimer(this,this::refresh,10,10);
    }
    public void onDisable() {
        overlays.values().forEach(Entity::remove);
        overlays.clear();
    }
    @EventHandler(ignoreCancelled=true,priority=EventPriority.MONITOR)
    public void broken(BlockBreakEvent event) {
        BlockDisplay d=overlays.remove(event.getBlock().getLocation());
        if (d!=null) d.remove();
    }
    @EventHandler
    public void unload(ChunkUnloadEvent event) {
        Chunk c=event.getChunk();
        overlays.entrySet().removeIf(e -> {
            Location l=e.getKey();
            if (l.getWorld()!=c.getWorld() || (l.getBlockX()>>4)!=c.getX()
                || (l.getBlockZ()>>4)!=c.getZ()) return false;
            e.getValue().remove();
            return true;
        });
    }
    private void refresh() {
        Set<Location> keep=new HashSet<>();
        for (Player p:Bukkit.getOnlinePlayers()) scan(p,keep);
        overlays.entrySet().removeIf(e -> {
            if (keep.contains(e.getKey())) return false;
            e.getValue().remove();
            return true;
        });
    }
    private void scan(Player p, Set<Location> keep) {
        if(p.isDead() || p.getGameMode()==GameMode.SPECTATOR) return;
        World w=p.getWorld();
        Location eye=p.getEyeLocation();
        boolean bedrock=p.getUniqueId().getMostSignificantBits()==0;
        int count=0;
        for(int dx=-6;dx<=6;dx++) for(int dz=-6;dz<=6;dz++) {
            int x=eye.getBlockX()+dx,z=eye.getBlockZ()+dz;
            if(!w.isChunkLoaded(x>>4,z>>4)) continue;
            for(int dy=-6;dy<=6;dy++) {
                int y=eye.getBlockY()+dy;
                if(dx*dx+dy*dy+dz*dz>36 || y<=w.getMinHeight() || y>=w.getMaxHeight()-1) continue;
                Block b=w.getBlockAt(x,y,z);
                if(!ORES.contains(b.getType())) continue;
                for(BlockFace face:SIDES) {
                    int fx=face.getModX(),fy=face.getModY(),fz=face.getModZ();
                    if (!w.isChunkLoaded((x+fx)>>4,(z+fz)>>4) || !b.getRelative(face).getType().isAir()) continue;
                    Location point=b.getLocation().add(.5+.55*fx,.5+.55*fy,.5+.55*fz);
                    var ray=point.toVector().subtract(eye.toVector());
                    if (ray.lengthSquared()<0.001 || w.rayTraceBlocks(eye,ray,ray.length(),FluidCollisionMode.NEVER,true)!=null) continue;
                    if (bedrock) {
                        p.spawnParticle(Particle.END_ROD,point,1,0,0,0,0);
                    } else {
                        Location key=b.getLocation();
                        keep.add(key);
                        BlockDisplay d=overlays.get(key);
                        if(d==null || !d.isValid() || d.getBlock().getMaterial()!=b.getType()) {
                            if(d!=null) d.remove();
                            d=w.spawn(key.clone().subtract(.001,.001,.001),BlockDisplay.class,display->{
                                display.setPersistent(false);
                                display.setVisibleByDefault(false);
                                display.setBlock(b.getBlockData());
                                display.setBrightness(new Display.Brightness(15,15));
                                var t=display.getTransformation();
                                t.getScale().set(1.002f);
                                display.setTransformation(t);
                            });
                            overlays.put(key,d);
                        }
                        if(!p.canSee(d)) p.showEntity(this,d);
                    }
                    if(++count>=16) return;
                    break;
                }
            }
        }
    }
}
