# Entrega — Garagem Clássica & Premium

**Projeto:** Meu Negócio na Nuvem — simulação de publicação de site institucional  
**Aluno(a):** _[seu nome aqui]_  
**Repositório:** _[link do repositório]_  

---

## 1. Resumo do projeto

Site institucional de uma oficina, com área de gestão (catálogo de serviços e solicitações), executado **inteiramente local** com Docker Compose. Não há produção, nuvem, DNS público nem deploy automatizado — conforme o escopo do desafio.

Arquitetura: navegador → **Nginx** (única porta exposta, 80) → Angular estático em `/` e **proxy reverso** de `/api/...` para o **backend Quarkus (Java 21)** na rede interna → **H2 em arquivo** no volume Docker `oficina-dados`. O CI/CD (GitHub Actions) constrói as imagens a cada push/PR, sem publicar em registry e sem deploy.

## 2. Checklist dos itens obrigatórios

| Item obrigatório | Entregue? | Onde está |
|---|---|---|
| Diagrama da arquitetura | ✅ | `docs/arquitetura.md` + `docs/diagrama-arquitetura.svg` / `.png` |
| Dockerfile | ✅ | `frontend/Dockerfile` e `backend/Dockerfile` (multi-stage, usuário não-root no backend) |
| docker-compose.yml | ✅ | `docker-compose.yml` (backend sem porta publicada, volume nomeado `oficina-dados`) |
| Nginx configurado (proxy reverso) | ✅ | `frontend/nginx.conf` |
| CI/CD simulado | ✅ | `.github/workflows/build-imagens.yml` (push + PR → `docker compose build`) |
| Simulação de domínio | ✅ | `oficina.test` via `/etc/hosts` (instruções no `docs/arquitetura.md` e no README) |
| Print do site no navegador | ✅ | `docs/evidencias/` (prints de `localhost` e `oficina.test`) |

## 3. Como executar localmente

Pré-requisitos: Docker e Docker Compose v2. Porta 80 livre (ou defina `OFICINA_PORTA` no `.env`).

```bash
# 1. Gerar o .env (senha de demonstração admin123 + chave JWT aleatória)
# Linux/macOS:
sh scripts/preparar-ambiente.sh
# Windows (PowerShell):
powershell -ExecutionPolicy Bypass -File scripts/preparar-ambiente.ps1

# 2. Subir os containers
docker compose up --build

# 3. Abrir no navegador
#    http://localhost          (ou http://localhost:<OFICINA_PORTA>)
#    http://oficina.test       (requer alias no /etc/hosts, ver seção 6)



Área de gestão: menu "Gestão" → senha admin123 (se usou o script).
Popular o catálogo (opcional): com a aplicação no ar, rodar scripts\popular-catalogo.cmd (Windows) — cadastra os 5 serviços de scripts/catalogo-inicial.json.

4. Decisões principais (resumo dos ADRs)
O detalhamento completo está em docs/arquitetura.md. Resumo:

Servidor (ADR-001): Nginx como servidor estático e proxy reverso. Alternativa Apache foi descartada (Nginx tem proxy reverso como uso central e imagem mais enxuta, nginx:alpine). Único ponto de entrada (porta 80) mantém o backend fora de acesso direto.

Domínio (ADR-002): localhost (portátil) + alias oficina.test via /etc/hosts. .test é reservado para testes (RFC 6761) — não finge domínio registrado. Registro.br é citado apenas como provedor ilustrativo; não há compra nem DNS público.

CI/CD (ADR-003): GitHub Actions em push e pull_request, com permissions: contents: read, concurrency com cancelamento e timeout. Não publica imagens e não faz deploy — é CI automatizada; a entrega é manual (docker compose up --build).

Backend e persistência (ADR-004/005): monólito Quarkus organizado por funcionalidade; H2 em arquivo no volume oficina-dados. Troca de banco exigiria outro adaptador de repositório.

Segurança local: senha e chave JWT vêm do .env (ignorado pelo Git), gerado pelos scripts. O .env.example documenta as variáveis sem valores reais.

5. Evidências (prints)
Localizadas em docs/evidencias/:

Arquivo	O que mostra
01-site-localhost.png	Site acessado em http://localhost
02-site-oficina-test.png	Mesmo site acessado em http://oficina.test (alias funcionando)
03-gestao-catalogo.png	Área de gestão → Catálogo com os 5 serviços cadastrados
04-github-actions-verde.png	Workflow do GitHub Actions executado com sucesso
Se algum print ainda não existir, remova a linha correspondente da tabela antes de entregar.

6. Simulação de domínio oficina.test
O alias é local e manual — precisa ser configurado em cada máquina que for acessar. Instruções:

Sistema	Comando
Windows (PowerShell admin)	Add-Content -Path "$env:SystemRoot\System32\drivers\etc\hosts" -Value "127.0.0.1 oficina.test" e depois ipconfig /flushdns
macOS	echo "127.0.0.1 oficina.test" | sudo tee -a /etc/hosts e depois sudo dscacheutil -flushcache; sudo killall -HUP mDNSResponder
Linux	echo "127.0.0.1 oficina.test" | sudo tee -a /etc/hosts
Teste: ping oficina.test deve responder 127.0.0.1. Para desfazer, remova a linha do arquivo hosts.

7. Estrutura do repositório (arquivos relevantes para a avaliação)
text
.
├── ENTREGA.md                      ← este documento
├── README.md                       ← instruções de execução local
├── docker-compose.yml              ← orquestração (backend sem porta publicada)
├── .env.example                    ← template das variáveis (sem segredos)
├── .gitignore
├── docs/
│   ├── arquitetura.md              ← diagrama + decisões (ADRs)
│   ├── diagrama-arquitetura.svg
│   ├── diagrama-arquitetura.png
│   └── evidencias/                 ← prints
├── frontend/
│   ├── Dockerfile                  ← multi-stage (node → nginx)
│   ├── .dockerignore
│   ├── nginx.conf                  ← proxy reverso + SPA fallback + cache
│   └── ...
├── backend/
│   ├── Dockerfile                  ← multi-stage (maven → jre, não-root)
│   ├── .dockerignore
│   └── ...
├── scripts/
│   ├── preparar-ambiente.sh
│   ├── preparar-ambiente.ps1
│   ├── popular-catalogo.cmd
│   └── catalogo-inicial.json
└── .github/
    └── workflows/
        └── build-imagens.yml       ← CI: build das imagens em push/PR
8. Limitações assumidas (fora do escopo)
Sem produção, nuvem, servidor remoto ou DNS público.

Sem compra/registro de domínio (Registro.br citado apenas como ilustração).

Sem publicação de imagens em registry e sem deploy automatizado.

Sem TLS/HTTPS (ambiente local).

Banco H2 em arquivo — adequado à demonstração local, não a múltiplas instâncias.

Essas limitações são conscientes e alinhadas ao escopo do desafio ("simular a publicação"), não falhas de implementação.