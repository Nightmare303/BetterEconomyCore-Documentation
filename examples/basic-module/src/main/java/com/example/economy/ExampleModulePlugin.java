package com.example.economy;

import net.bettereconomy.core.api.platform.ModuleSession;
import net.bettereconomy.core.api.platform.PlatformService;
import net.bettereconomy.core.api.platform.PlatformState;
import net.bettereconomy.core.api.registry.RegistryKey;
import net.bettereconomy.core.api.taxonomy.TaxonomyDefinition;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Set;

public final class ExampleModulePlugin extends JavaPlugin {
    private PlatformService platform;
    private ModuleSession session;

    @Override
    public void onEnable() {
        RegisteredServiceProvider<PlatformService> registration =
                getServer().getServicesManager().getRegistration(PlatformService.class);

        if (registration == null) {
            getLogger().severe("BetterEconomy Core Platform API is unavailable.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        platform = registration.getProvider();

        try {
            session = platform.connect(this);
        } catch (RuntimeException error) {
            getLogger().severe("Cannot connect to BetterEconomy Core: " + error.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (platform.state() != PlatformState.READY
                || session.state() != PlatformState.READY) {
            getLogger().severe("BetterEconomy Platform or example module is not READY.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        TaxonomyDefinition rewardType = new TaxonomyDefinition(
                RegistryKey.parse("example:reward"),
                session.namespace(),
                null,
                Set.of(),
                Map.of("description", "Example reward category"),
                0L
        );

        TaxonomyDefinition persisted = platform.taxonomies().register(session, rewardType);
        getLogger().info("Connected to BetterEconomy Platform API " + platform.apiVersion()
                + " as module " + session.namespace()
                + "; taxonomy revision=" + persisted.revision());
    }

    @Override
    public void onDisable() {
        if (platform != null) {
            platform.disconnect(this);
        }
    }
}

