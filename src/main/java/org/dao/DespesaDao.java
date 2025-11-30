package org.dao;

import org.model.Despesa;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DespesaDao {

    private static final Path CAMINHO = Paths.get("despesas.csv");

    public DespesaDao() {
        try {
            if (!Files.exists(CAMINHO)) {
                Files.createFile(CAMINHO);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Gera um novo ID lendo o último ID do arquivo **/
    private int gerarNovoId() {
        int maior = 0;
        List<Despesa> despesas = listarDespesas();
        for (Despesa d : despesas) {
            if (d.getId() > maior)
                maior = d.getId();
        }
        return maior + 1;
    }

    /** Salvar nova despesa **/
    public void salvarDespesa(Despesa despesa) {
        try (BufferedWriter writer = Files.newBufferedWriter(CAMINHO, StandardOpenOption.APPEND)) {

            if (despesa.getId() == 0)
                despesa.setId(gerarNovoId());

            writer.write(despesa.getId() + "," +
                    despesa.getDescricao() + "," +
                    despesa.getValor() + "," +
                    despesa.getData() + "," +
                    despesa.getCategoria());
            writer.newLine();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Listar todas as despesas **/
    public List<Despesa> listarDespesas() {
        List<Despesa> lista = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(CAMINHO)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] dados = linha.split(",");
                if (dados.length == 5) {
                    Despesa d = new Despesa(
                            Integer.parseInt(dados[0]),
                            dados[1],
                            Double.parseDouble(dados[2]),
                            LocalDate.parse(dados[3]),
                            dados[4]
                    );
                    lista.add(d);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return lista;
    }

    /** Atualizar despesa pelo ID **/
    public void atualizarDespesa(Despesa despesa) {
        List<Despesa> lista = listarDespesas();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == despesa.getId()) {
                lista.set(i, despesa);
                break;
            }
        }

        salvarListaCompleta(lista);
    }

    /** Excluir despesa pelo ID **/
    public void excluirDespesa(int id) {
        List<Despesa> lista = listarDespesas();

        lista.removeIf(d -> d.getId() == id);

        salvarListaCompleta(lista);
    }

    /** Reescreve o arquivo totalmente **/
    private void salvarListaCompleta(List<Despesa> lista) {
        try (BufferedWriter writer = Files.newBufferedWriter(CAMINHO)) {
            for (Despesa d : lista) {
                writer.write(d.getId() + "," +
                        d.getDescricao() + "," +
                        d.getValor() + "," +
                        d.getData() + "," +
                        d.getCategoria());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Calcula total **/
    public double calcularTotalDespesas() {
        return listarDespesas()
                .stream()
                .mapToDouble(Despesa::getValor)
                .sum();
    }
}
