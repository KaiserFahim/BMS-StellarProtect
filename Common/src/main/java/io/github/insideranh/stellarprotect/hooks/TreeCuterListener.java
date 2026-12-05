package io.github.insideranh.stellarprotect.hooks;

import io.github.insideranh.stellarprotect.listeners.BlockListener;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.List;

public class TreeCuterListener implements Listener {

    public boolean register(JavaPlugin plugin) {
        try {
            Class<? extends Event> eventClass = Class.forName("pl.norbit.treecuter.api.listeners.TreeCutEvent").asSubclass(Event.class);
            Method getPlayer = eventClass.getMethod("getPlayer");
            Method getBlocks = eventClass.getMethod("getBlocks");

            EventExecutor executor = (listener, event) -> {
                Player player;
                List<Block> blocks;
                try {
                    player = (Player) getPlayer.invoke(event);
                    @SuppressWarnings("unchecked")
                    List<Block> eventBlocks = (List<Block>) getBlocks.invoke(event);
                    blocks = eventBlocks;
                } catch (ReflectiveOperationException exception) {
                    throw new EventException(exception);
                }

                for (Block block : blocks) {
                    BlockListener.processBlockBreak(block, player, -2);
                }
            };

            Bukkit.getPluginManager().registerEvent(eventClass, this, EventPriority.NORMAL, executor, plugin, false);
            return true;
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Could not enable TreeCuter hook: " + exception.getMessage());
            return false;
        }
    }

}
