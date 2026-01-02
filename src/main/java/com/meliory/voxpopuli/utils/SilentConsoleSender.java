package com.meliory.voxpopuli.utils;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.audience.MessageType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/**
 * CommandSender silencioso que no muestra mensajes de feedback en el chat
 * Se usa para ejecutar comandos sin que aparezcan mensajes como "[Server: ...]"
 */
public class SilentConsoleSender implements ConsoleCommandSender {

    private final ConsoleCommandSender delegate;

    public SilentConsoleSender() {
        this.delegate = Bukkit.getConsoleSender();
    }

    @Override
    public void sendMessage(@NotNull String message) {
        // No hacer nada - silenciar mensaje
    }

    @Override
    public void sendMessage(@NotNull String... messages) {
        // No hacer nada - silenciar mensajes
    }

    @Override
    public void sendMessage(@Nullable UUID sender, @NotNull String message) {
        // No hacer nada - silenciar mensaje
    }

    @Override
    public void sendMessage(@Nullable UUID sender, @NotNull String... messages) {
        // No hacer nada - silenciar mensajes
    }

    @Override
    public void sendRawMessage(@NotNull String message) {
        // No hacer nada - silenciar mensaje
    }

    @Override
    public void sendRawMessage(@Nullable UUID sender, @NotNull String message) {
        // No hacer nada - silenciar mensaje
    }

    // Delegar todos los demás métodos al ConsoleSender real
    @Override
    public @NotNull Server getServer() {
        return delegate.getServer();
    }

    @Override
    public @NotNull String getName() {
        return delegate.getName();
    }

    @Override
    public @NotNull Component name() {
        return delegate.name();
    }

    @Override
    public @NotNull Spigot spigot() {
        return delegate.spigot();
    }

    @Override
    public boolean isPermissionSet(@NotNull String name) {
        return delegate.isPermissionSet(name);
    }

    @Override
    public boolean isPermissionSet(@NotNull Permission perm) {
        return delegate.isPermissionSet(perm);
    }

    @Override
    public boolean hasPermission(@NotNull String name) {
        return delegate.hasPermission(name);
    }

    @Override
    public boolean hasPermission(@NotNull Permission perm) {
        return delegate.hasPermission(perm);
    }

    @Override
    public @NotNull PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value) {
        return delegate.addAttachment(plugin, name, value);
    }

    @Override
    public @NotNull PermissionAttachment addAttachment(@NotNull Plugin plugin) {
        return delegate.addAttachment(plugin);
    }

    @Override
    public @Nullable PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value, int ticks) {
        return delegate.addAttachment(plugin, name, value, ticks);
    }

    @Override
    public @Nullable PermissionAttachment addAttachment(@NotNull Plugin plugin, int ticks) {
        return delegate.addAttachment(plugin, ticks);
    }

    @Override
    public void removeAttachment(@NotNull PermissionAttachment attachment) {
        delegate.removeAttachment(attachment);
    }

    @Override
    public void recalculatePermissions() {
        delegate.recalculatePermissions();
    }

    @Override
    public @NotNull Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return delegate.getEffectivePermissions();
    }

    @Override
    public boolean isOp() {
        return delegate.isOp();
    }

    @Override
    public void setOp(boolean value) {
        delegate.setOp(value);
    }

    // Métodos de Conversable (deprecated pero requeridos)
    @Override
    @SuppressWarnings("removal")
    public boolean isConversing() {
        return delegate.isConversing();
    }

    @Override
    @SuppressWarnings("removal")
    public void acceptConversationInput(@NotNull String input) {
        delegate.acceptConversationInput(input);
    }

    @Override
    @SuppressWarnings("removal")
    public boolean beginConversation(@NotNull Conversation conversation) {
        return delegate.beginConversation(conversation);
    }

    @Override
    @SuppressWarnings("removal")
    public void abandonConversation(@NotNull Conversation conversation) {
        delegate.abandonConversation(conversation);
    }

    @Override
    @SuppressWarnings("removal")
    public void abandonConversation(@NotNull Conversation conversation, @NotNull ConversationAbandonedEvent details) {
        delegate.abandonConversation(conversation, details);
    }
}
