# Céu Agora — Previsão do Tempo para Android

**Céu Agora** (`br.com.ceuagora.app`) é um aplicativo Android nativo de previsão do tempo totalmente em português do Brasil, sem login, sem anúncios, sem servidor próprio e alimentado pela API gratuita do **Open-Meteo**.

## Visão geral

- **Identificador do pacote:** `br.com.ceuagora.app`
- **Idioma:** Português do Brasil (`pt-BR`)
- **Privacidade por padrão:** sem cadastro, sem rastreadores, sem chaves de API ou segredos embarcados e sem backend intermediário.
- **Fonte meteorológica:** [Open-Meteo Forecast API](https://open-meteo.com/) e [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api).
- **Arquitetura:** Kotlin + Jetpack Compose + Material 3 + MVVM + DataStore Preferences + `HttpURLConnection` nativo.

## Funcionalidades

1. **Condição atual completa:** temperatura em °C, sensação térmica, máxima/mínima do dia, descrição em português mapeada a partir dos códigos WMO e gradiente atmosférico dinâmico (dia/noite e condição climática).
2. **Métricas essenciais (grade 2×2):** probabilidade e volume de chuva (mm), umidade relativa (%), velocidade e direção cardinal do vento (km/h · N/NE/L/SE/S/SO/O/NO) e índice UV com classificação.
3. **Nascer e pôr do sol:** horários locais do dia atual.
4. **Previsão horária (próximas 24h):** carrossel horizontal com destaque para a hora atual, temperatura e chance de chuva.
5. **Previsão para 7 dias:** resumo diário com dia da semana em português, ícone climático, probabilidade de chuva e mínimas/máximas.
6. **Busca de cidades e favoritas:** pesquisa com *debounce* (400 ms) em português, sugestões rápidas de capitais brasileiras, gerenciamento de cidades salvas no dispositivo e opção de usar localização aproximada (`ACCESS_COARSE_LOCATION`) via `LocationManager` nativo.
7. **Cache local e modo offline:** TTL de 15 minutos em DataStore para economizar chamadas à API e exibição automática dos últimos dados salvos com aviso visual quando o aparelho estiver sem conexão.
8. **Temas Claro, Escuro e Sistema:** paletas **Manhã Clara** e **Noite Serena**, selecionáveis na tela *Sobre, tema e atribuições*.

## Privacidade

O app consulta diretamente o Open-Meteo por HTTPS. A pesquisa envia o texto digitado. A previsão envia as coordenadas da cidade ou, por opção do usuário, da última localização aproximada disponível. A seleção fica salva e pode ser reutilizada nas próximas consultas. O app exclui as preferências e o cache do backup do Android. Limpar os dados do aplicativo apaga os registros locais.

Na tela *Sobre, tema e atribuições* (com rolagem vertical garantida em telas pequenas), há um link clicável e acessível para a [Política de privacidade](https://politicasapp.lucasdeveloper.dev.br/ceu-agora/).

## Termos da API, atribuição e limites de monetização

- **Licença dos dados:** os dados meteorológicos e de geocodificação do Open-Meteo são licenciados sob **Creative Commons Atribuição 4.0 Internacional (CC BY 4.0)**.
- **Atribuição obrigatória no app:** exibida no rodapé da tela principal e detalhada na folha *Sobre, tema e atribuições*.
- **Restrição de monetização (uso não comercial):** o plano gratuito do Open-Meteo (até 10.000 requisições/dia, 5.000/hora e 600/minuto) é exclusivo para **uso não comercial**.
  - A versão `1.0.0` do **Céu Agora** é distribuída gratuitamente, **sem anúncios, sem compras no app e sem cobrança de download**.
  - Caso o projeto passe a ter qualquer forma de monetização comercial ou exceda a cota gratuita, será obrigatório contratar um plano comercial do Open-Meteo (ou migrar para outro provedor com licença comercial).

## Design editável no Figma

O arquivo [design/figma.js](design/figma.js) contém o design system completo (estilos de cor e texto, biblioteca de componentes com Auto Layout e todas as telas e estados: claro, escuro, busca, sobre, carregamento skeleton, offline e erro) pronto para execução no plugin **Scripter** do Figma:

- Corpo JS assíncrono em linha única, sem comentários de linha e sem chamadas externas.
- Valida precondições da Plugin API e carrega fontes (`Inter` com fallback para `Roboto`) antes de alterar o documento.
- Cria uma página separada (`Ceu Agora - Design System e UI (Android)`) sem modificar páginas existentes e retorna um resumo JSON curto.

## Requisitos de ambiente e compilação local

- **JDK:** 17
- **Android SDK:** Compile/Target SDK 37 (`minSdk 26`)
- **Android Gradle Plugin (AGP):** `9.2.1` (Kotlin nativo embutido)
- **Gradle:** `9.4.1`

### Comandos para validação local (integração local)

```bash
# Compilar APK de debug
./gradlew :app:assembleDebug

# Executar testes unitários JVM
./gradlew :app:testDebugUnitTest

# Executar testes instrumentados (com emulador ou dispositivo conectado)
./gradlew :app:connectedDebugAndroidTest
```


## Estrutura do repositório

```text
.
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/br/com/ceuagora/app/
│       │   │   ├── CeuAgoraApp.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/
│       │   │   │   ├── local/AppPreferences.kt
│       │   │   │   ├── location/DeviceLocationProvider.kt
│       │   │   │   ├── remote/{HttpClient,OpenMeteoApi,OpenMeteoParser}.kt
│       │   │   │   └── repository/WeatherRepository.kt
│       │   │   ├── domain/model/{WeatherModels,WmoCodeMapper}.kt
│       │   │   └── ui/
│       │   │       ├── WeatherViewModel.kt
│       │   │       ├── components/{WeatherCards,WeatherIcons}.kt
│       │   │       ├── screens/{AboutSheet,CitySearchSheet,WeatherScreen}.kt
│       │   │       ├── state/WeatherUiState.kt
│       │   │       └── theme/{Color,Theme,Type}.kt
│       │   └── res/
│       ├── test/java/br/com/ceuagora/app/
│       └── androidTest/java/br/com/ceuagora/app/
├── design/figma.js
├── docs/
│   ├── ARQUITETURA_E_PLANEJAMENTO.md
│   ├── PROPOSTA_COMMITS.md
│   └── RASCUNHO_PLAY_STORE.md
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Documentação complementar

- [docs/ARQUITETURA_E_PLANEJAMENTO.md](docs/ARQUITETURA_E_PLANEJAMENTO.md) — Planejamento do produto, decisões técnicas, termos da API, tokens de design e máquina de estados.
- [docs/PROPOSTA_COMMITS.md](docs/PROPOSTA_COMMITS.md) — Proposta de histórico de commits atômicos e detalhados.
- [docs/RASCUNHO_PLAY_STORE.md](docs/RASCUNHO_PLAY_STORE.md) — Textos, segurança dos dados, política de privacidade e checklist para rascunho no Google Play Console.

## Fontes e validação

A previsão usa [Open-Meteo](https://open-meteo.com/), com descrições WMO traduzidas, arredondamento de valores e formatação em português. A busca usa a base [GeoNames](https://www.geonames.org/). Consulte a [licença dos dados](https://creativecommons.org/licenses/by/4.0/), os [créditos](https://open-meteo.com/en/licence), os [termos do serviço](https://open-meteo.com/en/terms) e as [cotas](https://open-meteo.com/en/pricing). A licença dos dados não concede acesso comercial à API gratuita.

O Gradle Wrapper está incluído. Para reproduzir a validação, execute `./gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug`. A suíte local tem 16 testes. A compilação dos testes de interface não os executa. Para testá-los, use um emulador ou aparelho dedicado e o comando de testes conectados acima.

### Resultados de validação

- Os 16 testes unitários passaram. O Lint de depuração indicou 19 avisos e nenhum erro. Os avisos incluem versões de dependências e a ausência de ícone monocromático.
- O APK de depuração e o APK de testes instrumentados compilaram. Os dois testes instrumentados passaram em aparelho físico com Android 13. Com dados simulados, a suíte verifica a previsão offline, a rolagem até os créditos e o botão de nova tentativa. Com acesso à rede, a previsão de São Paulo foi carregada e a busca por Londrina retornou resultados. A tela Sobre ainda precisa de validação em telas pequenas.
- Para gerar o Android App Bundle localmente, execute `./gradlew :app:bundleRelease`. A compilação passou com R8. A configuração de assinatura de distribuição fica fora do projeto.
- A consulta de exemplo para Curitiba retornou dados atuais, horários e sete dias de previsão.
- A importação no Figma gerou dois quadros de referência, sete telas, cinco componentes e 19 elementos com interações. No quadro offline 08A de 360 × 800 px, os créditos terminam em 772 px, com 28 px livres e três links preservados após a correção do espaçamento. Para evitar duplicações, use um documento vazio ao importar.
