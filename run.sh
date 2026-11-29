docker build -f src/main/docker/Dockerfile.legacy-jar -t quarkus/edulink-api-legacy-jar .
docker compose up
docker compose down