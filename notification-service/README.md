# Notification Service

Microservice pour l'envoi de notifications avec support multi-environnements.

## Modes de fonctionnement

### Mode Développement (par défaut)
- **Configuration** : `app.notification.mode=console`
- **Comportement** : Les emails sont loggés dans la console au lieu d'être envoyés
- **Avantage** : Pas besoin de serveur SMTP pour les tests

### Mode Production
- **Configuration** : `app.notification.mode=email` (profile `prod`)
- **Comportement** : Envoi réel d'emails via SMTP

## Lancement

### Développement
```bash
mvn spring-boot:run
```

### Production
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## API

### Envoi à un destinataire
```
POST /api/notifications/send?to=email&subject=sujet&text=message
```

### Envoi à plusieurs destinataires
```
POST /api/notifications/send-multiple?to=email1,email2&subject=sujet&text=message
```

## Configuration Email (Production)

Modifiez `src/main/resources/application-prod.properties` :

```
spring.mail.username=votre-email@gmail.com
spring.mail.password=votre-app-password
```

## Test

En mode dev, les emails apparaissent dans les logs :
```
=== EMAIL SIMULÉ ===
À: test@example.com
Sujet: Test
Message: Ceci est un test
====================
```