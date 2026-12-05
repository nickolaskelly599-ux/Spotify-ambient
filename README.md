# Spotify Ambient — protótipo Android

Aplicativo Android nativo em Kotlin + Jetpack Compose.

## O que esta primeira versão contém
- Interface inicial do Spotify Ambient.
- Botão para ativar e pausar o estado da sincronização na interface.
- Prévia de cor.
- GitHub Actions para compilar um APK de depuração automaticamente.

## Importante
Esta versão ainda é somente um protótipo visual: **não conecta ao Spotify e não controla a lâmpada Aquário Haus**.

Próximas etapas:
1. Implementar autorização Spotify e leitura da reprodução atual.
2. Investigar como reproduzir a cor exata mostrada pelo Spotify na tela de letras — não assumir que seja simplesmente a cor dominante da capa.
3. Identificar o protocolo/controlador da lâmpada.
4. Implementar envio de cor e testar.
5. Fazer a sincronização funcionar em segundo plano, respeitando o botão de pausar/retomar.

## Baixar o APK
1. Abra a aba Actions deste repositório.
2. Entre na execução chamada Build Spotify Ambient APK.
3. Quando terminar com sucesso, abra a execução.
4. Na seção Artifacts, baixe spotify-ambient-debug-apk.
5. Extraia o ZIP e instale o APK no Android.

O APK de depuração é para testes. Nunca coloque senhas ou tokens do Spotify no código ou em arquivos públicos.
