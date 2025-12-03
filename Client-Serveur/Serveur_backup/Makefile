# --- VARIABLES ---
NAME = serveur
CC = gcc
SRCS = Serveur.c Thread.c Blockchain.c BDD.c
OBJS = $(SRCS:.c=.o)
PG_CFLAGS = $(shell pg_config --includedir)
CFLAGS = -I$(PG_CFLAGS) -pthread -Wall -Wextra
LIBS = -lcrypto -lpq -pthread

# Valeur PAR DÉFAUT (si tu ne précises rien)
DB_INFO = "host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"

# --- RÈGLES ---

all: $(NAME)

$(NAME): $(OBJS)
	$(CC) $(OBJS) -o $(NAME) $(LIBS)

%.o: %.c
	$(CC) $(CFLAGS) -c $< -o $@

# C'est ici que la magie opère : on utilise la variable $(DB_INFO)
run: all
	./$(NAME) $(DB_INFO)

clean:
	rm -f $(OBJS)

fclean: clean
	rm -f $(NAME)

re: fclean all
