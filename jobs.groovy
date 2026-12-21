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
    description("Lists all ${envName} builds stored in Nexus and deploys the selected build")
    parameters {
      activeChoiceParam('buildNumber') {
        description("Automatically lists all ${envName} builds available in Nexus (openionpoll-releases/${envName}/)")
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
                p.startsWith("${envName}/")
              }.collect { p ->
                def parts = p.split('/')
                parts.size() >= 2 ? parts[1] : null
              }.findAll { it != null && it.isInteger() }.unique().sort { a, b -> (b as int) <=> (a as int) }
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
