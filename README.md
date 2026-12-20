# TP 31 : Microservices Spring Boot avec RabbitMQ (messagerie JSON + persistance MySQL)

Ouvrez le lab 293. Démarrez RabbitMQ avec [la configuration du TP 29](../rabbitmq). Exportez dans chaque terminal les variables de connexion de votre `.env`.

Pour le premier mini-projet, lancez dans deux terminaux `mvn spring-boot:run -Dspring-boot.run.profiles=log` et `mvn spring-boot:run -Dspring-boot.run.profiles=producer`. Le producteur écoute sur `127.0.0.1:18093`.

Pour le second mini-projet, démarrez aussi MySQL avec `docker compose -f ../rabbitmq/compose.yaml --profile mysql up -d --wait` depuis ce dossier et avec le même environnement exporté. Remplacez le consommateur par `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` et relancez le producteur avec `LAB_ROUTING_KEY=registration.mysql LAB_QUEUE=tp31.mysql mvn spring-boot:run -Dspring-boot.run.profiles=producer`.

```sh
curl -i -X POST http://127.0.0.1:18093/registrations \
  -H 'Content-Type: application/json' \
  -d '{"name":"Salma","email":"salma@example.test"}'
```

Vérifiez l’identifiant dans le log consommateur. Dans le scénario MySQL, vérifiez que la table `registrations` contient cet identifiant. La clé primaire empêche la création de doublons lors d’une nouvelle livraison du même événement.
