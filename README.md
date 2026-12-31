# Dado do Amor — Um Ano de Nós

Um aplicativo Android romântico, **100% gratuito e offline**, feito como surpresa de 1 ano de casamento. Sem servidor, sem login, sem anúncios, sem assinatura e sem compras no aplicativo: **tudo fica salvo somente no celular**.

---

## O que o aplicativo faz

- **Dado mágico 3D dourado**: desenhado e animado em 3D real no próprio aparelho, com partículas de luz e corações flutuando suavemente.
- **Sons suaves e música romântica embutidos**: gerados localmente no aplicativo (estilo caixinha de música), sem precisar de internet ou arquivos externos pagos. Inclui botão para ligar e desligar a música no topo.
- **6 lados e 6 desafios na ordem**:
  1. **Pergunta da memória**: escolha a data em que vocês se conheceram.
  2. **A foto certa**: encontre a foto do casal no meio das outras imagens.
  3. **Complete a frase**: *"O que eu mais amo em você é..."* com opções engraçadas e a verdadeira.
  4. **Desafio fora do celular**: *"Me dê um abraço agora"* confirmado segurando o coração na tela até completar o brilho dourado.
  5. **A pista**: uma charada sobre um momento especial do casal (ignora acentos e maiúsculas).
  6. **O dado abre**: os 6 lados acendem em dourado, o dado treme, racha e explode em luz e corações!
- **Errar nunca pune**: quando ela erra, o dado mostra uma dica carinhosa para tentar de novo sem perder progresso.
- **Revelação final**: a foto do casal aparece grande em moldura dourada e a declaração é exibida **palavra por palavra**, com botões para rever a revelação ou jogar de novo.
- **Progresso salvo localmente**: se ela fechar o app no meio, ao abrir de novo continua exatamente do lado em que parou, com os lados já acesos.

---

## Como preencher a surpresa dentro do aplicativo

Antes de entregar o celular para a sua esposa, você pode personalizar tudo **direto dentro do app**:

1. Abra o aplicativo.
2. Toque no **ícone discreto no canto superior direito** (ou toque **5 vezes seguidas** no texto *"UM ANO DE NÓS"* na tela inicial).
3. Na **Área de Personalização**, você pode preencher e salvar:
   - **Nome dela** (o app passa a chamá-la pelo nome).
   - **Foto do casal** escolhida direto da galeria (usada no Lado 2 e na Revelação Final).
   - **Declaração final** personalizada.
   - **Lado 1**: pergunta, data verdadeira, 3 datas falsas, dica e frase de acerto.
   - **Lado 2**: instrução, dica, frase de acerto e pista do próximo lado.
   - **Lado 3**: início da frase, resposta verdadeira, 3 opções engraçadas e frase de acerto.
   - **Lado 4**: pedido do abraço e frase de acerto.
   - **Lado 5**: charada, resposta esperada, dica extra e frase de acerto.
4. Toque em **"Salvar personalização"**.
5. Se você tiver testado o jogo antes de entregar, toque em **"Reiniciar jogo (manter preenchimento)"** para voltar ao início mantendo tudo pronto.
6. Existe também o botão **"Apagar tudo e restaurar padrão"** com tela de confirmação.

> **Privacidade:** usa o seletor oficial de fotos do Android (sem pedir permissão ampla de armazenamento). Nenhuma foto ou resposta sai do aparelho.

---

## Como baixar do GitHub e compilar no Termux (sem pagar nada)

### 1. Pré-requisitos no celular
- Android 8 ou superior com cerca de 4 GB livres.
- **Termux** instalado pelo **F-Droid** (gratuito e atualizado — evite a versão antiga da Play Store).

### 2. Instalar Java 17, Git e ferramentas básicas no Termux
```bash
pkg update && pkg upgrade -y
pkg install -y git openjdk-17 wget unzip aapt2
```

### 3. Configurar o Android SDK gratuito de linha de comando
```bash
mkdir -p $HOME/android-sdk/cmdline-tools
cd $HOME/android-sdk/cmdline-tools
wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O tools.zip
unzip tools.zip
mv cmdline-tools latest
rm tools.zip

export ANDROID_HOME=$HOME/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools

yes | sdkmanager --licenses
sdkmanager "platforms;android-36" "build-tools;36.0.0"
```

*(Dica: salve `export ANDROID_HOME=$HOME/android-sdk` no seu `~/.bashrc` para não precisar repetir.)*

### 4. Baixar o projeto do GitHub
```bash
cd $HOME
git clone https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git dado-do-amor
cd dado-do-amor
```

### 5. Compilar o APK gratuito
Como o app **não usa servidor nem chaves pagas**, basta rodar:
```bash
chmod +x gradlew
./gradlew :app:assembleDebug --no-daemon
```
Ao terminar, o APK estará em:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### 6. Instalar e testar no celular
Copie o APK para a pasta Downloads e toque nele para instalar:
```bash
termux-setup-storage
cp app/build/outputs/apk/debug/app-debug.apk ~/storage/downloads/DadoDoAmor.apk
```

> **Observação para compilação fora do AI Studio:** no `app/build.gradle.kts`, caso você use uma versão mais antiga de `compileSdk` no Termux (ex.: `36`), basta ajustar `compileSdk` e `targetSdk` para a plataforma instalada no seu `sdkmanager`, e se quiser assinar com a debug keystore padrão do Android, remova o bloco `signingConfigs` customizado.

---

## Como testar sem pagar nada

1. Instale o `DadoDoAmor.apk` no celular.
2. Abra o app e verifique:
   - O **dado 3D dourado** girando e tocando música suave.
   - O botão de **ligar/desligar música** no canto superior esquerdo.
   - A **Área de Personalização** no ícone discreto do canto superior direito (ou 5 toques em *"UM ANO DE NÓS"*).
   - Escolha uma foto do casal, personalize o nome e a declaração, salve e reinicie o jogo.
   - Jogue do **Lado 1 ao Lado 6**, testando um erro proposital em cada desafio para conferir a dica carinhosa.
   - Feche o app no meio (ex.: no Lado 3) e abra novamente para confirmar que continua de onde parou com os lados acesos.
   - No **Lado 6**, toque para abrir o dado e veja a explosão com foto grande e declaração palavra por palavra!
3. Teste também no terminal (opcional):
```bash
./gradlew :app:testDebugUnitTest --no-daemon
```

Feliz 1 ano de casamento!
