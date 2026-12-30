pipeline {
    agent { label 'android-appium' }

    options {
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
    }

    stages {
        stage('Clean previous results') {
            steps {
                bat 'mvn -B clean'
            }
        }

        stage('Check Android device') {
            steps {
                powershell '''
                    $config = Get-Content 'src\\test\\resources\\appium-config.json' -Raw | ConvertFrom-Json
                    $state = & adb -s $config.udid get-state
                    if ($LASTEXITCODE -ne 0 -or $state -ne 'device') {
                        throw "The Android device configured in appium-config.json is not available and authorized."
                    }
                '''
            }
        }

        stage('Run checkout flow') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'appium-demo-login',
                        usernameVariable: 'APP_USERNAME', passwordVariable: 'APP_PASSWORD')]) {
                    bat 'mvn -B test -Dtest=EndToEndFlowTest -Dappium.report.directory=target\\extent-report'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/extent-report/**'
                }
            }
        }
    }
}
