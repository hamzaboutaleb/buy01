HOST_UID ?= $(shell id -u)
HOST_GID ?= $(shell id -g)

.PHONY: keys up build down logs format

FORMATTER_VERSION := 2.0.0
FORMATTER_SHA256 := c78feb48c549fa7114b7ea11db3b456808f7b371ffe84e6643a44dd2f9588639
FORMATTER := $(HOME)/.cache/buy-01/google-java-format-$(FORMATTER_VERSION).jar

keys:
	@mkdir -p secrets
	@if [ -f secrets/user-private.pem ] && [ -f secrets/user-public.pem ]; then \
		chmod 0600 secrets/user-private.pem; \
		chmod 0644 secrets/user-public.pem; \
		printf '%s\n' 'JWT key pair already exists.'; \
	elif [ -e secrets/user-private.pem ] || [ -e secrets/user-public.pem ]; then \
		printf '%s\n' 'Only one JWT key file exists. Move or remove it, then run make keys again.' >&2; \
		exit 1; \
	else \
		umask 077; \
		openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out secrets/user-private.pem && \
		openssl pkey -in secrets/user-private.pem -pubout -out secrets/user-public.pem && \
		chmod 0600 secrets/user-private.pem && \
		chmod 0644 secrets/user-public.pem && \
		printf '%s\n' 'Created secrets/user-private.pem and secrets/user-public.pem.'; \
	fi
	@printf 'HOST_UID=%s\nHOST_GID=%s\n' "$(shell id -u)" "$(shell id -g)" > .env

secrets/media-password:
	@mkdir -p secrets
	@umask 077; openssl rand -hex 32 > $@

up: secrets/media-password
	docker compose up --build --wait

build:
	docker compose build

down:
	docker compose down

logs:
	docker compose logs --follow

$(FORMATTER):
	@mkdir -p $(@D)
	curl -fsSL -o $@.tmp https://repo1.maven.org/maven2/com/google/googlejavaformat/google-java-format/$(FORMATTER_VERSION)/google-java-format-$(FORMATTER_VERSION)-all-deps.jar
	echo '$(FORMATTER_SHA256)  $@.tmp' | sha256sum --check --quiet
	mv $@.tmp $@

# Formats only Java files that are new or changed since the last commit.
format: $(FORMATTER)
	@{ git diff HEAD --name-only --diff-filter=d -- '*.java'; git ls-files --others --exclude-standard -- '*.java'; } | \
		xargs -r java -jar $(FORMATTER) --aosp --skip-sorting-imports --replace
