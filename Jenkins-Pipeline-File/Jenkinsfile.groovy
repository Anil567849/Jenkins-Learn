# Jenkinsfile
# You can find syntax generator at localhost:8080/pipeline-syntax/

pipeline {
    agent any

    environment {
        NAME="ANIL"
        AGE=25
        PASS=credentials('PASSWORD_FROM_GLOBAL_CREDENTIALS')
    }

    stages {
        stage('Build') {
            steps {
                echo 'Building the application'
                sh '''
                    echo running some cmd 1
                    echo running some cmd 2
                '''
                
                retry(2){
                    sh 'echo two times try this cmd if failed'
                }
                
                sh 'echo Name = $NAME and Age = $AGE and Password = $PASS'
                
                timeout(time:5, unit:'SECONDS'){
                    echo "This function will terminate after 5 seconds"
                    sh 'sleep 10'
                }
            }
        }
        
        stage('Test') {
            steps {
                sh 'echo running single cmd'
            }
            post {
                always {
                    echo 'This will always run after the Test stage'
                }
                success {
                    echo 'This will run only if the Test stage is successful'
                }
                failure {
                    echo 'This will run only if the Test stage fails'
                }
            }
        }
        stage('Approval'){
            steps {
                input {
                    message 'Do you want to proceed with the deployment?'
                }
            }
        }
        stage('Deploy') {
            steps {
                echo 'Deploying the application'
                sh 'echo Deployment script executed'
            }
        }
    }

    post {
        always {
            echo 'This will always run'
        }
        success {
            echo 'This will run only if the pipeline is successful'
            archiveArtifacts artifacts: '**/target/*.jar', onlyIfSuccessful: true
        }
        failure {
            echo 'This will run only if the pipeline fails'
            mail to: 'anilkumarai1309@gmail.com',
                    subject: "Pipeline Failed ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                    body: 'The pipeline has failed. Please check the logs for more details.'
        }
        unstable {
            echo 'This will run if the pipeline is unstable'
        }
    }
}
