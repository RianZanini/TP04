#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#define MAX_LINHA 512
#define MAX_TEXTO 128
#define MAX_TIPOS 8
#define TAM_TABELA 31
#define MATRICULA "844545"

typedef struct {
    int ano, mes, dia;
} Data;

typedef struct {
    int hora, minuto;
} Hora;

typedef struct {
    int id, capacidade, faixaPreco, quantidadeTipos, aberto;
    char nome[MAX_TEXTO], cidade[MAX_TEXTO];
    double avaliacao;
    char tipos[MAX_TIPOS][MAX_TEXTO];
    Hora abertura, fechamento;
    Data dataAbertura;
} Restaurante;

typedef struct {
    Restaurante *itens;
    int tamanho, capacidade;
} Base;

typedef struct Celula {
    Restaurante elemento;
    struct Celula *prox;
} Celula;

typedef struct {
    Celula *tabela[TAM_TABELA];
    long comparacoes;
} HashIndireta;

static void removerQuebra(char *texto) {
    texto[strcspn(texto, "\r\n")] = '\0';
}

static Hora parseHora(const char *texto) {
    Hora hora;
    sscanf(texto, "%d:%d", &hora.hora, &hora.minuto);
    return hora;
}

static Data parseData(const char *texto) {
    Data data;
    sscanf(texto, "%d-%d-%d", &data.ano, &data.mes, &data.dia);
    return data;
}

static Restaurante parseRestaurante(char *linha) {
    Restaurante restaurante;
    char *campos[10];
    char auxiliar[MAX_TEXTO];
    char *token;
    int quantidade = 0;

    removerQuebra(linha);
    token = strtok(linha, ",");
    while (token != NULL && quantidade < 10) {
        campos[quantidade++] = token;
        token = strtok(NULL, ",");
    }

    restaurante.id = atoi(campos[0]);
    strcpy(restaurante.nome, campos[1]);
    strcpy(restaurante.cidade, campos[2]);
    restaurante.capacidade = atoi(campos[3]);
    restaurante.avaliacao = atof(campos[4]);
    restaurante.faixaPreco = (int) strlen(campos[6]);
    restaurante.dataAbertura = parseData(campos[8]);
    restaurante.aberto = strcmp(campos[9], "true") == 0;

    strcpy(auxiliar, campos[5]);
    restaurante.quantidadeTipos = 0;
    token = strtok(auxiliar, ";");
    while (token != NULL && restaurante.quantidadeTipos < MAX_TIPOS) {
        strcpy(restaurante.tipos[restaurante.quantidadeTipos++], token);
        token = strtok(NULL, ";");
    }

    strcpy(auxiliar, campos[7]);
    token = strtok(auxiliar, "-");
    restaurante.abertura = parseHora(token);
    restaurante.fechamento = parseHora(strtok(NULL, "-"));
    return restaurante;
}

static void carregarBase(Base *base) {
    const char *caminhos[] = {
        "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
        "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
    };
    char linha[MAX_LINHA];
    FILE *arquivo = NULL;

    for (int i = 0; i < (int) (sizeof(caminhos) / sizeof(caminhos[0])); i++) {
        arquivo = fopen(caminhos[i], "r");
        if (arquivo != NULL) {
            break;
        }
    }
    if (arquivo == NULL) {
        fprintf(stderr, "Nao foi possivel abrir restaurantes.csv\n");
        exit(1);
    }

    base->tamanho = 0;
    base->capacidade = 512;
    base->itens = (Restaurante *) malloc((size_t) base->capacidade * sizeof(Restaurante));
    if (base->itens == NULL) {
        exit(1);
    }

    fgets(linha, sizeof(linha), arquivo);
    while (fgets(linha, sizeof(linha), arquivo) != NULL) {
        if (base->tamanho == base->capacidade) {
            base->capacidade *= 2;
            base->itens = (Restaurante *) realloc(
                base->itens, (size_t) base->capacidade * sizeof(Restaurante)
            );
            if (base->itens == NULL) {
                exit(1);
            }
        }
        base->itens[base->tamanho++] = parseRestaurante(linha);
    }
    fclose(arquivo);
}

