# Microservices TP 29 · RabbitMQ Management

Ouvrez [le lab 279](https://mliaedu.toubkalit.com/student/courses/7/labs/279). Copiez `.env.example` vers `.env`, renseignez le mot de passe local, puis lancez `docker compose up -d --wait rabbitmq`.

Ouvrez `http://127.0.0.1:15679` avec le compte indiqué dans `.env`. Créez un exchange direct `tp29.events` et une queue durable `tp29.inbox`. Ajoutez un binding `reservation.created` depuis l’exchange vers la queue. Publiez un objet JSON avec cette clé, puis ouvrez **Get messages** sur la queue et vérifiez le contenu. Si vous voulez valider automatiquement ce scénario, exportez les variables de `.env` dans votre terminal et lancez `python3 manage.py`. La vérification lit le message en demandant sa remise en queue.

`docker compose down` arrête le broker du TP.
