# Mobile Client — plano técnico para desktop

Este documento registra a arquitetura e os critérios necessários para criar versões desktop reais. Ele não declara que Windows, Linux ou macOS já são suportados.

## Estado atual verificado

- O projeto principal atual é um aplicativo Android (app_mojo usa Android Gradle Plugin, Android SDK e NDK/CMake).
- O README descreve o MojoLauncher como launcher de Minecraft Java para Android.
- O projeto inclui bibliotecas JNI e componentes nativos orientados ao ambiente Android.
- Não há atualmente um módulo desktop Gradle nem workflows de compilação desktop.
- Portanto, o APK não pode ser convertido diretamente em executável Windows, Linux ou macOS.

## Objetivo de produto

Manter a identidade Mobile Client e compartilhar o máximo possível da lógica de launcher, mas implementar uma camada desktop adequada a cada sistema operacional.

### Plataformas e entregáveis

| Plataforma | Entregável pretendido | Estado |
| --- | --- | --- |
| Android | APK | Projeto existente; manter separado |
| Windows | Instalador ou pacote executável apropriado | Planejamento |
| Linux | Pacote desktop apropriado, formato a definir após escolher alvos de distribuição | Planejamento |
| macOS | Aplicativo/pacote para macOS | Planejamento; requer validação em Mac |
| iOS | Fora do escopo | Não planejado |

## Arquitetura proposta

1. Núcleo compartilhado: identificar e extrair, somente após análise de dependências, lógica Java independente de Android (modelos de instância, metadados, validações e preferências).
2. Camada desktop: criar um módulo separado para interface desktop e ciclo de vida da aplicação. Não importar classes Android para esse módulo.
3. Inicialização Minecraft: portar ou integrar um runtime Java desktop e os componentes gráficos/nativos necessários. Validar OpenGL, LWJGL, áudio, arquivos e processos em cada SO. A inicialização real do jogo é critério obrigatório; uma tela de demonstração não conta como launcher funcional.
4. Contas: implementar autenticação Microsoft usando o fluxo suportado e armazenamento seguro do sistema operacional. O perfil offline deve ser identificado claramente e funcionar apenas em servidores que aceitam jogadores não autenticados. Nunca copiar tokens de autenticação entre plataformas em texto simples.
5. Controles: criar tela Configurar teclas com captura de tecla por ação, prevenção de conflitos, salvar/restaurar padrões e suporte a teclas modificadoras. Usar atalhos apropriados em Windows/Linux e Command/Option no macOS, permitindo remapeamento.
6. Configurações e dados: definir um formato compartilhado versionado para preferências e metadados, sem assumir que caminhos Android funcionam no desktop.
7. Cosméticos e HUD: distinguir recursos puramente visuais do launcher daqueles que exigem mod, plugin ou suporte do servidor. Não prometer visibilidade universal em servidores sem integração.
8. Distribuição: criar workflows separados por plataforma, com artefatos identificados, checksums e instruções de instalação.

## Critérios de validação antes de qualquer lançamento

- Compilar em runner apropriado para o sistema operacional.
- Abrir e fechar o launcher sem falhas.
- Testar download/seleção de runtime e inicialização de uma instância Minecraft compatível.
- Testar login Microsoft sem registrar tokens nos logs.
- Testar perfil offline apenas em contexto compatível.
- Testar persistência de instâncias e preferências.
- Testar remapeamento de teclas, conflitos e restauração de padrões.
- Testar resolução, escala, teclado, mouse e áudio.
- Executar testes reais em Windows, Linux e macOS; a compilação cruzada isolada não comprova funcionamento.
- Publicar como prévia até a validação manual; não chamar de versão final antes dos critérios acima.

## Sequência de implementação

1. Inventariar dependências Android e identificar componentes Java puros reutilizáveis.
2. Escolher a estratégia de runtime desktop e licenças/redistribuição dos componentes.
3. Criar um protótipo técnico mínimo que inicialize Minecraft desktop, sem cosméticos adicionais.
4. Implementar a interface Mobile Client e o editor de teclas.
5. Integrar contas, instâncias e configurações compartilháveis.
6. Adicionar workflows e empacotamento por sistema.
7. Validar em máquinas reais e só então publicar os instaladores.

## Limitações conhecidas

O repositório atual não contém código desktop pronto. A escolha de framework, runtime e empacotador precisa ser feita após inventário dos módulos nativos e das licenças. Não se deve criar um executável vazio ou apenas uma cópia visual da tela Android e apresentá-lo como cliente funcional.