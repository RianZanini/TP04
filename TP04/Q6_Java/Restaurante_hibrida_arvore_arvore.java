import java.io.*;
import java.util.*;

class DataQ6 {
    int ano, mes, dia;

    static DataQ6 parse(String valor) {
        String[] p = valor.split("-");
        DataQ6 data = new DataQ6();
        data.ano = Integer.parseInt(p[0]);
        data.mes = Integer.parseInt(p[1]);
        data.dia = Integer.parseInt(p[2]);
        return data;
    }

    String formatar() {
        return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
    }
}

class HoraQ6 {
    int hora, minuto;

    static HoraQ6 parse(String valor) {
        String[] p = valor.split(":");
        HoraQ6 hora = new HoraQ6();
        hora.hora = Integer.parseInt(p[0]);
        hora.minuto = Integer.parseInt(p[1]);
        return hora;
    }

    String formatar() {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}

class RestauranteQ6 {
    int id, capacidade, faixaPreco;
    String nome, cidade;
    double avaliacao;
    String[] tipos;
    HoraQ6 abertura, fechamento;
    DataQ6 dataAbertura;
    boolean aberto;

    static RestauranteQ6 parse(String linha) {
        String[] c = linha.split(",", -1);
        String[] h = c[7].split("-");
        RestauranteQ6 r = new RestauranteQ6();
        r.id = Integer.parseInt(c[0]);
        r.nome = c[1];
        r.cidade = c[2];
        r.capacidade = Integer.parseInt(c[3]);
        r.avaliacao = Double.parseDouble(c[4]);
        r.tipos = c[5].split(";");
        r.faixaPreco = c[6].length();
        r.abertura = HoraQ6.parse(h[0]);
        r.fechamento = HoraQ6.parse(h[1]);
        r.dataAbertura = DataQ6.parse(c[8]);
        r.aberto = Boolean.parseBoolean(c[9]);
        return r;
    }

    String formatar() {
        return String.format(
            Locale.US,
            "[%d ## %s ## %s ## %d ## %.1f ## [%s] ## %s ## %s-%s ## %s ## %b]",
            id, nome, cidade, capacidade, avaliacao, String.join(",", tipos),
            "$".repeat(faixaPreco), abertura.formatar(), fechamento.formatar(),
            dataAbertura.formatar(), aberto
        );
    }
}

class BaseQ6 {
    ArrayList<RestauranteQ6> itens = new ArrayList<>();

    RestauranteQ6 buscarPorId(int id) {
        for (RestauranteQ6 restaurante : itens) {
            if (restaurante.id == id) {
                return restaurante;
            }
        }
        return null;
    }

    static BaseQ6 carregar() throws IOException {
        String[] caminhos = {
            "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
            "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
        };
        IOException ultimoErro = null;
        for (String caminho : caminhos) {
            try (BufferedReader leitor = new BufferedReader(new FileReader(caminho))) {
                BaseQ6 base = new BaseQ6();
                leitor.readLine();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    base.itens.add(RestauranteQ6.parse(linha));
                }
                return base;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw new IOException("Nao foi possivel abrir restaurantes.csv", ultimoErro);
    }
}

class NoAVLQ6 {
    RestauranteQ6 elemento;
    NoAVLQ6 esq, dir;
    int altura = 1;

    NoAVLQ6(RestauranteQ6 elemento) {
        this.elemento = elemento;
    }
}

class AVLQ6 {
    NoAVLQ6 raiz;
    long comparacoes;

    private int altura(NoAVLQ6 no) {
        return no == null ? 0 : no.altura;
    }

    private void atualizar(NoAVLQ6 no) {
        no.altura = 1 + Math.max(altura(no.esq), altura(no.dir));
    }

    private int fator(NoAVLQ6 no) {
        return altura(no.dir) - altura(no.esq);
    }

    private NoAVLQ6 rotacionarEsq(NoAVLQ6 no) {
        NoAVLQ6 novaRaiz = no.dir;
        no.dir = novaRaiz.esq;
        novaRaiz.esq = no;
        atualizar(no);
        atualizar(novaRaiz);
        return novaRaiz;
    }

    private NoAVLQ6 rotacionarDir(NoAVLQ6 no) {
        NoAVLQ6 novaRaiz = no.esq;
        no.esq = novaRaiz.dir;
        novaRaiz.dir = no;
        atualizar(no);
        atualizar(novaRaiz);
        return novaRaiz;
    }

    void inserir(RestauranteQ6 restaurante) {
        raiz = inserir(raiz, restaurante);
    }

