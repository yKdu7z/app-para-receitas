# Caderno de Receitas

Aplicativo Android para guardar receitas caseiras e usá-las na hora de cozinhar.
O usuário mantém o próprio caderno no celular (criar, editar, favoritar, excluir),
marca os ingredientes conforme separa tudo antes do preparo e pode buscar ideias
novas na internet (API pública TheMealDB) para salvar no caderno e adaptar depois.

> **Avaliação final (Jetpack Compose): branch `main`.**
> A entrega parcial (Android Views com XML) está na tag `etapa-1`.

## Versões usadas no projeto

| Ferramenta | Versão |
|---|---|
| Android Studio | **2026.2.1** (build 262.9437.185) ou mais recente |
| JDK para o Gradle | **25**, escolhido/baixado automaticamente (ver abaixo) |
| Gradle (wrapper) | 9.8.0, baixado automaticamente pelo `gradlew` |
| Android Gradle Plugin | 9.4.1 |
| Kotlin | 2.3.20 |
| compileSdk / targetSdk / minSdk | 37 / 36 / 26 (Android 8.0) |

## Pré-requisitos

- **Android Studio 2026.2.1 ou mais recente**, com o Android SDK que ele instala por padrão.
- **Internet** na primeira abertura (para baixar Gradle, JDK, dependências e a plataforma Android 37, se faltar)
  e para usar a aba Descobrir. O caderno em si funciona offline.
