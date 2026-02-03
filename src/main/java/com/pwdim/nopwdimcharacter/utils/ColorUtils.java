package com.pwdim.nopwdimcharacter.utils;

import org.bukkit.ChatColor;

public class ColorUtils {

    public static String color(String text) { return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String color(String message, Object... args) {
        String formated = String.format(message, args);
        return ChatColor.translateAlternateColorCodes('&', formated);
    }
}