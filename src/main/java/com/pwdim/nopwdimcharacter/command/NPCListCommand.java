package com.pwdim.nopwdimcharacter.command;

import com.pwdim.nopwdimcharacter.NoPwdimCharacter;
import com.pwdim.nopwdimcharacter.utils.ColorUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NPCListCommand implements CommandExecutor {
    private final NoPwdimCharacter plugin;

    public NPCListCommand(NoPwdimCharacter plugin){
        this.plugin = plugin;
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] strings) {

        if (!(sender instanceof Player)){
            sender.sendMessage(ColorUtils.color("&cVocê precisa ser um jogador!"));
        }
        Player p = (Player) sender;
        listNPCsToChat(p);






        return true;
    }

    public void listNPCsToChat(Player player) {
        player.sendMessage("§a§lLista de NPCs salvos:");

        try (Connection connection = plugin.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT name, location_world FROM npcs");
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                player.sendMessage("§7- §e" + rs.getString("name") + " §8(Mundo: " + rs.getString("location_world") + ")");
            }

        } catch (SQLException e) {
            player.sendMessage("§cErro ao consultar banco de dados.");
        }
    }
}
