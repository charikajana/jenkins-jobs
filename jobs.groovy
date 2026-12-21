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

['Dev', 'PrePROD', 'PROD'].each { envName ->
  folder(envName) {
    displayName(envName)
    description("OpenionPoll ${envName} environment jobs")
  }

  pipelineJob("${envName}/build") {
    displayName("OpenionPoll - Build (${envName})")
    description("Builds https://github.com/charikajana/OpenionPoll.git for ${envName}")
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
        scriptPath('pipelines/openionpoll/build/Jenkinsfile')
      }
    }
  }

  pipelineJob("${envName}/deploy") {
    displayName("OpenionPoll - Deploy (${envName})")
    description("Deploys a selected ${envName} build of OpenionPoll")
    parameters {
      runParam('buildNumber', "${envName}/build", "Select successful ${envName} build to deploy", 'SUCCESSFUL')
    }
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
        scriptPath('pipelines/openionpoll/deploy/Jenkinsfile')
      }
    }
  }
}
