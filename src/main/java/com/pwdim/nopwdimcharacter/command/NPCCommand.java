package com.pwdim.nopwdimcharacter.command;

import com.pwdim.nopwdimcharacter.manager.NPCManager;
import com.pwdim.nopwdimcharacter.utils.ColorUtils;
import org.bukkit.Color;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.NPC;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class NPCCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label,String[] args) {
        if (sender instanceof Player){
            Player p = (Player) sender;


            if (!(p.hasPermission("npc.create"))){
                p.sendMessage(ColorUtils.color("&cSem permissão!"));
            }

            if (args == null){
                p.sendMessage(ColorUtils.color("&cUse: /npc <skin> <texto>"));
            }

            assert args != null;
            String[] newmsg = Arrays.copyOfRange(args, 1, args.length);
            String title = String.join(" ", newmsg);

            NPCManager.createNPC(p, args[0], p.getLocation(), title);

        } else {
            sender.sendMessage(ColorUtils.color("&cPrecisa ser um jogador!"));
        }
        return true;
    }
}
