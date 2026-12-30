# Estado da versão desktop

O módulo `desktop` é atualmente uma fundação Java 17/Swing para configuração de teclas. Ele permite selecionar ações, capturar teclas, evitar conflitos e restaurar padrões. As preferências são guardadas no perfil local do sistema.

## Ainda não é um launcher Minecraft
Não há runtime de jogo integrado, renderização LWJGL/OpenGL, áudio, gerenciamento completo de bibliotecas/assets, autenticação Microsoft nem inicialização de instâncias Minecraft. O JAR gerado pelo CI serve para validar a interface de configuração, não para jogar.

## Próximas etapas técnicas
1. Definir a arquitetura do runtime desktop e as versões Java suportadas.
2. Separar o núcleo de contas e configurações das dependências Android.
3. Integrar bibliotecas gráficas e nativas para cada sistema operacional.
4. Implementar download/validação de versões, bibliotecas e assets.
5. Integrar autenticação segura e testar inicialização real em Windows e Linux.

Nenhuma etapa acima deve ser anunciada como concluída sem implementação e teste próprios.
