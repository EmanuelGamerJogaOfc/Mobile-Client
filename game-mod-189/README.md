# Mobile Client Cape — Minecraft 1.8.9

Este módulo Forge adiciona uma capa PNG ao jogador local.

## Como usar

1. No Mobile Client, abra o editor de skin/capa e importe uma capa PNG de **64 × 32**.
2. Selecione a instância do Minecraft 1.8.9 no launcher.
3. Instale o arquivo JAR deste mod na pasta `mods` da instância.
4. Feche e abra o Minecraft 1.8.9 novamente.

O launcher copia a imagem para `mobileclient/cape.png` dentro da pasta de jogo da instância selecionada. O mod lê esse arquivo ao iniciar.

## Limitações

- Compatível somente com Minecraft **1.8.9 Forge**.
- A capa é renderizada somente no jogador local.
- Não envia a capa ao servidor e não a mostra para outros jogadores.
- Se a imagem for alterada com o jogo aberto, reinicie o Minecraft para carregar a nova capa.
- O catálogo de capas/itens cosméticos do launcher ainda não é convertido em modelos 3D pelo mod.
