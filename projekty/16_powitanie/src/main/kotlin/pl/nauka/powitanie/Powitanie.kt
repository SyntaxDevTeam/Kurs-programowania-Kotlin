package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {

    override fun onEnable() {
        logger.info("Witaj! Moj pierwszy plugin dziala.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
