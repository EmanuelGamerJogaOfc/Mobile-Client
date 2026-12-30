# Checklist de testes manuais

Use este roteiro antes de chamar qualquer build de estável. Marque cada item somente depois de testar no ambiente indicado.

## Android
- [ ] Instalar o APK em aparelho de teste e abrir sem falha.
- [ ] Confirmar nome, ícone e tela inicial Mobile Client.
- [ ] Abrir a tela de contas e testar os fluxos disponíveis sem compartilhar credenciais.
- [ ] Iniciar uma instância Minecraft compatível e entrar em mundo de teste.
- [ ] Fechar e reabrir o app para verificar persistência das preferências.

## Mod Fabric 1.21.1
- [ ] Iniciar com Fabric Loader e Fabric API compatíveis.
- [ ] Abrir o menu com Right Shift.
- [ ] Alternar cada item do HUD e confirmar que a alteração persiste após reiniciar.
- [ ] Testar os quatro cantos e os quatro níveis de escala.
- [ ] Verificar FPS, coordenadas e ping em mundo/servidor de teste.
- [ ] Confirmar que o CPS é exibido como aproximado.

## Desktop
- [ ] Abrir a janela em Windows e Linux.
- [ ] Remapear uma ação e confirmar persistência após reiniciar.
- [ ] Testar conflito de teclas, Escape e restauração dos padrões.
- [ ] Não classificar como launcher jogável até a integração do runtime Minecraft.
