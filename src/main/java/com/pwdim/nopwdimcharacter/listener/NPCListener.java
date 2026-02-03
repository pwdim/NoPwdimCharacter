package com.pwdim.nopwdimcharacter.listener;

import com.pwdim.nopwdimcharacter.NoPwdimCharacter;
import com.pwdim.nopwdimcharacter.manager.NPCManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class NPCListener implements Listener {

    private final NoPwdimCharacter plugin;

    public NPCListener(NoPwdimCharacter plugin){
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();


        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.loadNPCDatabase(p);
        }, 20L);
    }
}
