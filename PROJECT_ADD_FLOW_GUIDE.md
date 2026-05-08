# Project creation flow — beginner demo path

This build implements the full Add Project flow:

1. Admin logs in.
2. Admin opens **Projects**.
3. Admin clicks **Ajouter un projet**.
4. The modal contains the full project setup:
   - project identity: name, client, type, description
   - Git source: provider, repository URL, branch
   - CI/CD: Jenkins, GitLab CI, or GitHub Actions
   - webhook: URL + secret
   - deployment server: SSH host, port, login, password/private key, deploy path, command
   - status: active/inactive
5. On save, backend creates/updates:
   - the project record
   - the deployment SSH target
   - the pipeline record
   - initial logs showing that the project and pipeline are configured
6. In the project table, the orange rocket button runs a full demo flow:
   - Commit log
   - Pull Request log
   - Build log
   - Deploy log
   - Application healthcheck log
7. The app redirects to the Logs screen so the flow is visible immediately.

## Real scenario example

Use the prefilled example from the modal:

- Name: `API-Test`
- Client: `Air Tun`
- Type: `Backend API`
- Repository: `https://github.com/user/api-test`
- Branch: `main`
- CI/CD: `Jenkins`
- Webhook URL: `http://localhost:8081/api/v1/webhooks/jenkins`
- Server: `root@192.168.1.10:22`
- Deploy path: `/var/www/api-test`
- Deploy command: `cd /var/www/api-test && git pull origin main && ./mvnw clean package -DskipTests && sudo systemctl restart api-test`

## Manual API test

Login:

```powershell
$login = Invoke-RestMethod -Method POST -Uri http://localhost:8081/api/v1/auth/login -ContentType "application/json" -Body '{"email":"admin@cicd.com","password":"admin123"}'
$token = $login.token
```

Create a project:

```powershell
$body = @{
  name="API-Test"
  clientName="Air Tun"
  projectType="Backend API"
  description="Backend API pour application mobile"
  repositoryUrl="https://github.com/user/api-test"
  defaultBranch="main"
  sourceProvider="GITHUB"
  ciTool="JENKINS"
  environment="DEV"
  status="ACTIVE"
  webhookUrl="http://localhost:8081/api/v1/webhooks/jenkins"
  webhookSecret="demo-webhook-secret"
  deployHost="192.168.1.10"
  deployPort=22
  deployUsername="root"
  deployPassword=""
  deployPrivateKeyPath="/home/ubuntu/.ssh/id_rsa"
  deployPath="/var/www/api-test"
  appName="api-test"
  deployCommand="cd /var/www/api-test && git pull origin main && ./mvnw clean package -DskipTests && sudo systemctl restart api-test"
} | ConvertTo-Json

Invoke-RestMethod -Method POST -Uri http://localhost:8081/api/v1/projects -Headers @{Authorization="Bearer $token"} -ContentType "application/json" -Body $body
```

List projects:

```powershell
Invoke-RestMethod -Method GET -Uri http://localhost:8081/api/v1/projects -Headers @{Authorization="Bearer $token"}
```

List logs:

```powershell
Invoke-RestMethod -Method GET -Uri http://localhost:8081/api/v1/logs -Headers @{Authorization="Bearer $token"}
```
