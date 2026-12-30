# Mobile Client Desktop — Windows, macOS e Linux

Este módulo é uma **prévia técnica** desktop. Usa Java 17 e Swing para abrir uma janela e permite visualizar, alterar e restaurar teclas, guardando as preferências no perfil do sistema operacional.

## Pacotes de prévia

O workflow Desktop CI gera, em sequência, um pacote por sistema:
- Windows: `Mobile-Client-Windows.zip` (aplicativo jpackage).
- macOS: `Mobile-Client-macOS.zip` (aplicativo .app).
- Linux: `Mobile-Client-Linux.tar.gz` (app image).

Os arquivos ficam nos artefatos da execução do GitHub Actions. São pacotes de **prévia do painel de configurações**, não um launcher Minecraft completo.

## Executar em modo de desenvolvimento

Com JDK 17 instalado:

```sh
./gradlew :desktop:run
```

No Windows PowerShell:

```powershell
.\gradlew.bat :desktop:run
```

## O que já existe

- Janela desktop Mobile Client.
- Remapeamento de teclas, bloqueio de teclas duplicadas e restauração dos padrões.
- Preferências guardadas localmente.
- Botão Discord que abre o convite no navegador.
- Empacotamento automatizado de prévia para Windows, macOS e Linux.

## O que falta antes de chamar de launcher

Esta etapa ainda **não inicia Minecraft**. Não inclui runtime de jogo, bibliotecas gráficas/nativas, download de versões/instâncias, gerenciamento completo de contas ou autenticação Microsoft desktop. Também não foi validada em computadores físicos dos três sistemas. Não distribuir esta etapa como launcher final.

Próxima etapa técnica: integrar o núcleo Java do launcher, resolver dependências Android do código compartilhado, adicionar autenticação Microsoft de desktop e testar a inicialização real do Minecraft.
