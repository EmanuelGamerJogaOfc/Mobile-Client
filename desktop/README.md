# Mobile Client Desktop — Windows e Linux

Este módulo é a primeira base desktop do Mobile Client. Ele usa Java 17 e Swing para abrir uma janela nativa e permite visualizar, alterar e restaurar teclas, guardando as preferências no perfil do sistema operacional.

## Executar em modo de desenvolvimento

Com JDK 17 instalado:

```sh
./gradlew :desktop:run
```

No Windows PowerShell:

```powershell
.\gradlew.bat :desktop:run
```

## Estado importante

Esta etapa ainda **não inicia Minecraft**. A janela e as configurações de teclado são uma fundação técnica, não uma versão jogável. O próximo trabalho é integrar um runtime Java desktop, bibliotecas gráficas/nativas compatíveis e o fluxo real de instâncias e autenticação. Não distribuir esta etapa como launcher final.
