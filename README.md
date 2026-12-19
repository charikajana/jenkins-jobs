# jenkins-jobs

Readymade Jenkins Job DSL definitions and `Jenkinsfile` pipelines automatically cloned by `jenkins-ansible-vm` during bootstrap.

## Push to GitHub
Create an empty repository named **`jenkins-jobs`** under `https://github.com/charikajana`, then run:

```powershell
cd C:\Chari_Local\jenkins-jobs
git push -u origin main
```

## Adding New Jobs
1. Add a new `pipelineJob(...)` block in `jobs.groovy`.
2. Add its `Jenkinsfile` under `pipelines/<job-name>/Jenkinsfile`.
3. Commit and push to `main`.
