package es.romanlife.core.protection.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import es.romanlife.core.protection.*;
import es.romanlife.core.protection.config.ProtectionConfig;
import es.romanlife.core.protection.item.ProtectionItems;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RomanCommand {
    @SubscribeEvent public void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSource> d = event.getDispatcher();
        d.register(Commands.literal("roman").then(Commands.literal("hammer").requires(s -> s.hasPermission(ProtectionConfig.HAMMER_PERMISSION_LEVEL.get())).executes(c -> giveHammer(c.getSource())))
            .then(Commands.literal("region").requires(s -> s.hasPermission(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get()))
                .then(Commands.literal("create").then(Commands.argument("nombre", StringArgumentType.word()).executes(c -> create(c.getSource(), StringArgumentType.getString(c, "nombre")))))
                .then(Commands.literal("delete").then(Commands.argument("nombre", StringArgumentType.word()).executes(c -> delete(c.getSource(), StringArgumentType.getString(c, "nombre")))))
                .then(Commands.literal("info").then(Commands.argument("nombre", StringArgumentType.word()).executes(c -> info(c.getSource(), StringArgumentType.getString(c, "nombre")))))
                .then(Commands.literal("addmember").then(Commands.argument("region", StringArgumentType.word()).then(Commands.argument("jugador", EntityArgument.player()).executes(c -> member(c.getSource(), StringArgumentType.getString(c, "region"), EntityArgument.getPlayer(c, "jugador"), true)))))
                .then(Commands.literal("removemember").then(Commands.argument("region", StringArgumentType.word()).then(Commands.argument("jugador", EntityArgument.player()).executes(c -> member(c.getSource(), StringArgumentType.getString(c, "region"), EntityArgument.getPlayer(c, "jugador"), false)))))
                .then(Commands.literal("setowner").then(Commands.argument("region", StringArgumentType.word()).then(Commands.argument("jugador", EntityArgument.player()).executes(c -> setOwner(c.getSource(), StringArgumentType.getString(c, "region"), EntityArgument.getPlayer(c, "jugador"))))))
                .then(Commands.literal("flag").then(Commands.argument("region", StringArgumentType.word()).then(Commands.argument("flag", StringArgumentType.word()).then(Commands.argument("valor", BoolArgumentType.bool()).executes(c -> flag(c.getSource(), StringArgumentType.getString(c, "region"), StringArgumentType.getString(c, "flag"), BoolArgumentType.getBool(c, "valor")))))))
                .then(Commands.literal("flags").then(Commands.argument("region", StringArgumentType.word()).executes(c -> flags(c.getSource(), StringArgumentType.getString(c, "region")))))));
    }
    private int giveHammer(CommandSource source) throws Exception {
        ServerPlayerEntity player = source.getPlayerOrException();
        if (!player.hasPermissionLevel(ProtectionConfig.HAMMER_PERMISSION_LEVEL.get())) return fail(source, "Solo operadores pueden obtener el MARTILLO.");
        ItemStack stack = new ItemStack(ProtectionItems.MARTILLO.get());
        if (!player.inventory.add(stack)) player.drop(stack, false);
        source.sendSuccess(new StringTextComponent("Has recibido el MARTILLO."), false); return 1;
    }
    private int create(CommandSource source, String name) throws Exception {
        ServerPlayerEntity player = source.getPlayerOrException();
        if (!player.hasPermissionLevel(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get())) return fail(source, "No tienes permiso para crear regiones.");
        if (!name.matches("[A-Za-z0-9_-]{1,32}")) { source.sendFailure(new StringTextComponent("Nombre inválido: usa 1-32 letras, números, guion o guion bajo.")); return 0; }
        SelectionManager.Selection s = SelectionManager.get(player.getUUID());
        if (s == null || !s.complete()) { source.sendFailure(new StringTextComponent("Selecciona ambas esquinas con el MARTILLO primero.")); return 0; }
        if (!s.dimension.equals(player.level.dimension().location())) { source.sendFailure(new StringTextComponent("La selección pertenece a otra dimensión.")); return 0; }
        RegionSavedData data = RegionSavedData.get((ServerWorld)player.level);
        if (data.get(name) != null) { source.sendFailure(new StringTextComponent("Ya existe una región con ese nombre.")); return 0; }
        Region r = new Region(name, s.dimension, s.first, s.second, player.getUUID());
        if (!data.add(r)) { source.sendFailure(new StringTextComponent("La región se superpone con otra región.")); return 0; }
        source.sendSuccess(new StringTextComponent("Región " + name + " creada con propietario " + player.getName().getString() + "."), false); return 1;
    }
    private int delete(CommandSource source, String name) throws Exception {
        RegionSavedData data = RegionSavedData.get((ServerWorld)source.getLevel()); Region r = data.get(name);
        if (r == null) return fail(source, "No existe esa región.");
        if (!source.hasPermission(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get()) && !r.owner.equals(source.getPlayerOrException().getUUID())) return fail(source, "No tienes permiso para modificar esta región.");
        data.remove(name); return success(source, "Región eliminada: " + name);
    }
    private int info(CommandSource source, String name) throws Exception {
        Region r = RegionSavedData.get((ServerWorld)source.getLevel()).get(name); if (r == null) return fail(source, "No existe esa región.");
        StringBuilder text = new StringBuilder("Región ").append(r.name).append(" | dimensión ").append(r.dimension).append(" | owner ").append(r.owner).append(" | límites [").append(r.minX).append(',').append(r.minY).append(',').append(r.minZ).append("] a [").append(r.maxX).append(',').append(r.maxY).append(',').append(r.maxZ).append("] | miembros ").append(r.members.size());
        source.sendSuccess(new StringTextComponent(text.toString()), false); return 1;
    }
    private int member(CommandSource source, String name, ServerPlayerEntity target, boolean add) throws Exception {
        Region r = RegionSavedData.get((ServerWorld)source.getLevel()).get(name); if (r == null) return fail(source, "No existe esa región.");
        if (!source.hasPermission(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get()) && !r.owner.equals(source.getPlayerOrException().getUUID())) return fail(source, "No tienes permiso para modificar esta región.");
        boolean changed = add ? r.members.add(target.getUUID()) : r.members.remove(target.getUUID());
        if (add && target.getUUID().equals(r.owner)) return fail(source, "El propietario ya tiene acceso.");
        if (changed) RegionSavedData.get((ServerWorld)source.getLevel()).setDirty();
        return success(source, (add ? "Miembro añadido: " : "Miembro eliminado: ") + target.getName().getString());
    }
    private int setOwner(CommandSource source, String name, ServerPlayerEntity target) throws Exception {
        Region r = RegionSavedData.get((ServerWorld)source.getLevel()).get(name); if (r == null) return fail(source, "No existe esa región.");
        if (!source.hasPermission(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get()) && !r.owner.equals(source.getPlayerOrException().getUUID())) return fail(source, "No tienes permiso para modificar esta región.");
        r.members.remove(target.getUUID()); r.owner = target.getUUID(); RegionSavedData.get((ServerWorld)source.getLevel()).setDirty(); return success(source, "Nuevo propietario: " + target.getName().getString());
    }
    private int flag(CommandSource source, String name, String rawFlag, boolean value) throws Exception {
        Region r = RegionSavedData.get((ServerWorld)source.getLevel()).get(name); if (r == null) return fail(source, "No existe esa región.");
        if (!source.hasPermission(ProtectionConfig.ADMIN_PERMISSION_LEVEL.get()) && !r.owner.equals(source.getPlayerOrException().getUUID())) return fail(source, "No tienes permiso para modificar esta región.");
        RegionFlag f = RegionFlag.fromId(rawFlag); if (f == null) return fail(source, "Flag desconocida. Válidas: pvp, build, chest-access, interact, mob-spawning, fire-spread, explosions, mob-damage.");
        r.flags.put(f, value); RegionSavedData.get((ServerWorld)source.getLevel()).setDirty(); return success(source, f.id() + " = " + value);
    }
    private int flags(CommandSource source, String name) {
        Region r = RegionSavedData.get((ServerWorld)source.getLevel()).get(name); if (r == null) return fail(source, "No existe esa región.");
        StringBuilder b = new StringBuilder("Flags de ").append(r.name).append(": "); for (RegionFlag f : RegionFlag.values()) b.append(f.id()).append('=').append(r.allows(f)).append(' ');
        source.sendSuccess(new StringTextComponent(b.toString()), false); return 1;
    }
    private int fail(CommandSource source, String message) { source.sendFailure(new StringTextComponent(message)); return 0; }
    private int success(CommandSource source, String message) { source.sendSuccess(new StringTextComponent(message), false); return 1; }
}
