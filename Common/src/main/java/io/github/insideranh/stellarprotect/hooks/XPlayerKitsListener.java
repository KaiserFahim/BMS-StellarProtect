package io.github.insideranh.stellarprotect.hooks;

import io.github.insideranh.stellarprotect.cache.LoggerCache;
import io.github.insideranh.stellarprotect.data.PlayerProtect;
import io.github.insideranh.stellarprotect.database.entries.hooks.PlayerXKitEventLogEntry;
import io.github.insideranh.stellarprotect.enums.ActionType;
import io.github.insideranh.stellarprotect.utils.PlayerUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;

public class XPlayerKitsListener implements Listener {

    public boolean register(JavaPlugin plugin) {
        try {
            registerClaim(plugin);
            registerGive(plugin);
            return true;
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Could not enable XPlayerKits hook: " + exception.getMessage());
            return false;
        }
    }

    private void registerClaim(JavaPlugin plugin) throws ReflectiveOperationException {
        Class<? extends Event> eventClass = getEventClass("io.github.InsiderAnh.xPlayerKits.api.events.ClaimXKitEvent");
        Method getPlayer = eventClass.getMethod("getPlayer");
        Method getKitName = eventClass.getMethod("getKitName");

        EventExecutor executor = (listener, event) -> {
            if (event instanceof Cancellable && ((Cancellable) event).isCancelled()) return;

            Player player;
            String kitName;
            try {
                player = (Player) getPlayer.invoke(event);
                kitName = (String) getKitName.invoke(event);
            } catch (ReflectiveOperationException exception) {
                throw new EventException(exception);
            }
            if (ActionType.X_KIT_EVENT.shouldSkipLog(player.getWorld().getName(), kitName)) return;

            PlayerProtect playerProtect = PlayerProtect.getPlayer(player);
            if (playerProtect == null) return;

            LoggerCache.addLog(new PlayerXKitEventLogEntry(playerProtect.getPlayerId(), player.getLocation(), (byte) 0, kitName));
        };

        Bukkit.getPluginManager().registerEvent(eventClass, this, EventPriority.MONITOR, executor, plugin, true);
    }

    private void registerGive(JavaPlugin plugin) throws ReflectiveOperationException {
        Class<? extends Event> eventClass = getEventClass("io.github.InsiderAnh.xPlayerKits.api.events.GiveXKitEvent");
        Method getReceiver = eventClass.getMethod("getReceiver");
        Method getKitName = eventClass.getMethod("getKitName");
        Method getGiver = eventClass.getMethod("getGiver");

        EventExecutor executor = (listener, event) -> {
            if (event instanceof Cancellable && ((Cancellable) event).isCancelled()) return;

            Player receiver;
            String kitName;
            CommandSender sender;
            try {
                receiver = (Player) getReceiver.invoke(event);
                kitName = (String) getKitName.invoke(event);
                sender = (CommandSender) getGiver.invoke(event);
            } catch (ReflectiveOperationException exception) {
                throw new EventException(exception);
            }
            if (ActionType.X_KIT_EVENT.shouldSkipLog(receiver.getWorld().getName(), kitName)) return;

            long playerId = PlayerUtils.getPlayerOrConsoleId(sender);

            LoggerCache.addLog(new PlayerXKitEventLogEntry(playerId, receiver.getLocation(), (byte) 1, kitName));
        };

        Bukkit.getPluginManager().registerEvent(eventClass, this, EventPriority.MONITOR, executor, plugin, true);
    }

    private Class<? extends Event> getEventClass(String className) throws ClassNotFoundException {
        return Class.forName(className).asSubclass(Event.class);
    }

}