    private NoAVLQ6 inserir(NoAVLQ6 no, RestauranteQ6 restaurante) {
        if (no == null) {
            return new NoAVLQ6(restaurante);
        }

        int cmp = restaurante.nome.compareTo(no.elemento.nome);
        if (cmp < 0) {
            no.esq = inserir(no.esq, restaurante);
        } else if (cmp > 0) {
            no.dir = inserir(no.dir, restaurante);
        } else {
            return no;
        }

        atualizar(no);
        if (fator(no) == 2) {
            if (fator(no.dir) < 0) {
                no.dir = rotacionarDir(no.dir);
            }
            return rotacionarEsq(no);
        }
        if (fator(no) == -2) {
            if (fator(no.esq) > 0) {
                no.esq = rotacionarEsq(no.esq);
            }
            return rotacionarDir(no);
        }
        return no;
    }

    RestauranteQ6 pesquisar(String nome, StringBuilder caminho) {
        adicionarToken(caminho, "raiz");
        NoAVLQ6 atual = raiz;
        while (atual != null) {
            comparacoes++;
            int cmp = nome.compareTo(atual.elemento.nome);
            if (cmp == 0) {
                return atual.elemento;
            }
            if (cmp < 0) {
                adicionarToken(caminho, "esq");
                atual = atual.esq;
            } else {
                adicionarToken(caminho, "dir");
                atual = atual.dir;
            }
        }
        comparacoes++;
        return null;
    }

    private void adicionarToken(StringBuilder caminho, String token) {
        if (caminho.length() > 0) {
            caminho.append(' ');
        }
        caminho.append(token);
    }
}

class NoExternoQ6 {
    int chave;
    AVLQ6 arvore = new AVLQ6();
    NoExternoQ6 esq, dir;

    NoExternoQ6(int chave) {
        this.chave = chave;
    }
}

class ArvoreDeArvoresQ6 {
    NoExternoQ6 raiz;
    long comparacoes;

    void inserir(RestauranteQ6 restaurante) {
        raiz = inserir(raiz, restaurante.capacidade % 15, restaurante);
    }

    private NoExternoQ6 inserir(NoExternoQ6 no, int chave, RestauranteQ6 restaurante) {
        if (no == null) {
            no = new NoExternoQ6(chave);
            no.arvore.inserir(restaurante);
        } else if (chave < no.chave) {
            no.esq = inserir(no.esq, chave, restaurante);
        } else if (chave > no.chave) {
            no.dir = inserir(no.dir, chave, restaurante);
        } else {
            no.arvore.inserir(restaurante);
        }
        return no;
    }

    RestauranteQ6 pesquisar(String nome, StringBuilder caminho) {
        caminho.append("RAIZ");
        return pesquisar(nome, raiz, caminho);
    }

    private RestauranteQ6 pesquisar(String nome, NoExternoQ6 no, StringBuilder caminho) {
        if (no == null) {
            return null;
        }

        comparacoes++;
        RestauranteQ6 encontrado = no.arvore.pesquisar(nome, caminho);
        comparacoes += no.arvore.comparacoes;
        no.arvore.comparacoes = 0;
        if (encontrado != null) {
            return encontrado;
        }

        adicionarToken(caminho, "ESQ");
        encontrado = pesquisar(nome, no.esq, caminho);
        if (encontrado != null) {
            return encontrado;
        }

        adicionarToken(caminho, "DIR");
        return pesquisar(nome, no.dir, caminho);
    }

    private void adicionarToken(StringBuilder caminho, String token) {
        if (caminho.length() > 0) {
            caminho.append(' ');
        }
        caminho.append(token);
    }
}

public class Restaurante_hibrida_arvore_arvore {
    private static final String MATRICULA = "844545";

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BaseQ6 base = BaseQ6.carregar();
        ArvoreDeArvoresQ6 estrutura = new ArvoreDeArvoresQ6();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String linha = scanner.nextLine();
            if (linha.equals("-1")) {
                break;
            }
            if (!linha.isEmpty()) {
                RestauranteQ6 restaurante = base.buscarPorId(Integer.parseInt(linha));
                if (restaurante != null) {
                    estrutura.inserir(restaurante);
                }
            }
        }

        long inicio = System.nanoTime();
        while (scanner.hasNextLine()) {
            String nome = scanner.nextLine();
            if (nome.equals("FIM")) {
                break;
            }
            StringBuilder caminho = new StringBuilder();
            RestauranteQ6 encontrado = estrutura.pesquisar(nome, caminho);
            if (encontrado == null) {
                System.out.println(caminho + " NAO");
            } else {
                System.out.println(caminho + " SIM " + encontrado.formatar());
            }
        }
        long fim = System.nanoTime();

        try (PrintWriter log = new PrintWriter(new FileWriter(MATRICULA + "_hibrida_arvore_arvore.txt"))) {
            log.printf(
                Locale.US, "%s\t%d\t%.6f", MATRICULA, estrutura.comparacoes,
                (fim - inicio) / 1e9
            );
        }
        scanner.close();
    }
}
