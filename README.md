# TITAN MECHA

Mod Fabric para Minecraft Java 26.2. Requer Java 25, Fabric Loader 0.20.1 e Fabric API 0.161.2+26.2.

## Dano e colisão dos ataques
A seleção de alvos usa interseção do raio do disparo com a caixa real da entidade, incluindo espessura da arma e bloqueio por paredes. O dano em área usa interseção esfera-caixa para contemplar mobs altos e largos. O build executa diagnósticos geométricos determinísticos para raio frontal, alvo fora do alcance, raio paralelo, alvo largo, explosão e mira diagonal.

## Dano e colisão dos ataques
Canhão e míssil agora encerram o disparo no primeiro bloco atingido ou no primeiro alvo vivo encontrado ao longo da mira, em vez de explodirem sempre a 28/44 blocos. A Tempestade Rubra também usa o ponto real de mira. As mensagens de retorno informam quantos alvos receberam dano confirmado pelo servidor.

## Comandos
- `/titanmecha summon` — monta o robô em blocos individuais e inicia a pilotagem.
- `/titanmecha status` — mostra progresso ou estado da pilotagem.
- `/titanmecha exit` — cancela a montagem ou recolhe o mecha.
- `/titanmecha fire` — canhão de energia.
- `/titanmecha missile` — míssil de impacto.

## Controles
WASD: deslocamento. Espaço/Shift: subir e descer. F: canhão. G: míssil. Segurar H: carregar a Tempestade Rubra (até 6 segundos); soltar H: disparar. R: sair.

## Modelo visual (prévia 0.2.0-alpha.7)
O TITAN MECHA tem 100 blocos de altura e é montado com entidades `block_display` individuais, cada uma usando um bloco vanilla em escala real `1×1×1`. Esta prévia substitui o esqueleto aberto por carcaças externas contínuas no tronco e nos membros, com placas sobrepostas, joelhos e cotovelos articulados, visor e reator frontal. As carcaças usam apenas as faces externas dos cuboides para reduzir o custo de renderização, mantendo o cockpit central livre. O modelo foi refinado com silhueta humanoide mais legível, pés e canelas em camadas, joelhos articulados, coxas, placas peitorais separadas, reator central, juntas expostas, manoplas, canhão com boca emissora, capacete com visor, lançadores de mísseis e mochila de energia.

A geometria conecta todos os componentes por faces (sem blocos apenas encostados pelas quinas) e adiciona núcleos de armadura para evitar o aspecto de barras ocas e peças finas. O teto interno é de 6.500 displays; a contagem e a conectividade são verificadas na compilação. A paleta é inteiramente composta por blocos vanilla: ardósia, pedra-negra, quartzo, basalto, cobre, ferro, vidro vermelho, redstone e lanternas do mar. Não são usadas texturas externas nem cubos gigantes com faces esticadas. A geometria tem limite interno de 1.800 displays para evitar que o detalhamento cresça sem controle.

## Montagem e desempenho
A montagem é distribuída em lotes de 48 blocos por tick. A tarefa de build executa um diagnóstico do modelo, confirma que os voxels formam um único conjunto conectado por faces e falha caso excedam o orçamento. As peças são criadas diretamente nas coordenadas finais e associadas por posição. Em caso de montagem incompleta, o log informa os índices ausentes e os displays recém-criados são removidos.

A compilação confirma que o código e as referências da API estão corretos; ela não substitui o teste visual dentro do Minecraft. O desempenho real depende da GPU, da distância de renderização, das demais entidades e dos efeitos ativos.

## Build
`gradle build --no-daemon`

Saída: `build/libs/`
