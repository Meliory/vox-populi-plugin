package com.meliory.voxpopuli.utils;

import com.meliory.voxpopuli.VoxPopuli;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Gestor de mensajes configurables con soporte para MiniMessage
 * Permite usar gradientes, colores hexadecimales y formato avanzado
 */
public class MessagesConfig {

    private final VoxPopuli plugin;
    private final MiniMessage miniMessage;

    public MessagesConfig(VoxPopuli plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
    }

    /**
     * Obtiene un mensaje configurado y lo convierte a Component usando MiniMessage
     */
    public Component getMessage(String path) {
        FileConfiguration config = plugin.getConfig();
        String message = config.getString("messages." + path, "");
        return miniMessage.deserialize(message);
    }

    /**
     * Obtiene un mensaje con reemplazo de placeholders
     */
    public Component getMessage(String path, String placeholder, String value) {
        FileConfiguration config = plugin.getConfig();
        String message = config.getString("messages." + path, "");

        // Crear resolver para el placeholder
        TagResolver resolver = Placeholder.unparsed(placeholder.replace("{", "").replace("}", ""), value);
        return miniMessage.deserialize(message, resolver);
    }

    /**
     * Obtiene un mensaje con múltiples placeholders
     */
    public Component getMessage(String path, TagResolver... resolvers) {
        FileConfiguration config = plugin.getConfig();
        String message = config.getString("messages." + path, "");
        return miniMessage.deserialize(message, resolvers);
    }

    /**
     * Obtiene un mensaje como String sin convertir
     */
    public String getMessageRaw(String path) {
        return plugin.getConfig().getString("messages." + path, "");
    }

    /**
     * Obtiene un mensaje como String con reemplazo de placeholders
     */
    public String getMessageRaw(String path, String placeholder, String value) {
        String message = plugin.getConfig().getString("messages." + path, "");
        return message.replace(placeholder, value);
    }

    /**
     * Obtiene la instancia de MiniMessage
     */
    public MiniMessage getMiniMessage() {
        return miniMessage;
    }
}
