#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#define MAX_LINHA 512
#define MAX_TEXTO 128
#define MAX_TIPOS 8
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

typedef struct NoBicolor {
    Restaurante elemento;
    int vermelho;
    struct NoBicolor *esq, *dir;
} NoBicolor;

static NoBicolor *raiz = NULL;
static long comparacoes = 0;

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

static void iniciarBase(Base *base) {
    base->tamanho = 0;
    base->capacidade = 512;
    base->itens = (Restaurante *) malloc((size_t) base->capacidade * sizeof(Restaurante));
    if (base->itens == NULL) {
        exit(1);
    }
}

static void adicionarBase(Base *base, Restaurante restaurante) {
    if (base->tamanho == base->capacidade) {
        base->capacidade *= 2;
        base->itens = (Restaurante *) realloc(
            base->itens, (size_t) base->capacidade * sizeof(Restaurante)
        );
        if (base->itens == NULL) {
            exit(1);
        }
    }
    base->itens[base->tamanho++] = restaurante;
}

static int lerCsv(Base *base, const char *caminho) {
    FILE *arquivo = fopen(caminho, "r");
    char linha[MAX_LINHA];
    if (arquivo == NULL) {
        return 0;
    }

    fgets(linha, sizeof(linha), arquivo);
    while (fgets(linha, sizeof(linha), arquivo) != NULL) {
        adicionarBase(base, parseRestaurante(linha));
    }
    fclose(arquivo);
    return 1;
}

static void carregarBase(Base *base) {
    const char *caminhos[] = {
        "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
        "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
    };
    int quantidade = (int) (sizeof(caminhos) / sizeof(caminhos[0]));
    iniciarBase(base);
    for (int i = 0; i < quantidade; i++) {
        if (lerCsv(base, caminhos[i])) {
            return;
        }
    }
    fprintf(stderr, "Nao foi possivel abrir restaurantes.csv\n");
    exit(1);
}

static Restaurante *buscarPorId(Base *base, int id) {
    for (int i = 0; i < base->tamanho; i++) {
        if (base->itens[i].id == id) {
            return &base->itens[i];
        }
    }
    return NULL;
}

static NoBicolor *novoNo(Restaurante elemento, int vermelho) {
    NoBicolor *no = (NoBicolor *) malloc(sizeof(NoBicolor));
    if (no == NULL) {
        exit(1);
    }
    no->elemento = elemento;
    no->vermelho = vermelho;
    no->esq = no->dir = NULL;
    return no;
}

static NoBicolor *rotacionarDir(NoBicolor *no) {
    NoBicolor *noEsq = no->esq;
    NoBicolor *noEsqDir = noEsq->dir;
    noEsq->dir = no;
    no->esq = noEsqDir;
    return noEsq;
}

static NoBicolor *rotacionarEsq(NoBicolor *no) {
    NoBicolor *noDir = no->dir;
    NoBicolor *noDirEsq = noDir->esq;
    noDir->esq = no;
    no->dir = noDirEsq;
    return noDir;
}

static NoBicolor *rotacionarDirEsq(NoBicolor *no) {
    no->dir = rotacionarDir(no->dir);
    return rotacionarEsq(no);
}

static NoBicolor *rotacionarEsqDir(NoBicolor *no) {
    no->esq = rotacionarEsq(no->esq);
    return rotacionarDir(no);
}

static void balancear(
    NoBicolor *bisavo,
    NoBicolor *avo,
    NoBicolor *pai,
    NoBicolor *atual
) {
    if (pai == NULL || !pai->vermelho) {
        return;
    }

    if (strcmp(pai->elemento.nome, avo->elemento.nome) > 0) {
        if (strcmp(atual->elemento.nome, pai->elemento.nome) > 0) {
            avo = rotacionarEsq(avo);
        } else {
            avo = rotacionarDirEsq(avo);
        }
    } else {
        if (strcmp(atual->elemento.nome, pai->elemento.nome) < 0) {
            avo = rotacionarDir(avo);
        } else {
            avo = rotacionarEsqDir(avo);
        }
    }

    if (bisavo == NULL) {
        raiz = avo;
    } else if (strcmp(avo->elemento.nome, bisavo->elemento.nome) < 0) {
        bisavo->esq = avo;
    } else {
        bisavo->dir = avo;
    }

    avo->vermelho = 0;
    if (avo->esq != NULL) {
        avo->esq->vermelho = 1;
    }
    if (avo->dir != NULL) {
        avo->dir->vermelho = 1;
    }
}

