# Dados Sugeridos para Rascunho na Google Play Store — Céu Agora

> **Importante:** este documento é apenas um rascunho de preparação. Nenhuma conta foi acessada e nenhuma publicação foi realizada. Antes de publicar, valide termos vigentes da Google Play e do Open-Meteo.

---

## 1. Ficha da Loja Principal (`pt-BR`)

- **Nome do app (máx. 30 caracteres):** `Céu Agora: Previsão do Tempo`
- **Descrição curta (máx. 80 caracteres):** `Previsão do tempo simples em português, sem login, sem anúncios e com 7 dias.`
- **Categoria:** Clima (`Weather`)
- **Tags sugeridas:** Previsão do tempo, Clima, Meteorologia, Temperatura, Chuva
- **Preço e distribuição:** **Gratuito**, sem anúncios e sem compras no app *(obrigatório enquanto utilizar a camada gratuita não comercial do Open-Meteo)*.

### Descrição completa (máx. 4.000 caracteres)
```text
Acompanhe o tempo na sua cidade de forma clara, rápida e sem distrações.

O Céu Agora foi criado para oferecer a previsão do tempo em português do Brasil sem exigir cadastro, sem anúncios e sem rastreadores.

O que você encontra no Céu Agora:
• Condição atual em destaque: temperatura, sensação térmica, máxima e mínima do dia e descrição clara do tempo.
• Métricas essenciais em um só olhar: probabilidade e volume de chuva, umidade relativa do ar, velocidade e direção do vento e índice UV.
• Nascer e pôr do sol no horário local da cidade escolhida.
• Previsão hora a hora para as próximas 24 horas.
• Previsão estendida para os próximos 7 dias.
• Busca rápida de cidades no Brasil e no mundo, com lista de cidades salvas no próprio aparelho.
• Opção de usar sua localização aproximada apenas quando você solicitar.
• Modo offline inteligente: se você ficar sem internet, o app exibe a última previsão salva com o horário da atualização.
• Temas Claro, Escuro ou automático conforme o sistema.

Transparência e privacidade:
• Sem conta e sem login. A busca envia o texto digitado ao Open-Meteo. A previsão envia as coordenadas da cidade ou da localização aproximada escolhida.
• Sem anúncios e sem rastreadores.
• Suas cidades salvas e preferências ficam armazenadas apenas no seu dispositivo.

Fonte de dados:
Dados meteorológicos e de geocodificação fornecidos por Open-Meteo.com sob licença Creative Commons Atribuição 4.0 Internacional (CC BY 4.0), em projeto gratuito e não comercial.
```

---

## 2. Notas da Versão (`v1.0.0`)

```text
Primeira versão do Céu Agora:
• Previsão atual, horária (24h) e para 7 dias em português.
• Busca de cidades, favoritos locais e localização aproximada opcional.
• Cache local com modo offline e temas Claro, Escuro e Sistema.
• Sem login, sem anúncios e com atribuição transparente ao Open-Meteo (CC BY 4.0).
```

---

## 3. Questionário de Segurança dos Dados (Data Safety) — Sugestão

- **Revisão obrigatória pelo titular.** Avaliar o envio de consultas, coordenadas e endereço IP ao provedor, inclusive a reutilização da última seleção. Conferir a política de retenção do provedor antes de preencher a seção Segurança dos dados.
- **O app exige criação de conta/login?** **Não.**
- **Localização aproximada (`ACCESS_COARSE_LOCATION`):**
  - *Opcional* (o usuário pode usar o app normalmente apenas buscando cidades).
  - Quando autorizada pelo usuário, as coordenadas aproximadas são enviadas apenas em trânsito (HTTPS) para `api.open-meteo.com` para consultar a previsão do tempo e **não são armazenadas em servidor próprio nem compartilhadas com anunciantes**.
- **Criptografia em trânsito:** Sim (todas as requisições utilizam HTTPS; `android:usesCleartextTraffic="false"`).
- **Exclusão de dados:** não há conta nem servidor próprio e limpar os dados do aplicativo no Android remove todas as preferências locais.

---

## 4. Minuta de Política de Privacidade (para hospedar em página pública)

```text
Política de Privacidade — Céu Agora

O aplicativo Céu Agora (br.com.ceuagora.app) não exige cadastro, não exibe anúncios e não utiliza SDKs de
rastreamento ou análise de terceiros.

1. Dados armazenados localmente
A cidade selecionada, a lista de cidades salvas, a preferência de tema e o cache
da última previsão meteorológica ficam armazenados exclusivamente no dispositivo
do usuário.

2. Localização aproximada (opcional)
Caso o usuário toque em "Usar minha localização aproximada" e conceda permissão
no Android, o aplicativo lê a localização aproximada do aparelho apenas para
consultar a previsão do tempo correspondente.

3. Serviços de terceiros
Para obter previsões meteorológicas e buscar nomes de cidades, o aplicativo envia
consultas diretas via HTTPS para a API pública do Open-Meteo (open-meteo.com),
contendo coordenadas geográficas ou o termo de busca digitado. A seleção pode ser usada em novas consultas até a troca de cidade. O provedor também recebe o IP de conexão. Nenhum servidor
intermediário do desenvolvedor recebe esses dados.

4. Contato
[Inserir e-mail público de suporte do responsável antes da publicação]
```

---

## 5. Checklist de Ativos Gráficos e Conformidade

- [ ] **Ícone de alta resolução:** `512 × 512 px` PNG 32 bits (gerar a partir do ícone adaptativo vetorial em `app/src/main/res/drawable/ic_launcher_*.xml`).
- [ ] **Gráfico de recursos (Feature Graphic):** `1024 × 500 px` PNG/JPEG (exportável a partir do design em `design/figma.js`).
- [ ] **Capturas de tela (mínimo 2, recomendado 5):**
  1. Tela principal (Tema Claro · Ensolarado)
  2. Tela principal (Tema Escuro · Noite Serena)
  3. Previsão horária (24h) e 7 dias
  4. Busca de cidades e favoritas
  5. Modo offline / Sobre e atribuição Open-Meteo
- [ ] **Classificação indicativa:** Livre (conteúdo estritamente informativo/meteorológico).
- [ ] **Conformidade Open-Meteo:** confirmar app marcado como **Gratuito**, **Não contém anúncios** e **Sem compras no app**.
- [ ] **E-mail de suporte:** preencher no Play Console antes de enviar para revisão.
- [x] **URL da Política de Privacidade:** `https://politicasapp.lucasdeveloper.dev.br/ceu-agora/` (vinculada na seção Privacidade da tela Sobre do app).
