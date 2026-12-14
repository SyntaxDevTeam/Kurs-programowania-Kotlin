package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        server.pluginManager.registerEvents(GraczListener(), this)
        server.pluginManager.registerEvents(OchronaListener(), this)
        logger.info("Listenery zostaly zarejestrowane.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
