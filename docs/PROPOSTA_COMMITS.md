# Proposta de Commits Detalhados

Sugestão de organização do histórico Git em commits atômicos seguindo **Conventional Commits** em português, facilitando revisão de código, auditoria e manutenção futura.

---

### Commit 1 — Base do projeto Android e configuração Gradle
**Título:** `chore(gradle): configurar projeto Android com AGP 9.2.1, Gradle 9.4.1 e SDK 37`

**Corpo:**
```text
Configura a estrutura base do aplicativo Céu Agora (br.com.ceuagora.app) com
Catálogo de Versões, Kotlin embutido do AGP 9.2.1, Jetpack Compose, Material 3,
DataStore Preferences, manifesto, ícone adaptativo vetorial e regras de backup/R8.
```

**Arquivos:**
- `.gitignore`
- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle.properties`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.properties`
- `app/build.gradle.kts`
- `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/**`

---

### Commit 2 — Modelos de domínio e mapeamento WMO em português
**Título:** `feat(domain): adicionar modelos meteorológicos e mapeamento WMO em português`

**Corpo:**
```text
Define modelos imutáveis de cidade, clima atual, previsão horária (24h),
previsão diária (7 dias), preferência de tema e sugestões de capitais brasileiras.
Implementa WmoCodeMapper com descrições em português, direção cardinal do vento
e classificação de índice UV.
```

**Arquivos:**
- `app/src/main/java/br/com/ceuagora/app/domain/model/WeatherModels.kt`
- `app/src/main/java/br/com/ceuagora/app/domain/model/WmoCodeMapper.kt`

---

### Commit 3 — Camada de dados Open-Meteo, cache offline e localização opcional
**Título:** `feat(data): integrar API gratuita Open-Meteo com cache local e localização opcional`

**Corpo:**
```text
Implementa cliente HTTP nativo com timeouts e User-Agent identificável,
parser JSON para Open-Meteo Forecast e Geocoding, persistência em DataStore
(cidade selecionada, favoritas, tema e cache com TTL de 15 minutos) e fallback
offline automático no WeatherRepository, além de provedor opcional de localização
aproximada via LocationManager.
```

**Arquivos:**
- `app/src/main/java/br/com/ceuagora/app/data/remote/HttpClient.kt`
- `app/src/main/java/br/com/ceuagora/app/data/remote/OpenMeteoParser.kt`
- `app/src/main/java/br/com/ceuagora/app/data/remote/OpenMeteoApi.kt`
- `app/src/main/java/br/com/ceuagora/app/data/local/AppPreferences.kt`
- `app/src/main/java/br/com/ceuagora/app/data/repository/WeatherRepository.kt`
- `app/src/main/java/br/com/ceuagora/app/data/location/DeviceLocationProvider.kt`

---

### Commit 4 — Interface Jetpack Compose, temas Claro/Escuro e ViewModel
**Título:** `feat(ui): implementar telas Compose, temas claro/escuro e atribuição Open-Meteo`

**Corpo:**
```text
Constrói a experiência completa do Céu Agora em Material 3:
- Paletas Manhã Clara e Noite Serena com gradientes atmosféricos dinâmicos.
- Tela principal com Hero climático, grade 2x2 de métricas, nascer/pôr do sol,
  previsão horária (24h), previsão de 7 dias, skeleton de carregamento, banner
  offline e estado de erro com recuperação.
- Folha de busca de cidades com debounce, favoritas e localização aproximada.
- Folha Sobre com seletor de tema, atribuição Open-Meteo (CC BY 4.0) e aviso
  de uso não comercial e privacidade.
```

**Arquivos:**
- `app/src/main/java/br/com/ceuagora/app/CeuAgoraApp.kt`
- `app/src/main/java/br/com/ceuagora/app/MainActivity.kt`
- `app/src/main/java/br/com/ceuagora/app/ui/**`

---

### Commit 5 — Testes unitários e testes instrumentados de UI
**Título:** `test: adicionar testes unitários de domínio, parser, cache e ViewModel e testes de UI`

**Corpo:**
```text
Adiciona cobertura automatizada para mapeamento WMO, parsing JSON do Open-Meteo,
regras de cache/fallback offline no repositório, transições de estado e busca
com debounce no ViewModel, além de testes Compose da tela principal.
```

**Arquivos:**
- `app/src/test/java/br/com/ceuagora/app/**`
- `app/src/androidTest/java/br/com/ceuagora/app/**`

---

### Commit 6 — Design editável no Figma via Scripter
**Título:** `design(figma): adicionar script Scripter editável com design system e telas`

**Corpo:**
```text
Entrega design/figma.js em corpo JS assíncrono de linha única sem chamadas
externas, validando precondições antes de criar uma nova página separada com
estilos locais, biblioteca de componentes Auto Layout e todas as telas e estados.
```

**Arquivos:**
- `design/figma.js`

---

### Commit 7 — Documentação pública, atribuição e rascunho da Google Play Store
**Título:** `docs: adicionar README público, arquitetura, proposta de commits e rascunho da loja`

**Corpo:**
```text
Documenta visão do produto, termos e limites não comerciais do Open-Meteo
(CC BY 4.0), arquitetura, instruções de compilação/testes locais, proposta de
commits, atribuição dos dados e dados completos para rascunho no Google Play Console.
```

**Arquivos:**
- `README.md`
- `docs/ARQUITETURA_E_PLANEJAMENTO.md`
- `docs/PROPOSTA_COMMITS.md`
- `docs/RASCUNHO_PLAY_STORE.md`
