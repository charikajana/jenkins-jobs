// Jenkins Job DSL — automatically creates readymade Pipeline jobs on VM boot

pipelineJob('ansible-verify-jenkins') {
  displayName('Ansible - Verify Packages & Jenkins Health')
  description('Runs the local Ansible verification playbook from Jenkins UI')
  definition {
    cpsScm {
      scm {
        git {
          remote {
            url('https://github.com/charikajana/jenkins-jobs.git')
          }
          branch('*/main')
        }
      }
      scriptPath('pipelines/ansible-check/Jenkinsfile')
    }
  }
}

pipelineJob('webapp-build-and-deploy') {
  displayName('WebApp - Build & Deploy')
  description('Sample pipeline to build and deploy a web application using Ansible')
  definition {
    cpsScm {
      scm {
        git {
          remote {
            url('https://github.com/charikajana/jenkins-jobs.git')
          }
          branch('*/main')
        }
      }
      scriptPath('pipelines/webapp/Jenkinsfile')
    }
  }
}

pipelineJob('webapp-deploy') {
  displayName('WebApp - Deploy to Environment')
  description('Deploys a selected build number to Dev, CERT, or PROD')
  definition {
    cpsScm {
      scm {
        git {
          remote {
            url('https://github.com/charikajana/jenkins-jobs.git')
          }
          branch('*/main')
        }
      }
      scriptPath('pipelines/webapp-deploy/Jenkinsfile')
    }
  }
}
