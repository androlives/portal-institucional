# Arquitetura e decisões — Garagem Clássica & Premium

Projeto "Meu Negócio na Nuvem": simulação da publicação de um site institucional (oficina) com Docker, servidor web, domínio e CI/CD, **toda executada localmente**.

![Diagrama da arquitetura](diagrama-arquitetura.svg)

*(Arquivos: [`diagrama-arquitetura.svg`](diagrama-arquitetura.svg) e [`diagrama-arquitetura.png`](diagrama-arquitetura.png).)*

## Componentes e fluxo
1. O **navegador** acessa `http://localhost` (principal) ou `http://oficina.test`, alias que o arquivo *hosts* de cada máquina resolve para `127.0.0.1`.
2. O **Nginx** (container `frontend`, única porta exposta: 80) serve o **frontend Angular** compilado (site público, login discreto "Gestão" e área administrativa).
3. Chamadas `/api/...` passam pelo Nginx, em **proxy reverso**, ao **backend Quarkus (Java 21)** na rede interna do Compose. A porta 8080 do backend não é publicada.
4. O backend expõe a API do catálogo e das solicitações e autentica o administrador com **JWT** (HS256, grupo `ADMIN`); a leitura pública do catálogo e o envio de solicitações não exigem login.
5. Os dados ficam em **H2 embarcado em modo arquivo**, em um **volume Docker** (`oficina-dados`), e sobrevivem a reinicializações.
6. **GitHub Actions** constrói as imagens Docker a cada `push` e `pull request` e **não as publica**. O site roda localmente com `docker compose up --build`.

## Decisões e justificativas

### Servidor web: Nginx como servidor estático e proxy reverso (ADR-001)
- O Angular compila para arquivos estáticos; o Nginx os serve com pouca memória e configuração declarativa (`frontend/nginx.conf`), e o mesmo processo faz o proxy reverso da API. Um único ponto de entrada (porta 80) deixa o backend fora de acesso direto.
- Alternativa descartada: Apache também atenderia o desafio, mas Nginx tem proxy reverso e arquivos estáticos como uso central e uma imagem enxuta (`nginx:alpine`). Servir só arquivos não atenderia o desejo de incluir backend; microsserviços acrescentariam operação e comunicação distribuída sem necessidade.
- Custo: dois serviços e uma rede interna; as imagens precisam ser construídas antes da execução.

### Domínio simulado: localhost e alias `oficina.test` (ADR-002)
- `localhost` é o acesso portátil, sem configuração. `oficina.test` demonstra a resolução de nome por *hosts*; `.test` é reservado para testes (RFC 6761), então não usa nome de terceiros nem finge um domínio registrado.
- **Registro.br** é citado apenas como provedor ilustrativo para um domínio `.br` hipotético. Não há compra, registro, DNS público nem publicação.
- Custo: o alias precisa ser configurado manualmente em cada máquina e em cada sistema operacional (instruções no `README.md`).

### CI/CD: build de imagens no GitHub Actions, execução local manual (ADR-003)
- O workflow `.github/workflows/build-imagens.yml` roda em `push` e `pull request` e executa `docker compose build`: se uma mudança quebrar o build do frontend ou do backend, aparece na aba *Actions*. Permissão mínima (`contents: read`), cancelamento de execuções antigas e limite de tempo.
- **Não publica imagens** (sem login em registry) e **não faz deploy**: o projeto roda só na máquina local. É CI automatizada; a entrega continua manual, e o material não alega CD.
- Custo: o build remoto depende do repositório no GitHub; rodar o site localmente não depende dele.

### Backend e persistência (ADR-004, ADR-005)
- Monólito Quarkus organizado por funcionalidade (`acesso`, `catalogo.servicos`, `solicitacoes`) e, em cada uma, por `boundary`, `application`, `domain` e `repository`; regras de negócio não conhecem o H2.
- H2 em arquivo foi escolhido para demonstração local de uma instância; não é banco compartilhado para várias instâncias. Trocar de banco exige outro adaptador de repositório.
- A senha de demonstração (`admin123`) e a chave JWT vêm do `.env` local, ignorado pelo Git; a chave é gerada por máquina. A senha é conhecida e só serve para este ambiente local.

## Fora do escopo
Produção, nuvem, DNS público, compra de domínio, publicação de imagens em registry e deploy automatizado.

## Referências
- RFC 6761 (domínios de uso especial, `.test`): https://www.rfc-editor.org/rfc/rfc6761.html
- NIC.br / Registro.br: https://www.nic.br/perfil/
- Docker Compose, variáveis de ambiente: https://docs.docker.com/compose/how-tos/environment-variables/set-environment-variables/
