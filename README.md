# 🚀 Documentation de la partie BACKEND (springboot):


## 🚀 Comment Démarrer l'Application

### Commandes à Exécuter:

**1. Vérifier Docker est en cours d'exécution:**
```bash
docker ps
```

**2. Si PostgreSQL n'est pas en cours d'exécution:**
```bash
cd /home/maher/Spring/BackendSpringboot
docker compose up -d
```

**3. Lancer l'application Spring Boot:**
```bash
mvn spring-boot:run
```

**4. Accéder à l'application:**
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## ✨ État Actuel

| Élément | Statut |
|---------|--------|
| pom.xml | ✅ Corrigé |
| Docker | ✅ Installé et configuré |
| PostgreSQL | ✅ En cours d'exécution |
| Application | ✅ Prête à démarrer |
| Documentation | ✅ Simplifiée |

## 📝 Notes Importantes

- **Erreur résolue**: "password authentication failed for user postgres"
    - Cause: PostgreSQL n'était pas en cours d'exécution
    - Solution: Lancé via Docker Compose

- **PostgreSQL local**: Arrêté automatiquement pour éviter les conflits de port
    - Commande: `sudo systemctl stop postgresql`

- **Données persistantes**: Les données PostgreSQL sont sauvegardées dans le volume `postgres_data`
    - Pour supprimer tout et recommencer: `docker compose down -v`


**Tout est prêt! Vous pouvez maintenant démarrer votre application! 🎉**
