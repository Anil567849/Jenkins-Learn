# A
# Type in Credentials:
# REPO_URL = secret text
# FTP_USER = secret text
# FTP_PASS = secret text
# HOSTINGER_FTP_CRED = username with password
# GITHUB_TOKEN_CRED = username with password


# B
# lftp explanation:
# 1. lftp -e " ... "
# Runs the lftp program.
# The -e flag executes the given commands after starting lftp, then exits.

# 2. set ssl:verify-certificate no;
# Disables SSL certificate verification (needed if using self-signed or expired certs).

# 3. open -u ${FTP_USER},${FTP_PASS} ftp://93.127.208.128;
# Connects to the FTP server at 93.127.208.128.
# -u username,password logs in using the environment variables ${FTP_USER} and ${FTP_PASS}.

# 4. mirror -R ./ /public_html;
# mirror syncs directories.
# -R means reverse mirror → upload from local to remote.
# ./ is the local folder (where the Jenkins job is running).
# /public_html is the target folder on the FTP server.

# 5. bye
# Closes the FTP connection and exits.

pipeline {
    agent any

    environment {
        FTP_HOST = 'ftp://IP_ADDRESS'
        FTP_USER = credentials('FTP_USER')
        FTP_PASS = credentials('FTP_PASS')
        FTP_REMOTE_DIR = '/public_html'
    }

    stages {

        stage('Fetch from GitHub') {
            steps {
                git branch: 'master',
                    url: 'REPO_URL',
                    credentialsId: 'GITHUB_TOKEN_CRED'
            }
        }

        stage('Upload to Hostinger') {
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: 'HOSTINGER_FTP_CRED', usernameVariable: 'FTP_USER', passwordVariable: 'FTP_PASS')]) {
                    sh """
                    lftp -e "
                        set ssl:verify-certificate no;
                        open -u ${FTP_USER},${FTP_PASS} ${FTP_HOST};
                        mirror -R ./ ${FTP_REMOTE_DIR};
                        bye
                    "
                    """

                    }
                }
            }
        }
    }
}
