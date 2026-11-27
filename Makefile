COMPOSE = docker compose


all:
	$(COMPOSE) up -d --build

clean:
	$(COMPOSE) down --remove-orphans

fclean:
	$(COMPOSE) down --remove-orphans --volumes --rmi all
	rm -rf ./storage
	mkdir -p ./storage

re: fclean all

.PHONY: all clean fclean re