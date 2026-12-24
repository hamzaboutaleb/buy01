# Lets the containers read the secret files as the current user.
export HOST_UID := $(shell id -u)
export HOST_GID := $(shell id -g)

.PHONY: up down clean re
.DELETE_ON_ERROR:

up: secrets/user-public.pem secrets/media-password
	docker compose up --build --wait

down:
	docker compose down

# Deletes everything the project created in Docker, including all saved data.
clean:
	docker compose down --volumes --rmi all --remove-orphans

re: clean
	$(MAKE) up

# Files created once, when missing.
secrets/user-private.pem:
	mkdir -p secrets
	umask 077; openssl genpkey -quiet -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out $@

secrets/user-public.pem: secrets/user-private.pem
	openssl pkey -in $< -pubout -out $@
	chmod 644 $@

secrets/media-password:
	mkdir -p secrets
	umask 077; openssl rand -hex 32 > $@
