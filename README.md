# 🚀 Backend Spring Boot + PostgreSQL

REST API avec **58 endpoints**, **6 entités**, **Services CRUD** et **PostgreSQL via Docker**.

---

## ⚡ Démarrage Rapide (5 minutes)

### 1️⃣ Lancer PostgreSQL dans Docker
```bash
sudo docker compose up -d
```
✅ PostgreSQL démarre dans un conteneur  
✅ Crée la base de données `webproject_db` automatiquement  
✅ Les données persistent dans le volume `postgres_data`

**Vérifier que c'est bien actif:**
```bash
sudo docker ps
```
Tu dois voir le conteneur `webproject_db_container` en cours d'exécution.

---

### 2️⃣ Lancer le Serveur Spring Boot
```bash
./mvnw spring-boot:run
```
✅ Le serveur démarre sur `http://localhost:8080`  
✅ Les tables se créent automatiquement  
✅ Attends le message: `Started WebProjectApplication`

---

### 3️⃣ Tester avec Swagger
```
http://localhost:8080/swagger-ui.html
```
✅ Interface interactive pour tous les endpoints  
✅ Essaie: `getAllPublications`, `getAllDomains`, `getAllUsers`

---

## 🛑 Arrêter l'Application

**Arrêter Spring Boot:**
```bash
Ctrl + C
```

**Arrêter PostgreSQL:**
```bash
sudo docker compose down
```
(Les données restent sauvegardées)

---

## 📊 Architecture

```
Controllers (58 endpoints) 
    ↓
Services (68 méthodes CRUD)
    ↓
Repositories (JPA)
    ↓
PostgreSQL (Docker)
```

---

## 🔧 Configuration

| Paramètre | Valeur |
|-----------|--------|
| App Port | 8080 |
| DB Host | localhost |
| DB Port | 5432 |
| DB User | postgres |
| DB Password | postgres |

---

## ⚠️ Dépannage

**PostgreSQL n'est pas accessible:**
```bash
# Redémarrer
sudo docker compose down
sudo docker compose up -d
```

**Port 5432 déjà utilisé:**
```bash
# Arrêter PostgreSQL local
sudo systemctl stop postgresql
```

**Réinitialiser la base de données:**
```bash
# Supprimer le volume et recommencer
sudo docker compose down -v
sudo docker compose up -d
```

---

## 📚 Endpoints Disponibles

- **Users** (8): `GET/POST /api/users`, etc.
- **Roles** (6): `GET/POST /api/roles`, etc.
- **Researchers** (10): `GET/POST /api/researchers`, etc.
- **Publications** (10): `GET/POST /api/publications`, etc.
- **Domains** (7): `GET/POST /api/domains`, etc.
- **Announcements** (7): `GET/POST /api/announcements`, etc.

**Tous détaillés dans Swagger! 👆**

---

**C'est prêt! 🎉**
