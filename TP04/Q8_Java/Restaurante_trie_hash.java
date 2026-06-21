import java.io.*;
import java.util.*;

class DataQ8 {
    int ano, mes, dia;

    static DataQ8 parse(String valor) {
        String[] p = valor.split("-");
        DataQ8 data = new DataQ8();
        data.ano = Integer.parseInt(p[0]);
        data.mes = Integer.parseInt(p[1]);
        data.dia = Integer.parseInt(p[2]);
        return data;
    }

    String formatar() {
        return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
    }
}

class HoraQ8 {
    int hora, minuto;

    static HoraQ8 parse(String valor) {
        String[] p = valor.split(":");
        HoraQ8 hora = new HoraQ8();
        hora.hora = Integer.parseInt(p[0]);
        hora.minuto = Integer.parseInt(p[1]);
        return hora;
    }

    String formatar() {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}

class RestauranteQ8 {
    int id, capacidade, faixaPreco;
    String nome, cidade;
    double avaliacao;
    String[] tipos;
    HoraQ8 abertura, fechamento;
    DataQ8 dataAbertura;
    boolean aberto;

    static RestauranteQ8 parse(String linha) {
        String[] c = linha.split(",", -1);
        String[] h = c[7].split("-");
        RestauranteQ8 r = new RestauranteQ8();
        r.id = Integer.parseInt(c[0]);
        r.nome = c[1];
        r.cidade = c[2];
        r.capacidade = Integer.parseInt(c[3]);
        r.avaliacao = Double.parseDouble(c[4]);
        r.tipos = c[5].split(";");
        r.faixaPreco = c[6].length();
        r.abertura = HoraQ8.parse(h[0]);
        r.fechamento = HoraQ8.parse(h[1]);
        r.dataAbertura = DataQ8.parse(c[8]);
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

class BaseQ8 {
    ArrayList<RestauranteQ8> itens = new ArrayList<>();

    RestauranteQ8 buscarPorId(int id) {
        for (RestauranteQ8 restaurante : itens) {
            if (restaurante.id == id) {
                return restaurante;
            }
        }
        return null;
    }

    static BaseQ8 carregar() throws IOException {
        String[] caminhos = {
            "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
            "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
        };
        IOException ultimoErro = null;
        for (String caminho : caminhos) {
            try (BufferedReader leitor = new BufferedReader(new FileReader(caminho))) {
                BaseQ8 base = new BaseQ8();
                leitor.readLine();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    base.itens.add(RestauranteQ8.parse(linha));
                }
                return base;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw new IOException("Nao foi possivel abrir restaurantes.csv", ultimoErro);
    }
}

class NoTrieHashQ8 {
    HashMap<Character, NoTrieHashQ8> filhos = new HashMap<>();
    RestauranteQ8 restaurante;
}

class TrieHashQ8 {
    private final NoTrieHashQ8 raiz = new NoTrieHashQ8();
    long comparacoes;

    void inserir(RestauranteQ8 restaurante) {
        NoTrieHashQ8 atual = raiz;
        for (int i = 0; i < restaurante.nome.length(); i++) {
            char caractere = restaurante.nome.charAt(i);
            atual = atual.filhos.computeIfAbsent(caractere, chave -> new NoTrieHashQ8());
        }
        atual.restaurante = restaurante;
    }

    RestauranteQ8 pesquisar(String nome, StringBuilder caminho) {
        NoTrieHashQ8 atual = raiz;
        for (int i = 0; i < nome.length(); i++) {
            comparacoes++;
            NoTrieHashQ8 proximo = atual.filhos.get(nome.charAt(i));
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

public class Restaurante_trie_hash {
    private static final String MATRICULA = "844545";

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BaseQ8 base = BaseQ8.carregar();
        TrieHashQ8 trie = new TrieHashQ8();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String linha = scanner.nextLine();
            if (linha.equals("-1")) {
                break;
            }
            if (!linha.isEmpty()) {
                RestauranteQ8 restaurante = base.buscarPorId(Integer.parseInt(linha));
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
            RestauranteQ8 encontrado = trie.pesquisar(nome, caminho);
            if (encontrado == null) {
                System.out.println(caminho + "NAO");
            } else {
                System.out.println(caminho + "SIM " + encontrado.formatar());
            }
        }
        long fim = System.nanoTime();

        try (PrintWriter log = new PrintWriter(new FileWriter(MATRICULA + "_arvore_trie_hash.txt"))) {
            log.printf(Locale.US, "%s\t%d\t%.6f", MATRICULA, trie.comparacoes, (fim - inicio) / 1e9);
        }
        scanner.close();
    }
}
