FROM jenkins/jenkins:lts-jdk21
USER root

RUN apt-get update && apt-get install -y --no-install-recommends maven && rm -rf /var/lib/apt/lists/*

# Node 18 (même version que frontend/Dockerfile)
COPY --from=node:18-bookworm-slim /usr/local/bin/node /usr/local/bin/node
COPY --from=node:18-bookworm-slim /usr/local/lib/node_modules /usr/local/lib/node_modules
RUN ln -s /usr/local/lib/node_modules/npm/bin/npm-cli.js /usr/local/bin/npm

# Client Docker + Compose + Buildx
COPY --from=docker:cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:cli /usr/local/libexec/docker/cli-plugins/ /usr/local/lib/docker/cli-plugins/

RUN jenkins-plugin-cli --plugins workflow-aggregator git github-branch-source pipeline-stage-view credentials-binding junit timestamper sonar

# root : accès au socket Docker (environnement local uniquement)