- **Um emulador ou celular com Android 8.0 (API 26) ou superior.**
- **Nenhuma chave ou configuração local é obrigatória**: sem o arquivo `secrets.properties`,
  o app usa a chave pública de testes da TheMealDB (veja [Chave da API](#chave-da-api)).

O JDK não precisa ser instalado à parte: o arquivo `gradle/gradle-daemon-jvm.properties` faz o Gradle
usar o JDK 25 (o mesmo que acompanha o Android Studio) ou baixá-lo sozinho.

## Como compilar e executar (Android Studio)

1. Clone o repositório:
   ```
   git clone https://github.com/yKdu7z/app-para-receitas.git
   ```
2. No Android Studio, abra a pasta clonada em **File > Open** (abra a pasta `app-para-receitas`,
   não a subpasta `app`). Se aparecer o aviso *Trust project*, clique em **Trust Project**.
3. Aguarde o **Gradle Sync** terminar (barra de progresso no canto inferior direito).
   Na primeira vez ele pode levar alguns minutos.
   - Se o Android Studio oferecer **instalar a plataforma Android 37 (SDK Platform 37)** ou aceitar licenças,
     aceite: ela é necessária para compilar.
4. Escolha um dispositivo no seletor do topo (emulador ou celular conectado por USB com
   *Depuração USB* ativa) e clique em **Run ▶** (configuração `app`).
5. O app abre na tela **Meu caderno**, já com algumas receitas de exemplo.

### Se algo der errado

| Problema | Solução |
|---|---|
| Sync falha citando Java, JDK ou *Gradle JVM* | **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, em **Gradle JDK** escolha o JDK 25 (*jbr-25* / *Embedded JDK*), **OK**, depois **File > Sync Project with Gradle Files**. |
| Aviso *"Gradle sync needed"* ou *"synced with an older AGP"* | Clique em **Sync project** (ou **File > Sync Project with Gradle Files**) e rode de novo. |
| Falta a plataforma 37 | **Tools > SDK Manager > SDK Platforms**, marque **Android 37**, **Apply**. |
| Emulador muito lento ou *"System UI isn't responding"* / app fecha ao abrir | Use uma imagem **Google APIs** (sem Play Store) ou, em **Device Manager > Edit > Additional settings**, coloque **Graphics acceleration: Hardware** e **RAM: 4 GB**, e faça um **Cold boot**. Um celular físico também funciona. |

### Pela linha de comando (opcional)

Com o Android SDK instalado (variável `ANDROID_HOME` apontando para ele, ou o `local.properties`
que o Android Studio cria sozinho), na pasta do projeto:

```
gradlew.bat assembleDebug          # Windows (Linux/macOS: ./gradlew assembleDebug)
gradlew.bat installDebug           # instala no emulador/celular conectado
gradlew.bat testDebugUnitTest      # testes unitários
```

## Chave da API

A aba Descobrir usa a [TheMealDB](https://www.themealdb.com/api.php). A própria TheMealDB divulga a chave
pública de testes `1`, que é usada por padrão. **Por isso o projeto compila e roda sem nenhuma configuração.**

Para usar uma chave própria (opcional):

1. Copie `secrets.properties.example` para **`secrets.properties`**, na raiz do projeto.
2. Troque o valor de `MEALDB_API_KEY` pela sua chave.
3. Sincronize o Gradle e rode o app.

O `secrets.properties` está no `.gitignore` e nunca foi enviado ao repositório.
O valor é lido em `app/build.gradle.kts` e chega ao código como `BuildConfig.MEALDB_API_KEY`.
Se houver uma chave particular, ela é enviada ao professor separadamente, nunca pelo GitHub.

**Logs:** o app não grava logs próprios (não há chamadas a `Log`, `println` nem interceptador de log HTTP),
então a chave e os dados do usuário não aparecem no Logcat.

## Fluxo principal

1. **Meu caderno**: lista das receitas salvas, com filtros (todas, favoritas, salgados, doces, bebidas).
2. **Detalhe**: ingredientes com checklist, modo de preparo e dica; favoritar, compartilhar, editar e excluir.
3. **Nova receita / Editar**: formulário com validação (nome, categoria, tempo, rendimento, ingredientes, passos, dica, foto).
4. **Descobrir**: busca na TheMealDB com fotos.
5. **Detalhe da descoberta**: receita completa da internet, com o botão **Salvar no caderno**.

Tudo o que foi salvo continua lá depois de fechar o app (Room), assim como o tema escolhido (DataStore).

## Onde cada requisito da avaliação está

| Requisito | Onde |
|---|---|
| ≥ 3 telas conectadas, interface 100% Compose, sem layouts XML | 5 telas em `ui/caderno`, `ui/detalhe`, `ui/formulario` e `ui/descobrir`; não existe `res/layout` |
| `LazyColumn` / `LazyRow` | `CadernoTela.kt` (lista e filtros em `LazyRow`), `DetalheTela.kt`, `DetalheDescobertaTela.kt`; grade em `DescobrirTela.kt` |
| `ViewModel` gerenciando o estado | `CadernoViewModel`, `DetalheViewModel`, `FormularioViewModel`, `DescobrirViewModel`, `DetalheDescobertaViewModel`, `TemaViewModel`; cada um expõe `StateFlow` |
| Operação assíncrona com coroutines | Chamadas `suspend` do Retrofit à TheMealDB (`DescobrirViewModel`, `DetalheDescobertaViewModel`), Room com `Flow` e `suspend`, cópia da foto com `withContext(Dispatchers.IO)` |
| Feedback para cada estado | `ListaCaderno` (carregando, vazia, erro, conteúdo), `ResultadoBusca` (carregando, vazio, erro sem conexão/servidor com "tentar novamente", conteúdo), `DetalheUiState`, `DetalheDescobertaUiState`, botão salvando no formulário |
| Navigation 3 em uma única `Activity` | `MainActivity` é a única Activity; `ui/navegacao/Navegacao.kt` usa `NavDisplay`, `rememberNavBackStack`, `entryProvider` e rotas `NavKey` |
| Valores opcionais (`String?`, `Int?`) | `Receita.tempoPreparoMin: Int?`, `rendimento`, `dica`, `fotoUrl`, `idTheMealDb: String?`; campos nulos da API tratados em `MealDto` |
| `kotlinx.serialization` | JSON da API desserializado pelo Retrofit (`RespostaMealDb`), listas gravadas como JSON no Room (`Conversores` em `BancoDeDados.kt`), rotas `@Serializable` |
| Dados sensíveis fora do Git e do Logcat | `secrets.properties` no `.gitignore`; sem logs no app (seção [Chave da API](#chave-da-api)) |

## Arquitetura

MVVM com fluxo unidirecional de dados: a tela envia eventos ao `ViewModel`, que expõe um `StateFlow<UiState>`
observado com `collectAsStateWithLifecycle`. Os dados chegam pelos repositórios.

```
app/src/main/java/br/com/cadernodereceitas/
├── CadernoApp.kt / AppContainer.kt   # injeção de dependências manual
├── MainActivity.kt / TemaViewModel.kt # única Activity: tema e início da navegação
├── model/                             # modelos de domínio (data classes imutáveis)
├── data/
│   ├── ReceitaRepository.kt           # interface + implementação com Room
│   ├── DescobertaRepository.kt        # interface + implementação com a TheMealDB
│   ├── PreferenciasRepository.kt      # DataStore (tema, receitas iniciais)
│   ├── local/                         # Room: entidade, DAO, banco, conversores, receitas iniciais
│   └── remoto/                        # Retrofit: API e DTO -> modelo de domínio
└── ui/
    ├── navegacao/                     # Navigation 3: rotas, back stack, abas
    ├── tema/                          # cores (claro/escuro) e tipografia
    ├── componentes/                   # componentes reutilizáveis e estados (carregando, vazio, erro)
    ├── caderno/  detalhe/  formulario/  descobrir/   # telas + ViewModels
```

## Bibliotecas

| Biblioteca | Para que é usada |
|---|---|
| Jetpack Compose + Material 3 | Interface declarativa e componentes visuais. |
| Navigation 3 | Navegação entre telas com back stack controlado pelo app. |
| Lifecycle (ViewModel, runtime-compose, viewmodel-navigation3) | ViewModels por tela e coleta de fluxos respeitando o ciclo de vida. |
| Room (+ KSP) | Banco de dados local das receitas. |
| DataStore Preferences | Preferência de tema e controle das receitas iniciais. |
| Retrofit + OkHttp | Chamadas HTTP à TheMealDB. |
| kotlinx.serialization | Leitura do JSON da API e gravação de listas no Room. |
| Coil | Carregamento das fotos (internet e arquivos locais). |
| JUnit + kotlinx-coroutines-test | Testes de regras, mapeamento da API e ViewModel. |

## Versões anteriores

A Etapa 1 (Android Views com XML) está preservada na tag `etapa-1`: `git checkout etapa-1`.
