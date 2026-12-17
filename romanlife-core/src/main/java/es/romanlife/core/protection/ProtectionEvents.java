package es.romanlife.core.protection;

import es.romanlife.core.protection.config.ProtectionConfig;
import es.romanlife.core.protection.item.ProtectionItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ProtectionEvents {
    private boolean operator(PlayerEntity p, int level) { return p instanceof net.minecraft.entity.player.ServerPlayerEntity && ((net.minecraft.entity.player.ServerPlayerEntity)p).hasPermissionLevel(level); }
    @SubscribeEvent public void leftClick(PlayerInteractEvent.LeftClickBlock e) {
        if (e.getWorld().isClientSide || !(e.getPlayer() instanceof net.minecraft.entity.player.ServerPlayerEntity)) return;
        PlayerEntity p = e.getPlayer();
        if (p.getMainHandItem().getItem() != ProtectionItems.MARTILLO.get()) return;
        if (!operator(p, ProtectionConfig.HAMMER_PERMISSION_LEVEL.get())) { p.sendMessage(new StringTextComponent("Solo operadores pueden usar el MARTILLO."), p.getUUID()); e.setCanceled(true); return; }
        SelectionManager.set(p.getUUID(), e.getWorld().dimension().location(), e.getPos(), true);
        p.sendMessage(new StringTextComponent("Primera esquina: " + e.getPos().getX() + ", " + e.getPos().getY() + ", " + e.getPos().getZ()), p.getUUID());
        e.setCanceled(true);
    }
    @SubscribeEvent public void rightClick(PlayerInteractEvent.RightClickBlock e) {
        if (e.getWorld().isClientSide || !(e.getPlayer() instanceof net.minecraft.entity.player.ServerPlayerEntity)) return;
        PlayerEntity p = e.getPlayer(); Region region = RegionSavedData.get((ServerWorld)e.getWorld()).at(e.getWorld().dimension().location(), e.getPos());
        if (p.getMainHandItem().getItem() == ProtectionItems.MARTILLO.get()) {
            if (!operator(p, ProtectionConfig.HAMMER_PERMISSION_LEVEL.get())) { p.sendMessage(new StringTextComponent("Solo operadores pueden usar el MARTILLO."), p.getUUID()); e.setCanceled(true); return; }
            SelectionManager.set(p.getUUID(), e.getWorld().dimension().location(), e.getPos(), false);
            p.sendMessage(new StringTextComponent("Segunda esquina: " + e.getPos().getX() + ", " + e.getPos().getY() + ", " + e.getPos().getZ()), p.getUUID()); e.setCanceled(true); return;
        }
        if (region != null && !region.allows(RegionFlag.INTERACT) && !region.isMember(p.getUUID()) && !operator(p, 2)) { e.setCanceled(true); return; }
        if (region != null && !region.allows(RegionFlag.CHEST_ACCESS) && e.getWorld().getBlockState(e.getPos()).hasTileEntity() && !region.isMember(p.getUUID()) && !operator(p, 2)) e.setCanceled(true);
    }
    @SubscribeEvent public void breakBlock(BlockEvent.BreakEvent e) {
        if (e.getWorld().isClientSide() || !(e.getPlayer() instanceof PlayerEntity)) return;
        protectBuild(e, (PlayerEntity)e.getPlayer());
    }
    @SubscribeEvent public void placeBlock(BlockEvent.EntityPlaceEvent e) {
        if (e.getWorld().isClientSide() || !(e.getEntity() instanceof PlayerEntity)) return;
        protectBuild(e, (PlayerEntity)e.getEntity());
    }
    private void protectBuild(BlockEvent e, PlayerEntity p) {
        ServerWorld world = (ServerWorld)e.getWorld();
        Region r = RegionSavedData.get(world).at(world.dimension().location(), e.getPos());
        if (r != null && !r.allows(RegionFlag.BUILD) && !r.isMember(p.getUUID()) && !operator(p, 2)) e.setCanceled(true);
        else if (r != null && !ProtectionConfig.MEMBERS_CAN_BUILD.get() && !r.owner.equals(p.getUUID()) && !operator(p, 2)) e.setCanceled(true);
    }
    @SubscribeEvent public void damage(LivingDamageEvent e) {
        if (!(e.getEntityLiving().level instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld)e.getEntityLiving().level; Entity victim = e.getEntityLiving(); Entity attacker = e.getSource().getEntity();
        Region r = RegionSavedData.get(world).at(world.dimension().location(), victim.blockPosition()); if (r == null) return;
        if (victim instanceof PlayerEntity && attacker instanceof PlayerEntity && !r.allows(RegionFlag.PVP)) e.setCanceled(true);
        if (victim instanceof PlayerEntity && attacker instanceof MobEntity && !r.allows(RegionFlag.MOB_DAMAGE)) e.setCanceled(true);
    }
    @SubscribeEvent public void mobSpawn(EntityJoinWorldEvent e) {
        if (e.getWorld().isClientSide || !(e.getWorld() instanceof ServerWorld) || !(e.getEntity() instanceof MobEntity)) return;
        ServerWorld w = (ServerWorld)e.getWorld(); Region r = RegionSavedData.get(w).at(w.dimension().location(), e.getEntity().blockPosition());
        if (r != null && !r.allows(RegionFlag.MOB_SPAWNING)) e.setCanceled(true);
    }
    @SubscribeEvent public void explosion(ExplosionEvent.Detonate e) {
        if (!(e.getWorld() instanceof ServerWorld)) return;
        ServerWorld w = (ServerWorld)e.getWorld();
        e.getAffectedBlocks().removeIf(pos -> { Region r = RegionSavedData.get(w).at(w.dimension().location(), pos); return r != null && !r.allows(RegionFlag.EXPLOSIONS); });
        e.getAffectedEntities().removeIf(entity -> { Region r = RegionSavedData.get(w).at(w.dimension().location(), entity.blockPosition()); return r != null && !r.allows(RegionFlag.EXPLOSIONS); });
    }
    @SubscribeEvent public void fireSpread(BlockEvent.NeighborNotifyEvent e) {
        if (e.getWorld().isClientSide() || e.getState().getBlock() != Blocks.FIRE) return;
        ServerWorld w = (ServerWorld)e.getWorld(); Region r = RegionSavedData.get(w).at(w.dimension().location(), e.getPos());
        if (r != null && !r.allows(RegionFlag.FIRE_SPREAD)) e.setCanceled(true);
    }
}
