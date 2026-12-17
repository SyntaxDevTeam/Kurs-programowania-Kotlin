package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        saveDefaultConfig()
        val menu = PowitanieMenu(this)
        val podroze = Podroze(this)

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this, menu, podroze)
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(this), this)
        server.pluginManager.registerEvents(OchronaListener(this), this)
        server.pluginManager.registerEvents(PowitanieMenuListener(this, menu), this)

        logger.info("Konfiguracja, listenery, komenda i menu zostaly zaladowane.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }

    fun message(
        key: String,
        placeholders: Map<String, String> = emptyMap()
    ): String {
        var text = config.getString("messages.$key")
            ?: "&cBrak komunikatu: $key"

        text = text.replace("{prefix}", config.getString("prefix") ?: "")
        placeholders.forEach { (name, value) ->
            text = text.replace("{$name}", value)
        }
        return ChatColor.translateAlternateColorCodes('&', text)
    }
}
