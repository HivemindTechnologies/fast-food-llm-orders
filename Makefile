# Define bash as the shell
SHELL := /usr/bin/env bash
# Define targets compile build, run, clean and help
.PHONY: help compile compileR compileT test reload up run stop down clean all downup

help:
	cat Makefile

compile:
	clear
	@echo "Compiling application ..."
	sbtn clean
	sbtn compile

compileR: compile run

compileT: compile test

test:
	clear
	@echo "Running tests..."
	sbtn test

format:
	clear
	@echo "Formatting code..."
	sbt fmt

up:
	@echo "Running docker compose up..."
	docker compose up --build --force-recreate -d

logs:
	docker compose logs -f

run:
	@echo "Running application..."
	sbt run

reload:
	@echo "Reloading application..."
	sbtn reload

down:
	clear
	@echo "Stopping containers and volumes..."
	docker compose down -v --remove-orphans

stop:
	docker compose stop

clean:
	echo "Cleaning up..."
	sbtn clean

all: up clean compile

downup: down up
