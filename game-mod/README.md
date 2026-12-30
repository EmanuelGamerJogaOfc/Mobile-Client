# Mobile Client — mod dentro do Minecraft

Primeiro módulo de recursos dentro do jogo, separado do aplicativo launcher.

## Alvo inicial
- Minecraft Java 1.21.1
- Fabric Loader 0.16.x ou superior compatível
- Fabric API 0.116.17+1.21.1
- Java 21

## HUD implementado nesta etapa
- Nome Mobile Client no HUD.
- FPS.
- CPS aproximado (cliques esquerdo detectados por atualização do cliente).
- Coordenadas XYZ.
- Teclas WASD, espaço e shift pressionadas.
- Ping quando o jogador está conectado a um servidor.
- Tecla Right Shift para abrir o menu de configurações do HUD.
- Posição do HUD selecionável entre os quatro cantos da tela, salva em `config/mobileclient.properties`.
- Escala do HUD ajustável entre 75%, 100%, 125% e 150%, também salva na configuração.

O HUD é local: cada jogador que quiser vê-lo precisa instalar o mod. O menu permite ativar/desativar o HUD, FPS, CPS, coordenadas, teclas e ping, além de ajustar posição e escala; as escolhas são salvas em `config/mobileclient.properties`. O CPS é uma estimativa por polling e pode não registrar todos os cliques em situações de FPS baixo. A contagem usa tempo monotônico e é zerada quando a janela do jogo perde o foco, evitando que cliques feitos fora do Minecraft entrem na medição.

## Compilar

Na raiz do repositório:

```sh
./gradlew -p game-mod build
```

No Windows PowerShell:

```powershell
.\gradlew.bat -p game-mod build
```

O JAR remapeado é gerado em `game-mod/build/libs/`.

## Ainda não implementado
Cosméticos 3D, editor visual de HUD com arrastar e soltar, integração com servidor Nexus MC, logo/nick sincronizados para outros jogadores e suporte a Forge. Esses recursos exigem etapas adicionais e, para exibição compartilhada, suporte explícito do servidor.
