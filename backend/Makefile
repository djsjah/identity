COMPOSE := docker compose --env-file .env -f deploy/docker-compose.yml

.PHONY: config logs

config:
	$(COMPOSE) config --quiet

up:
	$(COMPOSE) up -d

monitoring-up:
	$(COMPOSE) up -d prometheus grafana

dev:
	$(COMPOSE) up

down:
	$(COMPOSE) down

stop:
	$(COMPOSE) stop

restart:
	$(COMPOSE) restart

ps:
	$(COMPOSE) ps

logs:
	$(COMPOSE) logs -f --tail=100

prometheus-recreate:
	$(COMPOSE) up -d --force-recreate --no-deps prometheus
