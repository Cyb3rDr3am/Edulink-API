#!/bin/bash
cd src/main/resources
if [ ! -d "$DIRECTORY" ]; then
    mkdir jwt
fi
cd jwt
openssl req -newkey rsa:2048 -new -nodes -keyout privateKey.pem -out csr.pem
openssl rsa -in privateKey.pem -pubout > publicKey.pem
# docker compose up -d postgresql