# Mobile Client — mod dentro do Minecraft

## Versão completa — alvo atual
- Minecraft Java **1.21.11** (primeiro alvo desta linha).
- Fabric Loader 0.18.1 ou compatível.
- Fabric API 0.141.7+1.21.11.
- Java 21.
- Fabric Loom 1.14.0.

O projeto será portado separadamente para cada versão posterior do Minecraft. A compatibilidade com 26.1 ou superior ainda não está incluída neste JAR: essa linha usa mudanças de mapeamento e exige recompilação/portagem.

## Recursos
- HUD com FPS, CPS aproximado, coordenadas, teclas e ping.
- Editor de posição do HUD com arrastar e soltar.
- Configurações persistentes.
- Seleção local de chapéu, item nas costas e acessório, renderizados no jogador local.

Os cosméticos atuais são acessórios visuais baseados em itens do jogo, não modelos 3D personalizados. Eles aparecem localmente; para outros jogadores verem, será necessário protocolo e suporte de servidor.

## Compilar
Na raiz do repositório:
```sh
./gradlew -p game-mod build
```
O JAR fica em `game-mod/build/libs/`.

## Versão Lite
A versão Lite será um módulo separado, sem renderizador de cosméticos e com HUD reduzido. O intervalo 1.8–1.21.10 exige builds específicos: versões antigas usam APIs/Java e carregadores diferentes. Não existe um único JAR Fabric compatível com toda essa faixa. A matriz de versões será adicionada e testada por grupos, sem anunciar compatibilidade antes da compilação.
