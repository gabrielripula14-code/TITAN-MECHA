# TITAN MECHA
Mod Fabric para Minecraft Java 26.2. Requer Java 25, Fabric Loader e Fabric API.

## Comandos
- /titanmecha summon — constrói o mecha e inicia a pilotagem.
- /titanmecha status — mostra o estado da pilotagem.
- /titanmecha exit — encerra a pilotagem e recolhe as peças.
- /titanmecha fire — dispara o canhão de energia.
- /titanmecha missile — ataque de longo alcance com impacto explosivo.
- /titanmecha storm — ativa a Tempestade Rubra.

## Controles
WASD: movimento horizontal. Espaço/Shift: subir/descer. F: canhão. G: míssil. H: Tempestade Rubra. R: sair.
Os controles personalizados aparecem em Opções > Controles. Em multiplayer, instale o mod no cliente e no servidor.

## Implementação
O corpo é montado com 25 módulos block_display escalados, com altura visual aproximada de 100 blocos. O piloto fica invisível e sem colisão no cockpit; os módulos acompanham posição e rotação. A Tempestade Rubra gera arcos vermelhos, causa dano e repulsão e remove blocos destrutíveis numa área limitada. O míssil e a Tempestade Rubra têm recarga.

## Build
gradle build --no-daemon
Saída: build/libs/
