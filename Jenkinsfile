pipeline {
    agent none

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
        buildDiscarder(logRotator(numToKeepStr: '5'))
    }

    stages {
        stage('Backend: build and test') {
            agent {
                label 'jenkins-docker-agent-gradle:1.0'
            }

            steps {
                deleteDir()
                checkout scm

                dir('backend') {
                    sh './gradlew clean build'
                }

                sh '''
                    set -eu

                    mkdir -p ci-artifacts/backend

                    jar_path=
                    for candidate in backend/build/libs/*.jar; do
                        case "$candidate" in
                            *-plain.jar) continue ;;
                        esac

                        if [ -n "$jar_path" ]; then
                            echo "Multiple executable backend JARs found" >&2
                            exit 1
                        fi

                        jar_path=$candidate
                    done

                    if [ -z "$jar_path" ] || [ ! -f "$jar_path" ]; then
                        echo "No executable backend JAR found" >&2
                        exit 1
                    fi

                    cp "$jar_path" ci-artifacts/backend/backend.jar
                '''

                stash(
                    name: 'backend-deployment-artifact',
                    includes: 'ci-artifacts/backend/backend.jar'
                )
            }

            post {
                always {
                    junit(
                        testResults: 'backend/build/test-results/test/*.xml',
                        allowEmptyResults: true
                    )
                }
                success {
                    archiveArtifacts(
                        artifacts: 'backend/build/libs/*.jar',
                        fingerprint: true
                    )
                }
                cleanup {
                    deleteDir()
                }
            }
        }

        stage('Frontend: build and test') {
            agent {
                label 'jenkins-docker-agent-node:1.0'
            }

            steps {
                deleteDir()
                checkout scm

                dir('frontend') {
                    sh 'npm ci'
                    sh 'npm test -- --watch=false'
                    sh 'npm run build'
                }

                sh '''
                    set -eu

                    test -f frontend/dist/runstack/browser/index.html
                    mkdir -p ci-artifacts/frontend/dist
                    cp -R frontend/dist/runstack/browser/. \
                        ci-artifacts/frontend/dist/
                '''

                stash(
                    name: 'frontend-deployment-artifact',
                    includes: 'ci-artifacts/frontend/dist/**'
                )
            }

            post {
                cleanup {
                    deleteDir()
                }
            }
        }

        stage('Deploy') {
            when {
                beforeInput true
                anyOf {
                    branch 'main'
                    expression {
                        env.GIT_BRANCH == 'main' ||
                            env.GIT_BRANCH == 'origin/main' ||
                            (env.BRANCH_NAME == null && env.GIT_BRANCH == null)
                    }
                }
            }

            input {
                message 'Deploy this build to Runstack?'
                ok 'Deploy'
            }

            agent {
                label 'jenkins-docker-agent-docker:1.0'
            }

            steps {
                deleteDir()
                checkout scm

                unstash 'backend-deployment-artifact'
                unstash 'frontend-deployment-artifact'

                sh '''
                    set -eu

                    mkdir -p deploy/backend deploy/frontend/dist
                    rm -rf deploy/frontend/dist/*
                    cp ci-artifacts/backend/backend.jar \
                        deploy/backend/backend.jar
                    cp -R ci-artifacts/frontend/dist/. \
                        deploy/frontend/dist/
                '''

                withCredentials([
                    string(
                        credentialsId: 'runstack-postgres-password',
                        variable: 'POSTGRES_PASSWORD'
                    ),
                    string(
                        credentialsId: 'runstack-garmin-api-key',
                        variable: 'GARMIN_PERSONAL_API_KEY'
                    )
                ]) {
                    dir('deploy') {
                        sh '''
                            set -eu

                            docker compose up -d --build --remove-orphans
                            docker compose ps
                        '''
                    }
                }
            }

            post {
                cleanup {
                    deleteDir()
                }
            }
        }
    }
}
