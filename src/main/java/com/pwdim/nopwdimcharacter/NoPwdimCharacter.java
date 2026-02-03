package com.pwdim.nopwdimcharacter;


import com.pwdim.nopwdimcharacter.command.NPCCommand;
import com.pwdim.nopwdimcharacter.command.NPCListCommand;
import com.pwdim.nopwdimcharacter.database.ConnectDatabase;
import com.pwdim.nopwdimcharacter.listener.NPCListener;
import com.pwdim.nopwdimcharacter.manager.NPCManager;
import com.pwdim.nopwdimcharacter.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.UUID;

public final class NoPwdimCharacter extends JavaPlugin {
    private static NoPwdimCharacter instance;


    public NPCManager npcManager;

    public static NoPwdimCharacter getInstance(){
        return instance;
    }

    private void setInstance(NoPwdimCharacter instance){
        this.instance = instance;
    }

    private final HashMap<UUID, HashMap<String, String>> npcHashmap = new HashMap<>();

//    private File path = new File(this.getDataFolder() + "/npcs");
//    private final ArrayList<NPC> customNPCArray = new ArrayList<>();

    private ConnectDatabase database;


    @Override
    public void onEnable() {
        setInstance(this);
        this.database = new ConnectDatabase();
        this.database.setup();

        this.npcManager = new NPCManager(this);

        this.initTables();

        if (getDataFolder().exists()){
            getDataFolder().mkdir();
            Bukkit.getLogger().info(ColorUtils.color("&b[NPC] &9Pasta de configuração criada com sucesso"));
        }
//        setUpNpcs();

        String prefix = ColorUtils.color("&b&o[NPC] &a");
        getCommand("npccreate").setExecutor(new NPCCommand());
        getCommand("npclist").setExecutor(new NPCListCommand(this));

        // Registrar o evento de carregar NPCs quando o player entra
        getServer().getPluginManager().registerEvents(new NPCManager(this), this);
        getServer().getPluginManager().registerEvents(new NPCListener(this), this);
        Bukkit.getConsoleSender().sendMessage(prefix + ColorUtils.color("&aSetando os NPC's"));

    }

    // Location{world=CraftWorld{name=world},x=104.98234337410527,y=65.0,z=238.70628669725508,pitch=28.531837,yaw=-29.162598}

    private void initTables() {
        final String sql = "CREATE TABLE IF NOT EXISTS npcs(" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "uuid VARCHAR(36), " +
                "name VARCHAR(16) NOT NULL," +
                "mensagem TEXT, " +
                "location_world VARCHAR(255) NOT NULL, " +
                "location_x DOUBLE NOT NULL, " +
                "location_y DOUBLE NOT NULL, " +
                "location_z DOUBLE NOT NULL, " +
                "location_pitch FLOAT NOT NULL, " +
                "location_yaw FLOAT NOT NULL);";

        try (Connection conn = getConnection()) {
            conn.createStatement().executeUpdate(sql);
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao criar tabelas: " + e.getMessage());
        }
    }

    public void loadNPCDatabase(Player p) {
        final String sql = "SELECT * FROM npcs";

        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String name = resultSet.getString("name");
                String text = resultSet.getString("mensagem");
                String worldName = resultSet.getString("location_world");

                double x = resultSet.getDouble("location_x");
                double y = resultSet.getDouble("location_y");
                double z = resultSet.getDouble("location_z");
                float pitch = resultSet.getFloat("location_pitch");
                float yaw = resultSet.getFloat("location_yaw");

                World world = Bukkit.getWorld(worldName);
                if (world != null) {
                    Location loc = new Location(world, x, y, z, yaw, pitch);

                    NPCManager.renderNPC(p, name, loc, text);
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Erro ao carregar NPCs: " + e.getMessage());
        }
    }
    public Connection getConnection() throws SQLException {
        return this.database.getConnection();
    }

//    private void setUpNpcs(){
//        try {
//            for (File file : path.listFiles()){
//                JSONParser jsonParser = new JSONParser();
//                Object parsed = jsonParser.parse(new FileReader(file.getPath()));
//                JSONObject jsonObject = (JSONObject) parsed;
//                String npcName = (String) jsonObject.get("npcname");
//                System.out.println(npcName);
//
//                JSONObject itemObject = (JSONObject) jsonObject.get("npc");
//            }
//
//        }catch (ParseException | IOException e){
//            e.printStackTrace();
//        }
//    }

    @Override
    public void onDisable() {
        String prefix = ColorUtils.color("&b&o[NPC] &a");

        Bukkit.getConsoleSender().sendMessage(prefix + ColorUtils.color("&4Desligando os NPCS"));
    }

    public HashMap<UUID, HashMap<String, String>> getNpcHashmap() {
        return npcHashmap;
    }

}
