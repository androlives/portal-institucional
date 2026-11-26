# Evidência visual do site em execução local (PB-006 / AC-008)

Esta pasta guarda a **captura de tela do navegador** com o site funcionando localmente. A captura precisa ser feita por quem executa o projeto, na própria máquina.

## Como gerar
1. Suba o projeto: `docker compose up --build -d` (veja o `README.md`).
2. Se quiser o catálogo preenchido: `scripts\popular-catalogo.cmd`.
3. Abra o site no navegador em **http://localhost** (ou **http://oficina.test**, se configurou o hosts).
4. Tire a captura de tela **da janela inteira do navegador**.

## O que a captura deve mostrar (critério AC-008)
- A **barra de endereço legível** com `http://localhost` (ou `http://oficina.test`).
- A **página carregada**: topo com a marca, a seção "Serviços em destaque" com os cartões do catálogo.
- Sem dados pessoais reais.

## Onde salvar
Salve como `docs/evidencias/site-localhost.png` (se fizer também com o alias, `docs/evidencias/site-oficina-test.png`).
