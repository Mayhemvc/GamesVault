# Games Vault

Aplicativo Android para montar um cofre pessoal de jogos e acompanhar as horas jogadas em cada um.
Feito em **Kotlin** com **Jetpack Compose** (sem layouts XML) para a disciplina de **Programação Mobile I**.

---

## Objetivo do aplicativo

1. **Meu Cofre:** lista os jogos guardados, com capa, gênero e horas jogadas.
2. **Explorar:** busca jogos pelo nome na API pública [RAWG](https://rawg.io/apidocs).
3. **Detalhe:** mostra sinopse, desenvolvedora, distribuidora, lançamento, gêneros e nota; permite adicionar o jogo ao cofre e aumentar ou diminuir as horas jogadas, com barra de progresso quando a duração do jogo é conhecida.

O cofre fica só na memória: ele começa vazio e é apagado quando o app é fechado.

---

## Pré-requisitos

* **Android Studio** atualizado (versão estável recente, compatível com o Android Gradle Plugin 9.4).
* **Android SDK 37** (o Android Studio oferece a instalação na primeira sincronização).
* **JDK 25 para o Gradle**: definido em `gradle/gradle-daemon-jvm.properties`; se não estiver instalado, o Gradle baixa automaticamente.
* Emulador ou celular com **Android 7.0 (API 24)** ou superior, com acesso à internet.
* Uma **chave da API RAWG** (gratuita, em https://rawg.io/apidocs).

---

## Como compilar e executar

1. **Clonar o repositório**
   ```bash
   git clone https://github.com/Mayhemvc/GamesVault.git
   ```
2. **Configurar a chave da API**
   * Coloque o arquivo `secrets.properties` recebido na **raiz do projeto** (mesma pasta do `settings.gradle.kts`), **ou**
   * copie `secrets.properties.example` para `secrets.properties` e troque o valor:
     ```properties
     RAWG_API_KEY=sua_chave_aqui
     ```
   * Esse arquivo está no `.gitignore` e nunca vai para o repositório.
3. **Abrir no Android Studio:** *File > Open...* e selecione a pasta raiz do projeto.
4. **Sincronizar o Gradle:** aguarde o *Gradle Sync* terminar (na primeira vez baixa as dependências, demorando bastante).
5. **Executar:** escolha um emulador ou celular e clique em **Run** (Shift + F10). Pode usar o próprio celular com o Wireless debugging

Sem o `secrets.properties`, o projeto ainda compila, mas a busca mostra a mensagem "Chave da API ausente".

---

## Arquitetura

```
MainActivity            -> única Activity; chama AppNavigation dentro do tema
navigation/             -> rotas (AppRoute) e pilha de telas com Navigation 3
ui/vault, explore, detail
    *Screen.kt          -> telas em Compose, sem estado próprio (recebem dados e funções)
    *ViewModel.kt       -> guardam o estado (StateFlow) e respondem as ações do usuário
ui/components/          -> peças reutilizáveis (capa, etiqueta, carregando, erro, vazio)
data/
    VaultRepository     -> cofre em memória, compartilhado entre as telas
    GamesRepository     -> busca na RAWG e converte os dados para os modelos do app
    remote/             -> interface Retrofit e classes @Serializable do JSON
model/                  -> modelos usados pelas telas (GameSummary, GameDetail, VaultGame)
```

* **Navigation 3:** a pilha de telas é uma lista de rotas (`rememberNavBackStack`); abrir tela = adicionar rota, voltar = remover a última.
* **ViewModel + StateFlow:** cada tela tem seu ViewModel; a tela lê o estado com `collectAsStateWithLifecycle()`.
* **Coroutines:** as chamadas à API são funções `suspend` executadas em `viewModelScope.launch`.
* **Estados da operação:** a busca tem os estados inicial, carregando, vazio, sucesso e erro (com botão "Tentar de novo"); o detalhe tem carregando, sucesso e erro.
* **Opcionais:** campos que a API pode não enviar são `String?`, `Int?` e `Double?`, e as telas mostram um texto padrão ou escondem o campo.
* **kotlinx.serialization:** converte o JSON da RAWG nas classes `@Serializable` de `data/remote`.

---

## Segurança da chave

* A chave fica em `secrets.properties` (fora do Git) e é lida pelo `app/build.gradle.kts`, que a coloca em `BuildConfig.RAWG_API_KEY`.
* O app não registra nada no Logcat: não há `Log`, `println` nem interceptor de log HTTP, porque a chave vai na URL das requisições.
* As mensagens de erro mostradas na tela são textos fixos e nunca incluem detalhes da requisição.

---

## Bibliotecas

* **Jetpack Compose + Material 3:** interface.
* **Navigation 3:** navegação entre as telas numa única Activity.
* **Lifecycle ViewModel:** estado das telas.
* **Retrofit + OkHttp:** requisições HTTP.
* **kotlinx.serialization:** leitura do JSON.
* **Coil 3:** carregamento das capas.
