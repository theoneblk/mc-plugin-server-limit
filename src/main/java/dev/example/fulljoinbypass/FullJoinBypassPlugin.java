package dev.example.fulljoinbypass;

import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class FullJoinBypassPlugin extends JavaPlugin
        implements Listener {

    private static final String BYPASS_PERMISSION =
            "fulljoin.bypass";

    @Override
    public void onEnable() {
        VaultPermissions vaultPermissions =
                VaultPermissions.find(getServer());

        if (vaultPermissions != null) {
            getLogger().info(
                    "Vault permission provider found: "
                            + vaultPermissions.providerName()
            );
        } else {
            getLogger().warning(
                    "No Vault permission provider found. "
                            + "Full-server bypass is unavailable "
                            + "until a provider is registered."
            );
        }

        getServer().getPluginManager().registerEvents(this, this);
    }

    /**
     * Runs first, so that it lifts only the server's own "server is full"
     * denial. A plugin that denies the player afterwards has the last word.
     * With free slots, any denial comes from another plugin. Paper runs this
     * check twice per join: at login and when configuration finishes.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onServerFullCheck(PlayerServerFullCheckEvent event) {
        if (!BypassPolicy.isServerFullDenial(
                event,
                getServer().getOnlinePlayers().size(),
                getServer().getMaxPlayers()
        )) {
            return;
        }

        var profile = event.getPlayerProfile();

        VaultPermissions vaultPermissions =
                VaultPermissions.find(getServer());

        if (vaultPermissions == null) {
            getLogger().warning(
                    "No Vault permission provider; "
                            + "cannot grant bypass."
            );
            return;
        }

        if (profile.getId() == null || profile.getName() == null) {
            getLogger().warning(
                    "Missing UUID or player name."
            );
            return;
        }

        try {
            OfflinePlayer player =
                    getServer().getOfflinePlayer(profile.getId());

            boolean hasPermission = vaultPermissions.playerHas(
                    player, BYPASS_PERMISSION
            );

            if (hasPermission) {
                event.allow(true);
            }
            getLogger().info(
                    "Full-server bypass "
                            + (hasPermission ? "granted" : "denied")
                            + " for " + profile.getName()
            );
        } catch (RuntimeException | LinkageError exception) {
            getLogger().log(
                    Level.WARNING,
                    "Permission lookup failed for "
                            + profile.getName(),
                    exception
            );
        }
    }

    /**
     * Logged at FINE rather than INFO: it fires for every join, and the
     * full-server check already reports bypass decisions at INFO.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!getLogger().isLoggable(Level.FINE)) {
            return;
        }
        boolean hasPermission =
                event.getPlayer().hasPermission(BYPASS_PERMISSION);
        getLogger().fine(
                event.getPlayer().getName()
                        + (hasPermission ? " has " : " does not have ")
                        + BYPASS_PERMISSION
        );
    }
}
