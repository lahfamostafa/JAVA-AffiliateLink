pipeline {
    agent { label 'windows-maven-docker' }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 35, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                script {
                    def revision = checkout scm
                    if (!revision.GIT_COMMIT?.trim()) {
                        error('Commit Git introuvable')
                    }
                    env.IMAGE_TAG = revision.GIT_COMMIT
                    // Multibranch fournit BRANCH_NAME, le job Git classique fournit GIT_BRANCH.
                    def ref = env.BRANCH_NAME ?: revision.GIT_BRANCH ?: env.GIT_BRANCH
                    if (!ref?.trim()) {
                        error('Branche Git inconnue. Vérifier la configuration SCM.')
                    }
                    env.CI_BRANCH = env.BRANCH_NAME ?: ref.replaceFirst('^(refs/remotes/origin/|origin/|refs/heads/)', '')
                }
                echo "Branche ${env.CI_BRANCH}, commit ${env.IMAGE_TAG}"
            }
        }

        stage('Environnement Windows') {
            steps {
                script {
                    if (isUnix()) {
                        error('Le label windows-maven-docker doit être réservé à un agent Windows.')
                    }
                }
                bat 'mvn -version'
            }
        }

        stage('Build et tests') {
            steps {
                // OfferContollerIT porte ce nom dans le projet.
                bat 'mvn -B -ntp clean package "-Dtest=*Test,*ControllerIT,*ContollerIT" "-DfailIfNoTests=true"'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml',
                          allowEmptyResults: false
                }
            }
        }

        stage('Archive WAR') {
            steps {
                archiveArtifacts artifacts: 'target/*.war', fingerprint: true
            }
        }

        stage('Image Docker') {
            when { expression { env.CI_BRANCH == 'develop' && !env.CHANGE_ID && !env.TAG_NAME } }
            steps {
                bat 'docker version'
                bat 'docker build --tag "affiliatelink:%IMAGE_TAG%" .'
            }
        }

        stage('Publication Docker Hub') {
            when { expression { env.CI_BRANCH == 'develop' && !env.CHANGE_ID && !env.TAG_NAME } }
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    powershell '''
                        $ErrorActionPreference = 'Stop'
                        $repo = $env:DOCKER_USER.ToLowerInvariant() + '/affiliatelink'
                        $source = 'affiliatelink:' + $env:IMAGE_TAG
                        $config = Join-Path $env:TEMP ('docker-ci-' + [guid]::NewGuid())
                        New-Item -ItemType Directory -Path $config | Out-Null
                        $env:DOCKER_CONFIG = $config
                        try {
                            $env:DOCKER_TOKEN | docker login --username $env:DOCKER_USER --password-stdin
                            if ($LASTEXITCODE -ne 0) { throw 'Connexion Docker Hub impossible' }

                            foreach ($tag in @($env:IMAGE_TAG, 'develop')) {
                                $target = $repo + ':' + $tag
                                docker tag $source $target
                                if ($LASTEXITCODE -ne 0) { throw "Tag impossible pour $target" }
                                docker push $target
                                if ($LASTEXITCODE -ne 0) { throw "Publication impossible pour $target" }
                            }
                        } finally {
                            docker logout | Out-Null
                            $resolved = (Resolve-Path -LiteralPath $config).Path
                            if ((Split-Path $resolved -Parent) -eq (Resolve-Path $env:TEMP).Path -and
                                (Split-Path $resolved -Leaf) -match '^docker-ci-[a-fA-F0-9-]{36}$') {
                                Remove-Item -LiteralPath $resolved -Recurse -Force
                            }
                        }
                    '''
                }
            }
        }
    }

    post {
        success { echo 'Pipeline AffiliateLink terminé avec succès.' }
        failure { echo 'Consultez Console Output et les rapports JUnit.' }
    }
}
