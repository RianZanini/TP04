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

typedef struct NoTrieLista NoTrieLista;

typedef struct FilhoTrie {
    unsigned char caractere;
    NoTrieLista *no;
    struct FilhoTrie *prox;
} FilhoTrie;

struct NoTrieLista {
    FilhoTrie *filhos;
    Restaurante *restaurante;
};

typedef struct {
    NoTrieLista *raiz;
    long comparacoes;
} TrieLista;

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

static NoTrieLista *novoNoTrie(void) {
    NoTrieLista *no = (NoTrieLista *) malloc(sizeof(NoTrieLista));
    if (no == NULL) {
        exit(1);
    }
    no->filhos = NULL;
    no->restaurante = NULL;
    return no;
}

static NoTrieLista *obterOuCriarFilho(NoTrieLista *no, unsigned char caractere) {
    for (FilhoTrie *filho = no->filhos; filho != NULL; filho = filho->prox) {
        if (filho->caractere == caractere) {
            return filho->no;
        }
    }

    FilhoTrie *novo = (FilhoTrie *) malloc(sizeof(FilhoTrie));
    if (novo == NULL) {
        exit(1);
    }
    novo->caractere = caractere;
    novo->no = novoNoTrie();
    novo->prox = no->filhos;
    no->filhos = novo;
    return novo->no;
}

static NoTrieLista *buscarFilho(
    TrieLista *trie,
    NoTrieLista *no,
    unsigned char caractere
) {
    for (FilhoTrie *filho = no->filhos; filho != NULL; filho = filho->prox) {
        trie->comparacoes++;
        if (filho->caractere == caractere) {
            return filho->no;
        }
    }
    return NULL;
}

static void inserir(TrieLista *trie, Restaurante *restaurante) {
    NoTrieLista *atual = trie->raiz;
    for (int i = 0; restaurante->nome[i] != '\0'; i++) {
        atual = obterOuCriarFilho(atual, (unsigned char) restaurante->nome[i]);
    }
    atual->restaurante = restaurante;
}

static Restaurante *pesquisar(TrieLista *trie, const char *nome) {
    NoTrieLista *atual = trie->raiz;
    for (int i = 0; nome[i] != '\0'; i++) {
        NoTrieLista *proximo = buscarFilho(trie, atual, (unsigned char) nome[i]);
        if (proximo == NULL) {
            return NULL;
        }
        printf("%c ", nome[i]);
        atual = proximo;
    }
    trie->comparacoes++;
    return atual->restaurante;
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

static void liberarTrie(NoTrieLista *no) {
    if (no != NULL) {
        FilhoTrie *filho = no->filhos;
        while (filho != NULL) {
            FilhoTrie *proximo = filho->prox;
            liberarTrie(filho->no);
            free(filho);
            filho = proximo;
        }
        free(no);
    }
}

int main(void) {
    Base base;
    TrieLista trie;
    char linha[MAX_LINHA];
    clock_t inicio, fim;
    carregarBase(&base);
    trie.raiz = novoNoTrie();
    trie.comparacoes = 0;

    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "-1") == 0) {
            break;
        }
        if (linha[0] != '\0') {
            Restaurante *restaurante = buscarPorId(&base, atoi(linha));
            if (restaurante != NULL) {
                inserir(&trie, restaurante);
            }
        }
    }

    inicio = clock();
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebra(linha);
        if (strcmp(linha, "FIM") == 0) {
            break;
        }
        Restaurante *encontrado = pesquisar(&trie, linha);
        if (encontrado == NULL) {
            puts("NAO");
        } else {
            printf("SIM ");
            imprimirRestaurante(encontrado);
        }
    }
    fim = clock();

    FILE *log = fopen(MATRICULA "_arvore_trie_lista.txt", "w");
    if (log != NULL) {
        fprintf(
            log, "%s\t%ld\t%.6f", MATRICULA, trie.comparacoes,
            (double) (fim - inicio) / CLOCKS_PER_SEC
        );
        fclose(log);
    }

    liberarTrie(trie.raiz);
    free(base.itens);
    return 0;
}
