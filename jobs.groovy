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

pipelineJob('openionpoll-build') {
  displayName('OpenionPoll - Build')
  description('Builds https://github.com/charikajana/OpenionPoll.git and uploads artifact to Nexus')
  parameters {
    stringParam('BRANCH', 'main', 'Git branch of OpenionPoll to build')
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
      scriptPath('pipelines/openionpoll/build/Jenkinsfile')
    }
  }
}

pipelineJob('destroy-vm') {
  displayName('Destroy GCP VM')
  description('Destroys a given GCP VM instance if present, or reports if not found in that location')
  parameters {
    stringParam('vmName', '', 'Name of the GCP VM instance to destroy (e.g. dev1, dev2)')
    stringParam('zone', 'us-central1-a', 'GCP zone / location of the VM instance')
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
      scriptPath('pipelines/openionpoll/destroy/Jenkinsfile')
    }
  }
}

['Dev', 'PrePROD', 'PROD'].each { envName ->
  folder(envName) {
    displayName(envName)
    description("OpenionPoll ${envName} environment deployment")
  }

  pipelineJob("${envName}/deploy") {
    displayName("OpenionPoll - Deploy (${envName})")
    description("Lists all builds stored in Nexus and deploys the selected build to ${envName}")
    parameters {
      stringParam('vmName', "${envName.toLowerCase()}1", "Target VM name in GCP (creates if missing, or destroys & recreates if present)")
      activeChoiceParam('buildNumber') {
        description("Automatically lists all builds available in Nexus (openionpoll-releases/releases/)")
        choiceType('SINGLE_SELECT')
        filterable()
        groovyScript {
          script("""
            import groovy.json.JsonSlurper
            try {
              def props = jenkins.model.Jenkins.get().getGlobalNodeProperties()
              def nexusUrl = ''
              props.each { p ->
                if (p.hasProperty('envVars') && p.envVars?.containsKey('NEXUS_URL')) {
                  nexusUrl = p.envVars.get('NEXUS_URL')
                }
              }
              if (!nexusUrl) { return ['NEXUS_URL-not-set'] }
              def url = "\${nexusUrl}/service/rest/v1/search/assets?repository=openionpoll-releases"
              def conn = new URL(url).openConnection()
              conn.setConnectTimeout(3000)
              conn.setReadTimeout(3000)
              def json = new JsonSlurper().parseText(conn.getInputStream().getText())
              def builds = json.items.collect { item ->
                (item.path ?: '').replaceFirst('^/', '')
              }.findAll { p ->
                p.startsWith('releases/')
              }.collect { p ->
                def parts = p.split('/')
                parts.size() >= 2 ? parts[1] : null
              }.findAll { it != null && it != '' }.unique().sort { a, b ->
                def numA = (a.tokenize('-')[-1].isInteger()) ? (a.tokenize('-')[-1] as int) : 0
                def numB = (b.tokenize('-')[-1].isInteger()) ? (b.tokenize('-')[-1] as int) : 0
                numB <=> numA
              }
              return builds ?: ['no-builds-in-nexus']
            } catch (Exception e) {
              return ["error: \${e.message}"]
            }
          """.stripIndent())
          fallbackScript("return ['error-loading-nexus-builds']")
        }
      }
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