static Restaurante *buscarPorId(Base *base, int id) {
    for (int i = 0; i < base->tamanho; i++) {
        if (base->itens[i].id == id) {
            return &base->itens[i];
        }
    }
    return NULL;
}

static int somaAscii(const char *nome) {
    int soma = 0;
    for (int i = 0; nome[i] != '\0'; i++) {
        soma += (unsigned char) nome[i];
    }
    return soma;
}

static void iniciarHash(HashIndireta *hash) {
    hash->comparacoes = 0;
    for (int i = 0; i < TAM_TABELA; i++) {
        hash->tabela[i] = NULL;
    }
}

static void inserir(HashIndireta *hash, Restaurante restaurante) {
    int posicao = somaAscii(restaurante.nome) % TAM_TABELA;
    Celula *nova = (Celula *) malloc(sizeof(Celula));
    if (nova == NULL) {
        exit(1);
    }
    nova->elemento = restaurante;
    nova->prox = hash->tabela[posicao];
    hash->tabela[posicao] = nova;
}

static Restaurante *pesquisar(HashIndireta *hash, const char *nome, int *posicao) {
    *posicao = somaAscii(nome) % TAM_TABELA;
    for (Celula *atual = hash->tabela[*posicao]; atual != NULL; atual = atual->prox) {
        hash->comparacoes++;
        if (strcmp(atual->elemento.nome, nome) == 0) {
            return &atual->elemento;
        }
    }
    return NULL;
}

static void imprimirRestaurante(const Restaurante *r) {
    printf(
        "[%d ## %s ## %s ## %d ## %.1f ## [",
        r->id, r->nome, r->cidade, r->capacidade, r->avaliacao
    );
    for (int i = 0; i < r->quantidadeTipos; i++) {
        printf("%s%s", r->tipos[i], i + 1 < r->quantidadeTipos ? "," : "");
    }
    printf("] ## ");
    for (int i = 0; i < r->faixaPreco; i++) {
        putchar('$');
    }
    printf(
        " ## %02d:%02d-%02d:%02d ## %02d/%02d/%04d ## %s]\n",
        r->abertura.hora, r->abertura.minuto, r->fechamento.hora,
        r->fechamento.minuto, r->dataAbertura.dia, r->dataAbertura.mes,
        r->dataAbertura.ano, r->aberto ? "true" : "false"
    );
}

static void liberarHash(HashIndireta *hash) {
    for (int i = 0; i < TAM_TABELA; i++) {
        Celula *atual = hash->tabela[i];
        while (atual != NULL) {
            Celula *proxima = atual->prox;
            free(atual);
            atual = proxima;
        }
    }
}

int main(void) {
    Base base;
    HashIndireta hash;
    char linha[MAX_LINHA];
    clock_t inicio, fim;
    carregarBase(&base);
    iniciarHash(&hash);

    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "-1") == 0) {
            break;
        }
        if (linha[0] != '\0') {
            Restaurante *restaurante = buscarPorId(&base, atoi(linha));
            if (restaurante != NULL) {
                inserir(&hash, *restaurante);
            }
        }
    }

    inicio = clock();
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "FIM") == 0) {
            break;
        }
        int posicao;
        Restaurante *restaurante = pesquisar(&hash, linha, &posicao);
        if (restaurante == NULL) {
            puts("-1");
        } else {
            printf("%d ", posicao);
            imprimirRestaurante(restaurante);
        }
    }
    fim = clock();

    FILE *log = fopen(MATRICULA "_hash_indireta.txt", "w");
    if (log != NULL) {
        fprintf(
            log, "%s\t%ld\t%.6f", MATRICULA, hash.comparacoes,
            (double) (fim - inicio) / CLOCKS_PER_SEC
        );
        fclose(log);
    }

    liberarHash(&hash);
    free(base.itens);
    return 0;
}
