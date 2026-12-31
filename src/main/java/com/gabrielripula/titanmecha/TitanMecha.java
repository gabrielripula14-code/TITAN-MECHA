package com.gabrielripula.titanmecha;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TitanMecha implements ModInitializer {
    public static final String MOD_ID = "titanmecha";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("TITAN MECHA inicializado. Núcleo inicial do projeto carregado.");
    }
}
