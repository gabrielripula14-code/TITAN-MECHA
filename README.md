# TITAN MECHA
Mod Fabric para Minecraft Java 26.2. Requer Java 25, Fabric Loader 0.20.1 e Fabric API 0.161.2+26.2.

## Comandos
- `/titanmecha summon` — monta o robô em blocos individuais e inicia a pilotagem.
- `/titanmecha status` — mostra progresso ou estado da pilotagem.
- `/titanmecha exit` — cancela a montagem ou recolhe o mecha.
- `/titanmecha fire` — canhão de energia.
- `/titanmecha missile` — míssil de impacto.

## Controles
WASD: deslocamento. Espaço/Shift: subir e descer. F: canhão. G: míssil. Segurar H: carregar a Tempestade Rubra (até 6 segundos); soltar H: disparar. R: sair.

## Modelo voxel
O TITAN MECHA tem 100 blocos de altura e é construído com entidades `block_display` individuais. Cada entidade mostra um bloco vanilla em escala explícita `1×1×1`; não há placas gigantes nem texturas esticadas. A paleta usa ardósia, tijolos de ardósia, quartzo, pedra cinzelada, terracota vermelha, vidro vermelho, redstone e lanternas do mar. O modelo tem cabeça, visor, tronco com reator, mochila, ombros, braços, mãos, pernas, pés, canhão e lançadores nos ombros.

A montagem é distribuída em lotes de 48 blocos por tick. As peças são criadas diretamente nas coordenadas finais e associadas por posição, sem depender da busca por tags para descobrir a geometria. Em caso de montagem incompleta, o log informa os índices ausentes e os displays recém-criados são removidos.

## Build
gradle build --no-daemon
Saída: `build/libs/`