static void inserirRec(
    Restaurante elemento,
    NoBicolor *bisavo,
    NoBicolor *avo,
    NoBicolor *pai,
    NoBicolor *atual
) {
    if (atual == NULL) {
        NoBicolor *novo = novoNo(elemento, 1);
        if (strcmp(elemento.nome, pai->elemento.nome) < 0) {
            pai->esq = novo;
        } else if (strcmp(elemento.nome, pai->elemento.nome) > 0) {
            pai->dir = novo;
        } else {
            free(novo);
            return;
        }
        if (pai->vermelho) {
            balancear(bisavo, avo, pai, novo);
        }
        return;
    }

    if (
        atual->esq != NULL && atual->dir != NULL &&
        atual->esq->vermelho && atual->dir->vermelho
    ) {
        atual->vermelho = 1;
        atual->esq->vermelho = 0;
        atual->dir->vermelho = 0;
        if (atual == raiz) {
            atual->vermelho = 0;
        } else if (pai != NULL && pai->vermelho) {
            balancear(bisavo, avo, pai, atual);
        }
    }

    int cmp = strcmp(elemento.nome, atual->elemento.nome);
    if (cmp < 0) {
        inserirRec(elemento, avo, pai, atual, atual->esq);
    } else if (cmp > 0) {
        inserirRec(elemento, avo, pai, atual, atual->dir);
    }
}

static void inserir(Restaurante elemento) {
    if (raiz == NULL) {
        raiz = novoNo(elemento, 0);
    } else if (raiz->esq == NULL && raiz->dir == NULL) {
        if (strcmp(elemento.nome, raiz->elemento.nome) < 0) {
            raiz->esq = novoNo(elemento, 0);
        } else if (strcmp(elemento.nome, raiz->elemento.nome) > 0) {
            raiz->dir = novoNo(elemento, 0);
        }
    } else if (raiz->esq == NULL) {
        if (strcmp(elemento.nome, raiz->elemento.nome) < 0) {
            raiz->esq = novoNo(elemento, 0);
        } else if (strcmp(elemento.nome, raiz->dir->elemento.nome) < 0) {
            raiz->esq = novoNo(raiz->elemento, 0);
            raiz->elemento = elemento;
        } else if (strcmp(elemento.nome, raiz->dir->elemento.nome) > 0) {
            raiz->esq = novoNo(raiz->elemento, 0);
            raiz->elemento = raiz->dir->elemento;
            raiz->dir->elemento = elemento;
        }
        raiz->esq->vermelho = raiz->dir->vermelho = 0;
    } else if (raiz->dir == NULL) {
        if (strcmp(elemento.nome, raiz->elemento.nome) > 0) {
            raiz->dir = novoNo(elemento, 0);
        } else if (strcmp(elemento.nome, raiz->esq->elemento.nome) > 0) {
            raiz->dir = novoNo(raiz->elemento, 0);
            raiz->elemento = elemento;
        } else if (strcmp(elemento.nome, raiz->esq->elemento.nome) < 0) {
            raiz->dir = novoNo(raiz->elemento, 0);
            raiz->elemento = raiz->esq->elemento;
            raiz->esq->elemento = elemento;
        }
        raiz->esq->vermelho = raiz->dir->vermelho = 0;
    } else {
        inserirRec(elemento, NULL, NULL, NULL, raiz);
    }
    raiz->vermelho = 0;
}

static int pesquisar(const char *nome) {
    NoBicolor *atual = raiz;
    while (atual != NULL) {
        comparacoes++;
        int cmp = strcmp(nome, atual->elemento.nome);
        if (cmp == 0) {
            return 1;
        }
        if (cmp < 0) {
            printf(" esq");
            atual = atual->esq;
        } else {
            printf(" dir");
            atual = atual->dir;
        }
    }
    comparacoes++;
    return 0;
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

static void mostrarEmOrdem(NoBicolor *no) {
    if (no != NULL) {
        mostrarEmOrdem(no->esq);
        imprimirRestaurante(&no->elemento);
        mostrarEmOrdem(no->dir);
    }
}

static void liberar(NoBicolor *no) {
    if (no != NULL) {
        liberar(no->esq);
        liberar(no->dir);
        free(no);
    }
}

int main(void) {
    Base base;
    char linha[MAX_LINHA];
    clock_t inicio, fim;
    carregarBase(&base);

    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "-1") == 0) {
            break;
        }
        if (linha[0] != '\0') {
            Restaurante *restaurante = buscarPorId(&base, atoi(linha));
            if (restaurante != NULL) {
                inserir(*restaurante);
            }
        }
    }

    inicio = clock();
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "FIM") == 0) {
            break;
        }
        printf("raiz");
        printf(" %s\n", pesquisar(linha) ? "SIM" : "NAO");
    }
    fim = clock();

    mostrarEmOrdem(raiz);
    FILE *log = fopen(MATRICULA "_arvore_bicolor.txt", "w");
    if (log != NULL) {
        fprintf(
            log, "%s\t%ld\t%.6f", MATRICULA, comparacoes,
            (double) (fim - inicio) / CLOCKS_PER_SEC
        );
        fclose(log);
    }

    liberar(raiz);
    free(base.itens);
    return 0;
}
