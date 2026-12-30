# Matriz de compatibilidade — Mobile Client

| Componente | Estado verificado | Limite atual |
|---|---|---|
| Android launcher | CI compila APK debug | Ainda precisa de teste em aparelho; APK debug não é release final. |
| Mod Fabric | CI compila em Linux e Windows | Alvo inicial Minecraft Java 1.21.1, Java 21. |
| Desktop | Fontes Java compilam em Linux e Windows | Protótipo Swing; ainda não inicia Minecraft. |
| macOS | Não validado | Sem pacote ou teste específico. |
| iOS | Fora do escopo atual | Não planejado. |
| Forge | Não implementado | O mod inicial é Fabric. |
| Minecraft 1.8+ | Não suportado pelo mod atual | Não anunciar compatibilidade ampla até existir build e teste por versão. |

**Regra de divulgação:** só anunciar como compatível o que tiver build correspondente e teste funcional. CI verde significa compilação automatizada, não validação em dispositivo ou servidor real.
