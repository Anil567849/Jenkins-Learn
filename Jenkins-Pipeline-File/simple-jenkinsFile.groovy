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
        }
    }
}
