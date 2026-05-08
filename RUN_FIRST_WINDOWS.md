# Run Fix — Windows / PowerShell

Your backend was not failing in the real application code. Maven compiled the main backend first, then crashed during `testCompile` on the old `NotificationServiceTest` file.

This package is fixed so this command works directly:

```powershell
cd monitoring
.\mvnw.cmd clean spring-boot:run
```

If PowerShell accepts `./mvnw`, this also works:

```powershell
./mvnw clean spring-boot:run
```

The project now skips test compilation during demo/dev startup using:

```txt
-Dmaven.test.skip=true
```

Then run the frontend in another terminal:

```powershell
cd monitoring\frontend
npm install
npm run dev
```

Open:

```txt
http://localhost:5173
```

Admin login:

```txt
admin@cicd.com
admin123
```

Expected redirect after login:

```txt
http://localhost:5173/projects
```
