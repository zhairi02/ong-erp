.PHONY: up down stop logs ps test clean

up:
	docker compose up --build -d

stop:
	docker compose stop

down:
	docker compose down

logs:
	docker compose logs -f

ps:
	docker compose ps

test:
	cd backend && mvn -B test
	cd frontend && npm install && npm run lint && npm run test && npm run build

# Supprime toutes les données PostgreSQL locales : attention !
clean:
	docker compose down -v
