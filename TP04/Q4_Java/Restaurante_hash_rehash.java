import java.io.*;
import java.util.*;

class DataQ4 {
    int ano, mes, dia;

    static DataQ4 parse(String valor) {
        String[] p = valor.split("-");
        DataQ4 data = new DataQ4();
        data.ano = Integer.parseInt(p[0]);
        data.mes = Integer.parseInt(p[1]);
        data.dia = Integer.parseInt(p[2]);
        return data;
    }

    String formatar() {
        return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
    }
}

class HoraQ4 {
    int hora, minuto;

    static HoraQ4 parse(String valor) {
        String[] p = valor.split(":");
        HoraQ4 hora = new HoraQ4();
        hora.hora = Integer.parseInt(p[0]);
        hora.minuto = Integer.parseInt(p[1]);
        return hora;
    }

    String formatar() {
        return String.format(Locale.US, "%02d:%02d", hora, minuto);
    }
}

class RestauranteQ4 {
    int id, capacidade, faixaPreco;
    String nome, cidade;
    double avaliacao;
    String[] tipos;
    HoraQ4 abertura, fechamento;
    DataQ4 dataAbertura;
    boolean aberto;

    static RestauranteQ4 parse(String linha) {
        String[] c = linha.split(",", -1);
        String[] h = c[7].split("-");
        RestauranteQ4 r = new RestauranteQ4();
        r.id = Integer.parseInt(c[0]);
        r.nome = c[1];
        r.cidade = c[2];
        r.capacidade = Integer.parseInt(c[3]);
        r.avaliacao = Double.parseDouble(c[4]);
        r.tipos = c[5].split(";");
        r.faixaPreco = c[6].length();
        r.abertura = HoraQ4.parse(h[0]);
        r.fechamento = HoraQ4.parse(h[1]);
        r.dataAbertura = DataQ4.parse(c[8]);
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

class BaseQ4 {
    ArrayList<RestauranteQ4> itens = new ArrayList<>();

    RestauranteQ4 buscarPorId(int id) {
        for (RestauranteQ4 restaurante : itens) {
            if (restaurante.id == id) {
                return restaurante;
            }
        }
        return null;
    }

    static BaseQ4 carregar() throws IOException {
        String[] caminhos = {
            "../restaurantes.csv", "restaurantes.csv", "./restaurantes.csv",
            "../../TP03/restaurantes.csv", "/tmp/restaurantes.csv"
        };
        IOException ultimoErro = null;
        for (String caminho : caminhos) {
            try (BufferedReader leitor = new BufferedReader(new FileReader(caminho))) {
                BaseQ4 base = new BaseQ4();
                leitor.readLine();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    base.itens.add(RestauranteQ4.parse(linha));
                }
                return base;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw new IOException("Nao foi possivel abrir restaurantes.csv", ultimoErro);
    }
}

class HashRehashQ4 {
    private static final int TAMANHO = 83;
    RestauranteQ4[] tabela = new RestauranteQ4[TAMANHO];
    long comparacoes;

    private int somaAscii(String nome) {
        int soma = 0;
        for (int i = 0; i < nome.length(); i++) {
            soma += nome.charAt(i);
        }
        return soma;
    }

    void inserir(RestauranteQ4 restaurante) {
        int soma = somaAscii(restaurante.nome);
        int posicao = soma % TAMANHO;
        if (tabela[posicao] == null) {
            tabela[posicao] = restaurante;
        } else {
            posicao = (soma + 1) % TAMANHO;
            if (tabela[posicao] == null) {
                tabela[posicao] = restaurante;
            } else {
                System.out.println(restaurante.nome);
            }
        }
    }

    int pesquisar(String nome) {
        int soma = somaAscii(nome);
        int posicao = soma % TAMANHO;
        comparacoes++;
        if (tabela[posicao] != null && tabela[posicao].nome.equals(nome)) {
            return posicao;
        }

        posicao = (soma + 1) % TAMANHO;
        comparacoes++;
        if (tabela[posicao] != null && tabela[posicao].nome.equals(nome)) {
            return posicao;
        }
        return -1;
    }
}

public class Restaurante_hash_rehash {
    private static final String MATRICULA = "844545";

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        BaseQ4 base = BaseQ4.carregar();
        HashRehashQ4 hash = new HashRehashQ4();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String linha = scanner.nextLine();
            if (linha.equals("-1")) {
                break;
            }
            if (!linha.isEmpty()) {
                RestauranteQ4 restaurante = base.buscarPorId(Integer.parseInt(linha));
                if (restaurante != null) {
                    hash.inserir(restaurante);
                }
            }
        }

        long inicio = System.nanoTime();
        while (scanner.hasNextLine()) {
            String nome = scanner.nextLine();
            if (nome.equals("FIM")) {
                break;
            }
            int posicao = hash.pesquisar(nome);
            if (posicao < 0) {
                System.out.println("-1");
            } else {
                System.out.println(posicao + " " + hash.tabela[posicao].formatar());
            }
        }
        long fim = System.nanoTime();

        try (PrintWriter log = new PrintWriter(new FileWriter(MATRICULA + "_hash_rehash.txt"))) {
            log.printf(Locale.US, "%s\t%d\t%.6f", MATRICULA, hash.comparacoes, (fim - inicio) / 1e9);
        }
        scanner.close();
    }
}
