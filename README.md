# Garagem Clássica & Premium — execução local

Site institucional (Angular) servido pelo Nginx, com backend Quarkus (Java 21) e H2 em arquivo, tudo em containers Docker. Não há publicação, domínio público nem conta em nuvem.

# Entrega — Garagem Clássica & Premium

**Projeto:** Meu Negócio na Nuvem — simulação de publicação de site institucional  
**Aluno(a):** Andre Rodrigues de Oliveira e Lucas Rodrigues da Silva Leite
**Repositório:** https://github.com/androlives/portal-institucional

## Pré-requisitos
Docker e Docker Compose v2 (`docker compose version`). A porta 80 do computador precisa estar livre (ou defina `OFICINA_PORTA` em `.env`).

## Passo a passo
1. Clone o repositório e entre na pasta.
2. Crie o `.env` local (senha de demonstração `admin123` e chave JWT aleatória por máquina):
   - Linux/macOS: `sh scripts/preparar-ambiente.sh`
   - Windows (PowerShell): `powershell -ExecutionPolicy Bypass -File scripts/preparar-ambiente.ps1`
3. Suba tudo: `docker compose up --build`
4. Abra **http://localhost** (ou `http://localhost:<OFICINA_PORTA>` se mudou a porta).
5. Área de gestão: menu "Gestão" → senha do `.env` (`admin123` se usou o script).

O catálogo começa vazio: cadastre serviços em Gestão → Catálogo. Os dados ficam no volume `oficina-dados` (sobrevivem a `docker compose down`; `docker compose down -v` apaga tudo).

## Popular o catálogo com os serviços do design
O catálogo começa vazio. Com a aplicação no ar, rode (cmd ou PowerShell, na raiz): `scripts\popular-catalogo.cmd`. O script entra como ADMIN (senha do `.env`) e cadastra os 5 serviços de `design/concept.html` a partir de `scripts\catalogo-inicial.json`, depois confere ordem e totais (R$ 890, 450, 390, 530 e 490). É idempotente (ignora serviços que já existem); `-Substituir` apaga e recria os de mesmo nome. Depois de mudar o frontend, rebuild: `docker compose up --build -d`.

## Simulação de domínio local
**Principal: `http://localhost`.** Funciona em qualquer máquina sem configurar nada (use `http://localhost:<OFICINA_PORTA>` se mudou a porta).

**Alias de demonstração: `http://oficina.test`.** Simula um domínio apontando para a oficina: o arquivo *hosts* da máquina faz `oficina.test` resolver para `127.0.0.1`, e o Nginx responde a esse nome. É uma configuração **local e manual: precisa ser feita em cada máquina** que for acessar o alias (o alias não existe fora dela).

| Sistema | Como adicionar `127.0.0.1 oficina.test` ao hosts |
|---|---|
| **Windows** | Abra o PowerShell **como administrador** e rode: `Add-Content -Path "$env:SystemRoot\System32\drivers\etc\hosts" -Value "127.0.0.1 oficina.test"`; depois `ipconfig /flushdns` |
| **macOS** | `echo "127.0.0.1 oficina.test" \| sudo tee -a /etc/hosts`; depois `sudo dscacheutil -flushcache; sudo killall -HUP mDNSResponder` |
| **Linux** | `echo "127.0.0.1 oficina.test" \| sudo tee -a /etc/hosts` |

Teste: abra http://oficina.test no navegador (ou `ping oficina.test` deve responder 127.0.0.1). Para desfazer, remova a linha do arquivo hosts.

**Provedor de domínio (ilustrativo).** Para um domínio `.br` de verdade, o provedor considerado seria o **Registro.br**. Neste projeto **não há compra, registro, DNS público nem publicação**: o domínio real é apenas citado como a escolha ilustrativa do desafio. O alias `.test` é reservado para testes (RFC 6761) e não é domínio do Registro.br.

## Como as chamadas fluem
Navegador → Nginx (porta 80) → arquivos do Angular em `/`; chamadas `/api/...` → backend Quarkus na rede interna (porta 8080 **não** é publicada no computador).

## CI/CD (simulado, sem produção)
- **CI automatizada (GitHub Actions):** a cada `push` e `pull request`, o workflow `.github/workflows/build-imagens.yml` constrói as imagens Docker do frontend e do backend (`docker compose build`). **Não publica as imagens em nenhum registry e não faz deploy.** O resultado aparece na aba *Actions* do repositório.
- **Execução local (manual):** `docker compose up --build`, descrita acima. O site roda na máquina de quem executa; não depende do GitHub Actions.
- **Deploy em produção:** não existe neste projeto (sem servidor, nuvem, DNS público nem entrega automática). O fluxo demonstra apenas *push → build das imagens*.

## Arquitetura, decisões e evidência
Diagrama e justificativas (servidor, domínio e CI/CD): [`docs/arquitetura.md`](docs/arquitetura.md). Captura do site em execução: [`docs/evidencias/`](docs/evidencias/LEIAME.md).

## Testes e build
- Backend: `cd backend && OFICINA_ADMIN_SENHA=teste OFICINA_JWT_CHAVE=$(head -c 32 /dev/urandom | base64 | tr '+/' '-_' | tr -d '=\n') mvn test`
- Frontend: `cd frontend && npm install && npm run build`

## Validação automatizada (Windows cmd ou PowerShell)
Na raiz do projeto, com o Docker em execução: `scripts\validar-sprint3.cmd` (ou `powershell -ExecutionPolicy Bypass -File scripts\validar-sprint3.ps1`). Roda os testes do backend, o build do Angular, sobe o Compose e faz um teste de ponta a ponta; o resumo fica em `validacao-sprint3-resultado.txt` e o log completo em `validacao-sprint3.log`. Use `-Parar` para derrubar os containers ao final.

## Solução de problemas
- Porta 80 ocupada: ponha `OFICINA_PORTA=8081` no `.env` e use http://localhost:8081.
- `backend` não sobe e fala em variável ausente: o `.env` não existe; rode o script do passo 2.
- Página abre mas a lista de serviços dá erro: o backend ainda está iniciando; aguarde alguns segundos e recarregue.
