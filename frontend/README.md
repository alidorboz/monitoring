# CI/CD Monitoring Frontend

Run:

```bash
npm install
npm run dev
```

Open:

```txt
http://localhost:5173
```

Login demo:

```txt
admin@cicd.com
admin123
```

Important fix:
- The backend returns `accessToken` and `token`.
- The frontend accepts both, stores the token, and redirects to `/projects` after login.

Main scenario:
1. Login as admin.
2. See the seeded real projects: Projet A, Projet B, Projet C, Projet D, Projet E, Projet F, Liste de Projet - Notes.
3. Click `Ajouter un projet`.
4. Fill project info, Git URL, CI/CD type, SSH server.
5. Save.
6. Click `Voir logs` on any project.
7. Filter Commit / Pull Request / Build / Deploy / App Logs.
8. Go to `Équipe`.
9. Create a developer account.
10. Copy the invite link and set the user password.
