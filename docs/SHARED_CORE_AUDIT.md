# Mobile Client — auditoria inicial de reaproveitamento para desktop

Data da auditoria: 2026-12-30

## Resultado da inspeção

A inspeção do repositório confirma que há 338 arquivos Java no projeto atual e que o código de autenticação/contas não é, no estado atual, um núcleo Java independente de Android.

Exemplos verificados:

- `authenticator/accounts/Account.java` importa `android.graphics.Bitmap`, `BitmapFactory` e `android.util.Log`; também grava cache de rosto da skin usando APIs Android.
- `authenticator/accounts/Accounts.java` usa `android.util.Log`, `Tools.DIR_ACCOUNT_NEW`, preferências e utilitários ligados à estrutura atual do launcher.
- `authenticator/AuthType.java` depende de `R.drawable` e das implementações de login do app Android.
- `MainMenuFragment.java` é um Fragment Android e depende de views, Activity Result API e recursos Android.

Isso significa que copiar essas classes diretamente para um aplicativo desktop não é uma solução válida. Primeiro é necessário separar modelos e regras de negócio das APIs Android, mantendo adaptadores diferentes para armazenamento, imagens, interface e abertura de arquivos.

## Separação recomendada

### Candidatos a núcleo compartilhado, após refatoração

- Modelos de dados de conta sem cache de imagem ou referências a recursos Android.
- Validação de nomes e formatos de perfil offline.
- Serialização versionada de perfis offline.
- Metadados de instâncias e versões Minecraft, se os tipos usados forem independentes de Android.
- Regras de configuração e mapeamento de teclas.

### Adaptadores específicos por plataforma

- Android: Activities, Fragments, Views, armazenamento scoped, JNI e controles touch.
- Desktop: janela e ciclo de vida desktop, teclado/mouse, diálogos de arquivo, caminhos do sistema e armazenamento seguro de credenciais.
- Minecraft: runtime Java desktop e componentes gráficos/nativos compatíveis com cada sistema.

## Próxima etapa técnica

Antes de criar um módulo desktop funcional, mapear as dependências de inicialização do jogo e os componentes nativos. O repositório usa módulos JNI e CMake voltados ao app Android; por isso, um build desktop exige uma estratégia de runtime e renderização própria. Não criar um executável que só mostre uma tela estática e chamá-lo de launcher.

## Estado da compilação Android

O workflow Android `52766747274`, no commit `92605c4cf7facf8ca53490106578cb033a02e1f2`, concluiu com sucesso. O workflow publicou artefatos de CI `app-debug` e `app-debug-noruntime`. Isso comprova a conclusão do workflow, mas não substitui testes de instalação e execução no aparelho físico.
