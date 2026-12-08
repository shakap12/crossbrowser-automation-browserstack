// Declarative pipeline. Use it from a Multibranch Pipeline job so every pull request / branch is built.
// Needs: JDK 17 tool named 'jdk17', Maven tool named 'maven3', and a "Username with password" credential
// with id 'browserstack' (username = BrowserStack username, password = access key).
pipeline {
    agent any

    tools {
        jdk 'jdk17'
        maven 'maven3'
    }

    parameters {
        choice(name: 'SUITE', choices: ['local', 'smoke', 'browserstack'], description: 'TestNG suite to run')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser for local/smoke runs')
    }

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B -ntp -q test-compile'
            }
        }

        stage('Local browsers') {
            when { expression { params.SUITE != 'browserstack' } }
            steps {
                sh "mvn -B -ntp test -Dsuite=${params.SUITE} -Dbrowser=${params.BROWSER}"
            }
        }

        stage('BrowserStack') {
            // PRs into main and manual runs with SUITE=browserstack go to the cloud grid
            when {
                anyOf {
                    expression { params.SUITE == 'browserstack' }
                    changeRequest target: 'main'
                }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'browserstack',
                        usernameVariable: 'BROWSERSTACK_USERNAME', passwordVariable: 'BROWSERSTACK_ACCESS_KEY')]) {
                    sh "mvn -B -ntp test -Dsuite=browserstack -Drun.on=browserstack " +
                       "-Dbrowserstack.build='Jenkins ${env.JOB_NAME} #${env.BUILD_NUMBER}'"
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/screenshots/**, target/surefire-reports/**'
        }
    }
}
