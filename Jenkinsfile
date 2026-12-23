// CI/CD IndustryGuard (monorepo microservices)
def SERVICES = [
    'spring-cloud/gateway-service',
    'microservices/equipment-service',
    'microservices/user-service',
    'microservices/telemetry-service',
    'microservices/anomaly-service',
    'microservices/ai-inference-service'   // Python
]
def changed = []   // dossiers modifiés depuis le dernier build réussi

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 45, unit: 'MINUTES')
    }
    parameters {
        booleanParam(name: 'BUILD_ALL', defaultValue: false, description: 'Tout reconstruire')
        booleanParam(name: 'RUN_SONAR', defaultValue: false, description: 'Analyse SonarQube')
    }
    environment {
        COMPOSE = 'docker compose -f docker/docker-compose-infra.yml -f docker/docker-compose-base.yml'
        // Testcontainers lancé depuis Jenkins (lui-même dans Docker Desktop)
        TESTCONTAINERS_HOST_OVERRIDE = 'host.docker.internal'
    }

    stages {
        stage('Détection des changements') {
            steps {
                script {
                    def base = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT
                    changed = (SERVICES + ['frontend']).findAll { dir ->
                        params.BUILD_ALL || !base ||
                        sh(returnStatus: true, script: "git diff --quiet ${base} HEAD -- ${dir} Jenkinsfile docker") != 0
                    }
                    echo "A construire : ${changed ?: 'rien'}"
                }
            }
        }

        stage('CI - Build et tests en parallèle') {
            steps {
                withCredentials([file(credentialsId: 'industryguard-env', variable: 'ENV_FILE')]) {
                    script {
                        // 2 builds à la fois, pour ne pas saturer la RAM
                        for (lot in changed.collate(2)) {
                            parallel lot.collectEntries { dir ->
                                def name = dir.tokenize('/').last()
                                [(name): {
                                    stage(name) {
                                        if (dir == 'frontend') {
                                            sh 'cd frontend && npm install --legacy-peer-deps && npm run build -- --configuration production'
                                        } else if (name == 'ai-inference-service') {
                                            // Python : image Docker, puis pytest dans un conteneur temporaire
                                            withEnv(["SVC_DIR=${dir}"]) {
                                                sh '''
                                                    docker build -t industryguard-ai-ci "$SVC_DIR"
                                                    cid=$(docker create --user root -e MODELS_DIR=/models industryguard-ai-ci \
                                                        sh -c "pip install -q pytest httpx && python -m pytest -q tests")
                                                    trap 'docker rm -f "$cid"' EXIT
                                                    docker cp "$SVC_DIR/tests" "$cid:/app/tests"
                                                    docker cp "$SVC_DIR/models/." "$cid:/models"
                                                    docker start -a "$cid"
                                                '''
                                            }
                                        } else {
                                            def db = name.replace('-service', '_db')
                                            withEnv(["SVC_DIR=${dir}", "SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/${db}"]) {
                                                sh '''
                                                    set +x
                                                    export SPRING_DATASOURCE_USERNAME="$(grep '^POSTGRES_USER=' "$ENV_FILE" | cut -d= -f2- | tr -d '\\r"')"
                                                    export SPRING_DATASOURCE_PASSWORD="$(grep '^POSTGRES_PASSWORD=' "$ENV_FILE" | cut -d= -f2- | tr -d '\\r"')"
                                                    mvn -B -ntp -f "$SVC_DIR/pom.xml" clean verify
                                                '''
                                            }
                                        }
                                    }
                                }]
                            }
                        }
                    }
                }
            }
            post {
                always { junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml' }
            }
        }

        stage('Qualité - SonarQube') {
            when { expression { params.RUN_SONAR } }
            steps {
                script {
                    for (dir in changed.findAll { it != 'frontend' && !it.endsWith('ai-inference-service') }) {
                        def name = dir.tokenize('/').last()
                        withSonarQubeEnv('sonarqube') {
                            sh "mvn -B -ntp -f ${dir}/pom.xml verify -DskipTests org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=industryguard-${name}"
                        }
                        timeout(time: 5, unit: 'MINUTES') {
                            waitForQualityGate abortPipeline: true
                        }
                    }
                }
            }
        }

        stage('CD - Images et déploiement') {
            when {
                allOf {
                    branch 'main'
                    expression { !changed.isEmpty() }
                }
            }
            steps {
                withCredentials([file(credentialsId: 'industryguard-env', variable: 'ENV_FILE')]) {
                    sh 'cp "$ENV_FILE" docker/.env && chmod 600 docker/.env'
                    script {
                        def declared = sh(returnStdout: true, script: "${env.COMPOSE} config --services").trim().split('\n') as List
                        // nom du dossier, ou sans le suffixe "-service" (ex. gateway)
                        def targets = changed.collect { dir ->
                            def name = dir.tokenize('/').last()
                            def match = [name, name.replace('-service', '')].find { declared.contains(it) }
                            if (!match) echo "ATTENTION : ${name} absent du docker-compose, non déployé"
                            match
                        }.findAll { it }

                        if (targets) {
                            def list = targets.join(' ')
                            sh "${env.COMPOSE} build ${list}"
                            sh "${env.COMPOSE} up -d --no-deps ${list}"
                            sleep 45
                            def running = sh(returnStdout: true, script: "${env.COMPOSE} ps --status running --services").trim().split('\n') as List
                            def down = targets.findAll { !running.contains(it) }
                            if (down) {
                                sh "${env.COMPOSE} logs --tail=80 ${down.join(' ')}"
                                error "Services arrêtés : ${down}"
                            }
                        }
                    }
                }
            }
        }
    }

    post {
        always  { sh 'rm -f docker/.env' }
        success { echo 'Pipeline terminé avec succès' }
        failure { echo 'Pipeline en échec : consulter Console Output' }
    }
}