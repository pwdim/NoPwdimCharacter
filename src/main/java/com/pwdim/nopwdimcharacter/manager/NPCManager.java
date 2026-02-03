package com.pwdim.nopwdimcharacter.manager;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.pwdim.nopwdimcharacter.NoPwdimCharacter;
import com.pwdim.nopwdimcharacter.utils.ColorUtils;
import fr.mrmicky.fastboard.FastBoard;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class NPCManager implements Listener {

    private static NoPwdimCharacter plugin;

    public NPCManager(NoPwdimCharacter plugin){
        this.plugin = plugin;
    }

    public static void createNPC(Player player, String npcName, Location location, String text){
        MinecraftServer nmsServer = ((CraftServer) Bukkit.getServer()).getServer();
        WorldServer nmsWorld = ((CraftWorld) player.getWorld()).getHandle();
        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), ColorUtils.color(npcName));
        NPCManager.changeSkin(npcName, gameProfile);

        EntityPlayer npc = new EntityPlayer(nmsServer,nmsWorld,gameProfile,new PlayerInteractManager(nmsWorld));
        npc.setCustomNameVisible(false);


        DataWatcher dw = npc.getDataWatcher();
        dw.watch(10, (byte) 127);

        Player npcPlayer = npc.getBukkitEntity().getPlayer();

        npcPlayer.setPlayerListName(ColorUtils.color("&8"+gameProfile.getId()));
        npcPlayer.setCustomNameVisible(false);


        npc.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());

        PlayerConnection connection = ((CraftPlayer)player).getHandle().playerConnection;
        connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, npc));
        connection.sendPacket(new PacketPlayOutNamedEntitySpawn(npc));
        connection.sendPacket(new PacketPlayOutEntityHeadRotation(npc, (byte) (npc.yaw * 256 / 360)));
        Bukkit.getScheduler().runTaskLater(plugin, () -> {

            connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, npc));

        }, 50L);



        setHologram(npcPlayer, text);
        for(Player viewer : Bukkit.getOnlinePlayers()){
            sendHideNametagPacket(viewer, npc);
        }
        saveNPC(npcPlayer, npcName, text);
        // I found out that skin parts such as sleeves and hat ect. are not loading using this solution.
        // The way to repair this, is to create separate class that extends EntityPlayer and in constructor call getDataWatcher().set(br,(byte)127); .
        // You need separate class because br field is protected. The other way is to use reflection, but I guess extended class is more usefull.
    }

    private static void changeSkin(String name, GameProfile profile){
        UUID uuid = Bukkit.getOfflinePlayer(name).getUniqueId();


        try {
            URL url = new URL("https://sessionserver.mojang.com/session/minecraft/profile/"+ uuid +"?unsigned=false");

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

           if (connection.getResponseCode() == HttpURLConnection.HTTP_OK){

               InputStreamReader reader = new InputStreamReader(connection.getInputStream());

               JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
               JsonArray properties = root.getAsJsonArray("properties");

               if (properties.size() > 0){
                   JsonObject firstProperty = properties.get(0).getAsJsonObject();

                   String texture = firstProperty.get("value").getAsString();
                   String signature = firstProperty.get("signature").getAsString();
                   profile.getProperties().put("textures", new Property("textures", texture,signature));
               }
           }

        } catch (Exception e){
            Bukkit.getLogger().info(ColorUtils.color("&4&l[ERROR] &c" + e.getMessage()));
        }
    }

    private static void setHologram(Player npc, String Hologram){
        Location loc = npc.getLocation();
        loc.add(0, 0.1, 0);
        ArmorStand armor = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);

        armor.setVelocity(new Vector(0, 0, 0));
        armor.setVisible(false);
        armor.setMarker(false);
        armor.setGravity(false);
        armor.setCustomNameVisible(true);
        armor.setCustomName(ColorUtils.color(Hologram));

    }

    private static void sendHideNametagPacket(Player viewer, EntityPlayer npc) {
        String teamName = "" + npc.getId();
        if (teamName.length() > 16) teamName = teamName.substring(0, 16);

        ScoreboardTeam team = new ScoreboardTeam(new Scoreboard(), teamName);
        team.setNameTagVisibility(ScoreboardTeamBase.EnumNameTagVisibility.NEVER);

        PlayerConnection connection = ((CraftPlayer) viewer).getHandle().playerConnection;


        PacketPlayOutScoreboardTeam removePacket = new PacketPlayOutScoreboardTeam(team, 1);
        connection.sendPacket(removePacket);

        PacketPlayOutScoreboardTeam createPacket = new PacketPlayOutScoreboardTeam(team, 0);
        connection.sendPacket(createPacket);


        PacketPlayOutScoreboardTeam addPlayerPacket = new PacketPlayOutScoreboardTeam(team,
                java.util.Collections.singletonList(npc.getName()), 3);
        connection.sendPacket(addPlayerPacket);
    }

    private static void saveNPC(Player p, String skin, String hologram){

        final String sql = "INSERT INTO npcs (uuid, name, mensagem, location_world, location_x, location_y, location_z, location_pitch, location_yaw) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (final Connection connection = plugin.getConnection();
             final PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, p.getUniqueId().toString());
            statement.setString(2, skin);
            statement.setString(3, hologram);
            statement.setString(4, p.getWorld().getName());
            statement.setDouble(5, p.getLocation().getX());
            statement.setDouble(6, p.getLocation().getY());
            statement.setDouble(7, p.getLocation().getZ());
            statement.setFloat(8, p.getLocation().getPitch());
            statement.setFloat(9, p.getLocation().getYaw());

            statement.executeUpdate();

        } catch (SQLException e) {
            Bukkit.getLogger().info(ColorUtils.color("&4&l[ERROR] &c "+ e.getMessage()));
        }
    }

    public static void renderNPC(Player player, String npcName, Location location, String text) {
        MinecraftServer nmsServer = ((CraftServer) Bukkit.getServer()).getServer();
        WorldServer nmsWorld = ((CraftWorld) location.getWorld()).getHandle();

        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), ColorUtils.color(npcName));
        changeSkin(npcName, gameProfile);

        EntityPlayer npc = new EntityPlayer(nmsServer, nmsWorld, gameProfile, new PlayerInteractManager(nmsWorld));

        DataWatcher dw = npc.getDataWatcher();
        dw.watch(10, (byte) 127);

        npc.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());

        PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;


        connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, npc));
        connection.sendPacket(new PacketPlayOutNamedEntitySpawn(npc));
        connection.sendPacket(new PacketPlayOutEntityHeadRotation(npc, (byte) (npc.yaw * 256 / 360)));

        connection.sendPacket(new PacketPlayOutEntityMetadata(npc.getId(), dw, true));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, npc));
        }, 50L);

        sendHideNametagPacket(player, npc);
    }

    @EventHandler
    public void onSignChange(SignChangeEvent e){
        Location loc = e.getBlock().getLocation();;
        loc.add(0.5, 0, 0.5);

        if (e.getLine(0).contains("[npc_create]")){

            String msg = ColorUtils.color(e.getLine(2) + " "+e.getLine(3));
            createNPC(e.getPlayer(), e.getLine(1), loc, msg);
            loc.getWorld().getBlockAt(loc).setType(org.bukkit.Material.AIR);
        }
    }

}
