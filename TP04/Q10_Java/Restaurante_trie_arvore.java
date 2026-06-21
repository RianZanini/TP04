import java.io.*;
import java.util.*;

class DataQ10 {
    int ano, mes, dia;

    static DataQ10 parse(String valor) {
        String[] p = valor.split("-");
        DataQ10 data = new DataQ10();
        data.ano = Integer.parseInt(p[0]);
        data.mes = Integer.parseInt(p[1]);
        data.dia = Integer.parseInt(p[2]);
        return data;
    }

    String formatar() {
        return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
    }
}

class HoraQ10 {
    int hora, minuto;

    static HoraQ10 parse(String valor) {
        String[] p = valor.split(":");
        HoraQ10 hora = new HoraQ10();
        hora.hora = Integer.parseInt(p[0]);
        hora.minuto = Integer.parseInt(p[1]);
        return hora;
    }

    String formatar() {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}

class RestauranteQ10 {
    int id, capacidade, faixaPreco;
    String nome, cidade;
    double avaliacao;
    String[] tipos;
    HoraQ10 abertura, fechamento;
    DataQ10 dataAbertura;
    boolean aberto;

    static RestauranteQ10 parse(String linha) {
        String[] c = linha.split(",", -1);
        String[] h = c[7].split("-");
        RestauranteQ10 r = new RestauranteQ10();
        r.id = Integer.parseInt(c[0]);
        r.nome = c[1];
        r.cidade = c[2];
        r.capacidade = Integer.parseInt(c[3]);
        r.avaliacao = Double.parseDouble(c[4]);
        r.tipos = c[5].split(";");
        r.faixaPreco = c[6].length();
        r.abertura = HoraQ10.parse(h[0]);
        r.fechamento = HoraQ10.parse(h[1]);
        r.dataAbertura = DataQ10.parse(c[8]);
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

class BaseQ10 {
    ArrayList<RestauranteQ10> itens = new ArrayList<>();

    RestauranteQ10 buscarPorId(int id) {
        for (RestauranteQ10 restaurante : itens) {
            if (restaurante.id == id) {
                return restaurante;
            }
        }
        return null;
    }

    static BaseQ10 carregar() throws IOException {
        String[] caminhos = {
            "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
            "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
        };
        IOException ultimoErro = null;
        for (String caminho : caminhos) {
            try (BufferedReader leitor = new BufferedReader(new FileReader(caminho))) {
                BaseQ10 base = new BaseQ10();
                leitor.readLine();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    base.itens.add(RestauranteQ10.parse(linha));
                }
                return base;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw new IOException("Nao foi possivel abrir restaurantes.csv", ultimoErro);
    }
}

class NoTrieQ10 {
    NoCaractereQ10 filhos;
    RestauranteQ10 restaurante;
}

class NoCaractereQ10 {
    char caractere;
    NoTrieQ10 filho = new NoTrieQ10();
    NoCaractereQ10 esq, dir;

    NoCaractereQ10(char caractere) {
        this.caractere = caractere;
    }
}

class TrieArvoreQ10 {
    private final NoTrieQ10 raiz = new NoTrieQ10();
    long comparacoes;

    private NoCaractereQ10 inserirCaractere(NoCaractereQ10 no, char caractere) {
        if (no == null) {
            return new NoCaractereQ10(caractere);
        }
        if (caractere < no.caractere) {
            no.esq = inserirCaractere(no.esq, caractere);
        } else if (caractere > no.caractere) {
            no.dir = inserirCaractere(no.dir, caractere);
        }
        return no;
    }

    private NoTrieQ10 buscarFilhoSemContar(NoCaractereQ10 no, char caractere) {
        while (no != null) {
            if (caractere == no.caractere) {
                return no.filho;
            }
            no = caractere < no.caractere ? no.esq : no.dir;
        }
        return null;
    }

    private NoTrieQ10 buscarFilho(NoCaractereQ10 no, char caractere) {
        while (no != null) {
            comparacoes++;
            if (caractere == no.caractere) {
                return no.filho;
            }
            no = caractere < no.caractere ? no.esq : no.dir;
        }
        return null;
    }

    void inserir(RestauranteQ10 restaurante) {
        NoTrieQ10 atual = raiz;
        for (int i = 0; i < restaurante.nome.length(); i++) {
            char caractere = restaurante.nome.charAt(i);
            NoTrieQ10 proximo = buscarFilhoSemContar(atual.filhos, caractere);
            if (proximo == null) {
                atual.filhos = inserirCaractere(atual.filhos, caractere);
                proximo = buscarFilhoSemContar(atual.filhos, caractere);
            }
            atual = proximo;
        }
        atual.restaurante = restaurante;
    }

    RestauranteQ10 pesquisar(String nome, StringBuilder caminho) {
        NoTrieQ10 atual = raiz;
        for (int i = 0; i < nome.length(); i++) {
            NoTrieQ10 proximo = buscarFilho(atual.filhos, nome.charAt(i));
            if (proximo == null) {
                return null;
            }
            caminho.append(nome.charAt(i)).append(' ');
            atual = proximo;
        }
        comparacoes++;
        return atual.restaurante;
    }
}

public class Restaurante_trie_arvore {
    private static final String MATRICULA = "844545";

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BaseQ10 base = BaseQ10.carregar();
        TrieArvoreQ10 trie = new TrieArvoreQ10();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String linha = scanner.nextLine();
            if (linha.equals("-1")) {
                break;
            }
            if (!linha.isEmpty()) {
                RestauranteQ10 restaurante = base.buscarPorId(Integer.parseInt(linha));
                if (restaurante != null) {
                    trie.inserir(restaurante);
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
            RestauranteQ10 encontrado = trie.pesquisar(nome, caminho);
            if (encontrado == null) {
                System.out.println(caminho + "NAO");
            } else {
                System.out.println(caminho + "SIM " + encontrado.formatar());
            }
        }
        long fim = System.nanoTime();

        try (PrintWriter log = new PrintWriter(new FileWriter(MATRICULA + "_arvore_trie_arvore.txt"))) {
            log.printf(Locale.US, "%s\t%d\t%.6f", MATRICULA, trie.comparacoes, (fim - inicio) / 1e9);
        }
        scanner.close();
    }
}
