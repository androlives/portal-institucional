#!/bin/sh
# Cria o .env local a partir do .env.example: senha demonstrativa e chave JWT aleatória por máquina.
set -eu
cd "$(dirname "$0")/.."
if [ -f .env ]; then
  echo ".env já existe; nada foi alterado."
  exit 0
fi
chave=$(head -c 32 /dev/urandom | base64 | tr '+/' '-_' | tr -d '=\n')
sed -e 's|<senha-administrativa-local>|admin123|' -e "s|<chave-base64url-gerada>|$chave|" .env.example > .env
echo ".env criado. Senha de demonstração do ambiente local: admin123 (troque em .env se quiser)."
