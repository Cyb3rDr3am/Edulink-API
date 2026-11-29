FROM ubuntu:22.04

RUN apt-get update && \
    apt-get install -y openjdk-17-jdk bash curl && \
    rm -rf /var/lib/apt/lists/*

RUN curl -Ls https://sh.jbang.dev | bash -s - trust add https://repo1.maven.org/maven2/io/quarkus/quarkus-cli/
RUN curl -Ls https://sh.jbang.dev | bash -s - app install --fresh --force quarkus@quarkusio

EXPOSE 8080


COPY . /opt/quarkus
COPY mvnw /opt/quarkus/mvnw

WORKDIR /opt/quarkus


CMD ["mvnw", "quarkus:dev"]
#CMD ["sleep", "100000000"]