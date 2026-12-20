import argparse
import base64
import json
import os
import uuid
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def management(method, route, body=None):
    user = os.getenv("LAB_RABBIT_USER", "lab")
    password = os.environ["LAB_RABBIT_PASSWORD"]
    token = base64.b64encode(f"{user}:{password}".encode()).decode()
    port = int(os.getenv("LAB_RABBIT_HTTP_PORT", "15679"))
    request = Request(
        f"http://127.0.0.1:{port}/api/{route}",
        data=None if body is None else json.dumps(body).encode(),
        headers={"Authorization": f"Basic {token}", "Content-Type": "application/json"},
        method=method,
    )
    try:
        with urlopen(request, timeout=5) as response:
            data = response.read()
            return json.loads(data) if data else None
    except HTTPError as error:
        raise SystemExit(f"{method} {route} a échoué (HTTP {error.code})") from error


def scenario():
    exchange = "tp29.events"
    queue = "tp29.inbox"
    key = "reservation.created"
    event = {"id": str(uuid.uuid4()), "room": "A12"}
    management("PUT", f"exchanges/%2F/{exchange}", {"type": "direct", "durable": True})
    management("PUT", f"queues/%2F/{queue}", {"durable": True})
    management("POST", f"bindings/%2F/e/{exchange}/q/{queue}", {"routing_key": key, "arguments": {}})
    sent = management("POST", f"exchanges/%2F/{exchange}/publish", {
        "properties": {"content_type": "application/json", "delivery_mode": 2},
        "routing_key": key,
        "payload": json.dumps(event),
        "payload_encoding": "string",
    })
    if not sent["routed"]:
        raise SystemExit("RabbitMQ n’a routé le message vers aucune queue.")
    state = management("GET", f"queues/%2F/{queue}")
    print(f"Queue : {state['name']}")
    received = management("POST", f"queues/%2F/{queue}/get", {
        "count": 100, "ackmode": "ack_requeue_true", "encoding": "auto",
    })
    for message in received:
        if json.loads(message["payload"]) == event:
            print(json.dumps(event, ensure_ascii=False))
            return
    raise SystemExit("Le message publié n’a pas été retrouvé.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Vérification locale du routage RabbitMQ.")
    parser.parse_args()
    try:
        scenario()
    except KeyError as error:
        raise SystemExit(f"Variable manquante : {error.args[0]}") from error
