package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand()
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(), this)
        server.pluginManager.registerEvents(OchronaListener(), this)
        logger.info("Listenery i komenda zostaly zarejestrowane.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
