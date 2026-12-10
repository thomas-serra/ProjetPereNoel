FROM jenkins/jenkins:lts

USER root

RUN apt-get update && apt-get install -y --no-install-recommends \
        curl \
        ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Installer Eclipse Temurin JDK 25 (x64 ou aarch64 selon la machine)
RUN ARCH="$(uname -m)" && \
    case "$ARCH" in \
        x86_64) JDK_ARCH="x64" ;; \
        aarch64|arm64) JDK_ARCH="aarch64" ;; \
        *) echo "Architecture non supportee: $ARCH" && exit 1 ;; \
    esac && \
    curl -fsSL "https://api.adoptium.net/v3/binary/latest/25/ga/linux/${JDK_ARCH}/jdk/hotspot/normal/eclipse" -o /tmp/jdk25.tar.gz && \
    mkdir -p /opt/java/jdk-25 && \
    tar -xzf /tmp/jdk25.tar.gz -C /opt/java/jdk-25 --strip-components=1 && \
    rm -f /tmp/jdk25.tar.gz

# Installer Apache Maven 3.9.11
ARG MAVEN_VERSION=3.9.11
RUN curl -fsSL "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz" -o /tmp/maven.tar.gz && \
    mkdir -p /opt/maven && \
    tar -xzf /tmp/maven.tar.gz -C /opt/maven --strip-components=1 && \
    rm -f /tmp/maven.tar.gz && \
    ln -sf /opt/maven/bin/mvn /usr/local/bin/mvn

# Autoriser le depot local monte en lecture seule dans /workspace-local
RUN git config --system --add safe.directory /workspace-local

# Copier la configuration JCasC hors du volume /var/jenkins_home
COPY jenkins.yaml /etc/jenkins/jenkins.yaml
RUN chown -R jenkins:jenkins /etc/jenkins

USER jenkins

ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false"
ENV CASC_JENKINS_CONFIG="/etc/jenkins/jenkins.yaml"

COPY --chown=jenkins:jenkins plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt
