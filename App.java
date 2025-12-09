import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class App {

    static boolean DIRECIONADO; // Variável global para tipo de grafo

    static void carregarCidades(Grafo<Cidade> g, HashMap<Integer, Cidade> cepCidades, String caminhoArquivo) throws Exception {
        String linha;
        try (BufferedReader br = Files.newBufferedReader(Paths.get(caminhoArquivo), StandardCharsets.UTF_8)) {
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                String nome = campos[0].trim();
                String estado = campos[1].trim();
                int cep = Integer.parseInt(campos[2].trim());
                Cidade cidade = new Cidade(nome, estado, cep);
                g.adicionarVertice(cidade);
                cepCidades.put(cep, cidade);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void carregarArestas(Grafo<Cidade> g, HashMap<Integer, Cidade> cepCidades, String caminhoArquivo, boolean direcionado) throws Exception {
        String linha;
        try (BufferedReader br = Files.newBufferedReader(Paths.get(caminhoArquivo), StandardCharsets.UTF_8)) {
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                int cepOrigem = Integer.parseInt(campos[0].trim());
                int cepDestino = Integer.parseInt(campos[1].trim());
                int peso = Integer.parseInt(campos[2].trim());
                Cidade origem = cepCidades.get(cepOrigem);
                Cidade destino = cepCidades.get(cepDestino);
                if (origem != null && destino != null) {
                    g.adicionarAresta(origem, destino, peso, direcionado);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static int menu() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== MENU ===");
        System.out.println("1. Adicionar Vértice");
        System.out.println("2. Adicionar Aresta (" + (DIRECIONADO ? "DIRECIONADO" : "NÃO DIRECIONADO") + ")");
        System.out.println("3. Mostrar Grafo");
        System.out.println("4. Verificar Alcance");
        System.out.println("5. Busca em Profundidade (DFS)");
        System.out.println("6. Busca em Largura (BFS)");
        System.out.println("7. Caminho mínimo (Dijkstra)");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
        int op = scanner.nextInt();
        return op;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        HashMap<Integer, Cidade> cepCidades = new HashMap<>();
        Grafo<Cidade> grafo = new Grafo<>();

        // === SOLICITAÇÃO DO TIPO DE GRAFO NO INÍCIO ===
        System.out.println("=== CONFIGURAÇÃO DO GRAFO ===");
        System.out.println("O grafo deve ser DIRECIONADO? (S/N)");
        String resposta = scanner.nextLine().toUpperCase().trim();
        DIRECIONADO = resposta.equals("S");
        System.out.println("✓ Grafo configurado como: " + (DIRECIONADO ? "DIRECIONADO" : "NÃO DIRECIONADO") + "\n");

        // Carregar dados usando o tipo de grafo definido
        carregarCidades(grafo, cepCidades, "grafoaula.csv");
        carregarArestas(grafo, cepCidades, "arestasaula.csv", DIRECIONADO);
        
        System.out.println("✓ Dados carregados com sucesso!");
        System.out.println("Total de cidades: " + cepCidades.size());

        int opcao;
        do {
            System.out.println("\n--- Pressione ENTER para continuar ---");
            scanner.nextLine(); // Limpa buffer
            opcao = menu();

            switch (opcao) {
                case 1:
                    System.out.println("Entre com nome, estado e cep da cidade:");
                    System.out.print("Nome: ");
                    String nomeCidade = scanner.nextLine();
                    System.out.print("Estado: ");
                    String estado = scanner.nextLine();
                    System.out.print("CEP: ");
                    int cep = scanner.nextInt();
                    Cidade novaCidade = new Cidade(nomeCidade, estado, cep);
                    if (grafo.adicionarVertice(novaCidade) == false) {
                        System.out.println(" Vértice já existente");
                    } else {
                        System.out.println(" Vértice adicionado");
                        cepCidades.put(cep, novaCidade);
                    }
                    break;

                case 2:
                    System.out.println("Digite o vértice de origem:(" + (DIRECIONADO ? "DIRECIONADO" : "NÃO DIRECIONADO") + ") ---");
                    System.out.print("CEP origem: ");
                    int cepOrigem = scanner.nextInt();
                    Cidade origem = cepCidades.get(cepOrigem);
                    if (origem == null) {
                        System.out.println("  origem não encontrada");
                        break;
                    }
                    System.out.println("Origem: " + origem);
                    
                    System.out.print("CEP destino: ");
                    int cepDestino = scanner.nextInt();
                    Cidade destino = cepCidades.get(cepDestino);
                    if (destino == null) {
                        System.out.println(" Cidade de destino não encontrada");
                        break;
                    }
                    System.out.println("Destino: " + destino);
                    
                    System.out.print("Peso: ");
                    int peso = scanner.nextInt();
                    if (grafo.adicionarAresta(origem, destino, peso, DIRECIONADO)) {
                        System.out.println(" Aresta adicionada com sucesso");
                    } else {
                        System.out.println(" Erro ao adicionar aresta");
                    }
                    break;

                case 3:
                    System.out.println("\n--- Grafo ---");
                    grafo.mostrarGrafo();
                    break;

                case 4:
                    System.out.println("Digite o vértice de origem:");
                    System.out.print("CEP origem: ");
                    cepOrigem = scanner.nextInt();
                    origem = cepCidades.get(cepOrigem);
                    if (origem == null) {
                        System.out.println(" Cidade não encontrada");
                        break;
                    }
                    System.out.println("Origem: " + origem);
                    
                    System.out.print("CEP destino: ");
                    cepDestino = scanner.nextInt();
                    destino = cepCidades.get(cepDestino);
                    if (destino == null) {
                        System.out.println(" Cidade não encontrada");
                        break;
                    }
                    System.out.println("Destino: " + destino);
                    
                    if (grafo.alcance(origem, destino)) {
                        System.out.println(" Existe caminho :)");
                    } else {
                        System.out.println(" Não existe caminho :(");
                    }
                    break;

                case 5:
                    System.out.println("Digite o vértice de origem para DFS:");
                    System.out.print("CEP origem: ");
                    cepOrigem = scanner.nextInt();
                    origem = cepCidades.get(cepOrigem);
                    if (origem != null) {
                        System.out.println("Origem: " + origem);
                        System.out.println("*** Percurso DFS ***");
                        System.out.println(grafo.buscaProfundidadeDFS(origem));
                    } else {
                        System.out.println(" Cidade não encontrada");
                    }
                    break;

                case 6:
                    System.out.println("Busca em Largura (BFS) ");
                    System.out.print("CEP origem: ");
                    cepOrigem = scanner.nextInt();
                    origem = cepCidades.get(cepOrigem);
                    if (origem != null) {
                        System.out.println("Origem: " + origem);
                        System.out.println("*** Percurso BFS ***");
                        System.out.println(grafo.explorarLarguraBFS(origem));
                    } else {
                        System.out.println(" Cidade não encontrada");
                    }
                    break;

                case 7:
                    System.out.println(" Caminho Mínimo  ");
                    System.out.print("CEP origem: ");
                    cepOrigem = scanner.nextInt();
                    origem = cepCidades.get(cepOrigem);
                    if (origem == null) {
                        System.out.println(" Cidade de origem não encontrada");
                        break;
                    }
                    System.out.println("Origem: " + origem);
                    
                    System.out.print("CEP destino: ");
                    cepDestino = scanner.nextInt();
                    destino = cepCidades.get(cepDestino);
                    if (destino == null) {
                        System.out.println(" Cidade de destino não encontrada");
                        break;
                    }
                    System.out.println("Destino: " + destino);
                    
                    List<Cidade> caminho = grafo.dijkstra(origem, destino);
                    System.out.println("*** Caminho ***");
                    System.out.println(caminho != null ? caminho : "Sem caminho");
                    break;

                case 0:
                    System.out.println("\n Saindo...");
                    break;

               
            }
        } while (opcao != 0);

        scanner.close();
    }
}
