# Arquitetura, Planejamento e Conformidade — Céu Agora

## 1. Decisões de Produto e Identidade

| Item | Decisão | Justificativa |
| --- | --- | --- |
| **Nome do app** | **Céu Agora** | Curto (9 caracteres), natural em português, legível sob o ícone do launcher e direto ao propósito. |
| **Identificador (`applicationId`)** | `br.com.ceuagora.app` | Domínio reverso limpo, voltado ao público brasileiro, sem marcas de terceiros. |
| **API de clima e busca** | **Open-Meteo** (Forecast + Geocoding) | 100% gratuita para uso não comercial, sem API key, sem login, HTTPS direto do app, suporte nativo a português na busca e dados meteorológicos completos. |
| **Backend / servidor próprio** | Nenhum | Reduz complexidade, elimina custos operacionais e maximiza a privacidade do usuário. |
| **Persistência local** | Jetpack DataStore (Preferences) | Armazena cidade atual, cidades salvas (até 10), preferência de tema e último JSON em cache. |
| **Localização** | `LocationManager` nativo (`ACCESS_COARSE_LOCATION`) | Opcional, sem dependência proprietária do Google Play Services, compatível com dispositivos Android padrão e AOSP. |

## 2. Análise de Termos, Atribuição e Limites de Monetização

### 2.1 Open-Meteo — Termos de Uso
- **Licença dos dados:** Creative Commons Atribuição 4.0 Internacional (**CC BY 4.0**), consolidando modelos abertos de serviços meteorológicos nacionais (ECMWF, NOAA, DWD, entre outros).
- **Obrigação de atribuição:** o aplicativo exibe créditos claros ao Open-Meteo (CC BY 4.0) tanto no rodapé da tela principal quanto na folha *Sobre, tema e atribuições*.
- **Limites da camada gratuita:** até 10.000 chamadas/dia (5.000/hora e 600/minuto) exclusivamente para **projetos não comerciais**.

### 2.2 Política de Monetização
- **Permitido na v1.0:** distribuição gratuita no Google Play ou repositórios open-source, **sem anúncios**, **sem compras no aplicativo (IAP)**, **sem assinaturas** e **sem cobrança de download**.
- **Proibido na camada gratuita:** inserir AdMob, anúncios de terceiros, paywall ou comercialização do aplicativo enquanto consumir o endpoint gratuito `api.open-meteo.com`.
- **Caminho de evolução comercial:** caso o app passe a monetizar no futuro, deverá migrar para o plano pago **Open-Meteo Commercial API** (recomendando-se um proxy/backend para proteger a chave comercial) ou outro provedor com licença comercial compatível.

### 2.3 Boas Práticas de Consumo de Cota
- Cache local por cidade com TTL de **15 minutos** (`WeatherRepository.DEFAULT_CACHE_TTL_MILLIS`).
- Busca de cidades com **debounce de 400 ms** e mínimo de 2 caracteres.
- Fallback automático para cache local em caso de perda de conexão (banner *Modo offline*).
- `User-Agent` identificável (`CeuAgoraAndroid/1.0`) e timeouts de 10 segundos.

## 3. Arquitetura do Aplicativo

```mermaid
flowchart TD
    UI["Jetpack Compose UI (WeatherScreen, CitySearchSheet, AboutSheet)"] --> VM["WeatherViewModel (StateFlow)"]
    VM --> REPO["WeatherRepository"]
    VM --> LOC["DeviceLocationProvider (LocationManager)"]
    REPO --> API["OpenMeteoApi + UrlConnectionHttpClient"]
    REPO --> PARSER["OpenMeteoParser (org.json + WmoCodeMapper)"]
    REPO --> STORE["DataStoreWeatherPreferences"]
```

### Princípios aplicados
- **Zero dependências desnecessárias:** sem Hilt, sem Retrofit/OkHttp, sem KSP/kapt e sem Google Play Services, garantindo compilação rápida no AGP `9.2.1` + Gradle `9.4.1` + JDK 17 e APK enxuto com R8.
- **Formatação segura de coordenadas:** uso explícito de `Locale.US` ao montar latitude e longitude na URL para evitar vírgula decimal em dispositivos `pt-BR`.
- **Testabilidade:** todas as dependências externas (`HttpClient`, `WeatherPreferencesStore`, `DeviceLocationProvider`, `clockMillis` e `CoroutineDispatcher`) são injetáveis por construtor.

## 4. Design System, Temas e Estados

### 4.1 Temas
- **Manhã Clara (Claro):** fundo `#F4F7FB`, superfícies `#FFFFFF`, variante `#EBF0F7`, primária `#155EEF`, texto `#101828`, texto secundário `#475467`.
- **Noite Serena (Escuro):** fundo `#0B1220`, superfícies `#121C2E`, variante `#1B2942`, primária `#84ADFF`, texto `#F2F4F7`, texto secundário `#98A2B3`.
- **Hero dinâmico:** gradiente adaptado ao tipo visual da condição (`CLEAR_DAY`, `CLEAR_NIGHT`, `PARTLY_CLOUDY_*`, `CLOUDY`, `FOG`, `RAIN`, `STORM`, `SNOW`).

### 4.2 Estados de Interface
1. **`Loading`:** layout *skeleton* espelhando a estrutura do Hero, métricas, 24h e 7 dias.
2. **`Success`:** previsão completa com indicador discreto de atualização (`isRefreshing`) e banner âmbar de *Modo offline* quando `isStaleOffline = true`.
3. **`Error`:** mensagens amigáveis em português específicas por tipo de falha (`UnknownHostException`, `SocketTimeoutException`, `IOException`, erro de leitura) com CTAs *Tentar novamente* e *Trocar cidade*.
4. **Busca de cidades:** estado inicial (cidades salvas + capitais sugeridas), buscando (spinner), resultados com estrela de favorito, vazio (*Nenhuma cidade encontrada*) e erro de rede.
5. **Sobre, tema e atribuições:** folha modal com rolagem vertical (`verticalScroll`) para telas pequenas, seletor de tema (Sistema/Claro/Escuro), créditos clicáveis (Open-Meteo, GeoNames, CC BY 4.0) e link acessível **Política de privacidade** (`https://politicasapp.lucasdeveloper.dev.br/ceu-agora/`) nos temas claro e escuro.
