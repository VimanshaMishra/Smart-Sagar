#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
umask 077
if [ ! -f .env ]; then
    set -C
    {
        echo DB_PASSWORD="$(openssl rand -hex 24)"
        echo JWT_SECRET="$(openssl rand -hex 48)"
        echo ADMIN_EMAIL=admin@example.test
        echo ADMIN_PASSWORD="$(openssl rand -hex 20)"
    } > .env
fi
