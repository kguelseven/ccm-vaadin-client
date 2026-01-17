# ---- Base image: minimal Debian ----
FROM debian:12-slim

# ---- Avoid interactive prompts ----
ENV DEBIAN_FRONTEND=noninteractive

# ---- System dependencies ----
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates \
    curl \
    git \
    gnupg \
    unzip \
    bash \
    openssh-client \
    && rm -rf /var/lib/apt/lists/*

# ---- Java 21 ----
# Java 21 (Eclipse Temurin)
RUN apt-get update && apt-get install -y --no-install-recommends \
    wget \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

RUN wget -O /tmp/jdk.tar.gz \
    https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.9+10/OpenJDK21U-jdk_aarch64_linux_hotspot_21.0.9_10.tar.gz \
    && mkdir -p /opt/java \
    && tar -xzf /tmp/jdk.tar.gz -C /opt/java --strip-components=1 \
    && rm /tmp/jdk.tar.gz

ENV JAVA_HOME=/opt/java
ENV PATH="$JAVA_HOME/bin:$PATH"

# ---- Maven ----
ARG MAVEN_VERSION=3.9.9
RUN curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz \
    | tar -xz -C /opt \
    && ln -s /opt/apache-maven-${MAVEN_VERSION} /opt/maven

ENV MAVEN_HOME=/opt/maven
ENV PATH="$MAVEN_HOME/bin:$PATH"

# ---- Node.js + npm (LTS) ----
ARG NODE_MAJOR=20
RUN curl -fsSL https://deb.nodesource.com/setup_${NODE_MAJOR}.x | bash - \
    && apt-get install -y --no-install-recommends nodejs \
    && rm -rf /var/lib/apt/lists/*

# ---- User ----
RUN useradd -m -s /bin/bash codex

# ---- Switch to user for user-level installs ----
USER codex
ENV HOME=/home/codex
ENV PATH="$HOME/.local/bin:$PATH"

# ---- Git basic config (required for commits) ----
RUN git config --global user.name "kguelseven" \
 && git config --global user.email "kguelseven@hey.com"

# install in /home/codex/.npm-global instead of /usr/lib/node_modules
ENV NPM_CONFIG_PREFIX=/home/codex/.npm-global
ENV PATH=/home/codex/.npm-global/bin:$PATH

# ---- Codex ----
RUN npm i -g @openai/codex@latest
ENV PATH="/home/codex/.local/bin:${PATH}"

# ---- Working directory ----
WORKDIR /workspace

# ---- Default shell ----
ENTRYPOINT ["codex"]
