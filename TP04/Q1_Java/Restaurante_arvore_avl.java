import java.io.*;
import java.util.*;

class DataQ1 {
    int ano, mes, dia;

    DataQ1(int ano, int mes, int dia) {
        this.ano = ano;
        this.mes = mes;
        this.dia = dia;
    }

    static DataQ1 parse(String valor) {
        String[] partes = valor.split("-");
        return new DataQ1(
            Integer.parseInt(partes[0]),
            Integer.parseInt(partes[1]),
            Integer.parseInt(partes[2])
        );
    }

    String formatar() {
        return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
    }
}

class HoraQ1 {
    int hora, minuto;

    HoraQ1(int hora, int minuto) {
        this.hora = hora;
        this.minuto = minuto;
    }

    static HoraQ1 parse(String valor) {
        String[] partes = valor.split(":");
        return new HoraQ1(Integer.parseInt(partes[0]), Integer.parseInt(partes[1]));
    }

    String formatar() {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}

class RestauranteQ1 {
    int id, capacidade, faixaPreco;
    String nome, cidade;
    double avaliacao;
    String[] tipos;
    HoraQ1 abertura, fechamento;
    DataQ1 dataAbertura;
    boolean aberto;

    static RestauranteQ1 parse(String linha) {
        String[] campos = linha.split(",", -1);
        String[] horario = campos[7].split("-");
        RestauranteQ1 r = new RestauranteQ1();
        r.id = Integer.parseInt(campos[0]);
        r.nome = campos[1];
        r.cidade = campos[2];
        r.capacidade = Integer.parseInt(campos[3]);
        r.avaliacao = Double.parseDouble(campos[4]);
        r.tipos = campos[5].split(";");
        r.faixaPreco = campos[6].length();
        r.abertura = HoraQ1.parse(horario[0]);
        r.fechamento = HoraQ1.parse(horario[1]);
        r.dataAbertura = DataQ1.parse(campos[8]);
        r.aberto = Boolean.parseBoolean(campos[9]);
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

class BaseQ1 {
    private final ArrayList<RestauranteQ1> restaurantes = new ArrayList<>();

    RestauranteQ1 buscarPorId(int id) {
        for (RestauranteQ1 restaurante : restaurantes) {
            if (restaurante.id == id) {
                return restaurante;
            }
        }
        return null;
    }

    static BaseQ1 carregar() throws IOException {
        String[] caminhos = {
            "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
            "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
        };
        IOException ultimoErro = null;

        for (String caminho : caminhos) {
            try (BufferedReader leitor = new BufferedReader(new FileReader(caminho))) {
                BaseQ1 base = new BaseQ1();
                leitor.readLine();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    base.restaurantes.add(RestauranteQ1.parse(linha));
                }
                return base;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw new IOException("Nao foi possivel abrir restaurantes.csv", ultimoErro);
    }
}

class NoAVLQ1 {
    RestauranteQ1 elemento;
    NoAVLQ1 esq, dir;
    int altura;

    NoAVLQ1(RestauranteQ1 elemento) {
        this.elemento = elemento;
        this.altura = 1;
    }
}

class ArvoreAVLQ1 {
    private NoAVLQ1 raiz;
    long comparacoes;

    private int altura(NoAVLQ1 no) {
        return no == null ? 0 : no.altura;
    }

    private void atualizarAltura(NoAVLQ1 no) {
        no.altura = 1 + Math.max(altura(no.esq), altura(no.dir));
    }

    private int fator(NoAVLQ1 no) {
        return altura(no.dir) - altura(no.esq);
    }

    private NoAVLQ1 rotacionarEsq(NoAVLQ1 no) {
        NoAVLQ1 novaRaiz = no.dir;
        NoAVLQ1 transferido = novaRaiz.esq;
        novaRaiz.esq = no;
        no.dir = transferido;
        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    private NoAVLQ1 rotacionarDir(NoAVLQ1 no) {
        NoAVLQ1 novaRaiz = no.esq;
        NoAVLQ1 transferido = novaRaiz.dir;
        novaRaiz.dir = no;
        no.esq = transferido;
        atualizarAltura(no);
        atualizarAltura(novaRaiz);
        return novaRaiz;
    }

    void inserir(RestauranteQ1 restaurante) {
        raiz = inserir(raiz, restaurante);
    }

    private NoAVLQ1 inserir(NoAVLQ1 no, RestauranteQ1 restaurante) {
        if (no == null) {
            return new NoAVLQ1(restaurante);
        }

        int cmp = restaurante.nome.compareTo(no.elemento.nome);
        if (cmp < 0) {
            no.esq = inserir(no.esq, restaurante);
        } else if (cmp > 0) {
            no.dir = inserir(no.dir, restaurante);
        } else {
            return no;
        }

        atualizarAltura(no);
        int balanceamento = fator(no);

        if (balanceamento == 2) {
            if (fator(no.dir) < 0) {
                no.dir = rotacionarDir(no.dir);
            }
            return rotacionarEsq(no);
        }
        if (balanceamento == -2) {
            if (fator(no.esq) > 0) {
                no.esq = rotacionarEsq(no.esq);
            }
            return rotacionarDir(no);
        }
        return no;
    }

    boolean pesquisar(String nome, StringBuilder caminho) {
        caminho.append("raiz");
        NoAVLQ1 atual = raiz;
        while (atual != null) {
            comparacoes++;
            int cmp = nome.compareTo(atual.elemento.nome);
            if (cmp == 0) {
                return true;
            }
            if (cmp < 0) {
                caminho.append(" esq");
                atual = atual.esq;
            } else {
                caminho.append(" dir");
                atual = atual.dir;
            }
        }
        comparacoes++;
        return false;
    }

    void mostrarEmOrdem() {
        mostrarEmOrdem(raiz);
    }

    private void mostrarEmOrdem(NoAVLQ1 no) {
        if (no != null) {
            mostrarEmOrdem(no.esq);
            System.out.println(no.elemento.formatar());
            mostrarEmOrdem(no.dir);
        }
    }
}

public class Restaurante_arvore_avl {
    private static final String MATRICULA = "844545";

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BaseQ1 base = BaseQ1.carregar();
        ArvoreAVLQ1 arvore = new ArvoreAVLQ1();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String linha = scanner.nextLine();
            if (linha.equals("-1")) {
                break;
            }
            if (!linha.isEmpty()) {
                RestauranteQ1 restaurante = base.buscarPorId(Integer.parseInt(linha));
                if (restaurante != null) {
                    arvore.inserir(restaurante);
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
            boolean encontrado = arvore.pesquisar(nome, caminho);
            System.out.println(caminho + " " + (encontrado ? "SIM" : "NAO"));
        }
        long fim = System.nanoTime();

        arvore.mostrarEmOrdem();
        try (PrintWriter log = new PrintWriter(new FileWriter(MATRICULA + "_arvore_avl.txt"))) {
            log.printf(Locale.US, "%s\t%d\t%.6f", MATRICULA, arvore.comparacoes, (fim - inicio) / 1e9);
        }
        scanner.close();
    }
}
