# PlanejadorFinanceiro

    Uma ferramenta desktop moderna, eficiente e visual para gestão financeira pessoal baseada na regra 50/30/20.

## Sobre o Projeto

Este projeto nasceu de uma dupla necessidade:

    Técnica: Estudar e aplicar conceitos modernos de JavaFX para criar interfaces gráficas (GUI) limpas, responsivas e visualmente agradáveis, fugindo do visual "padrão" antigo do Java Swing.

    Prática: Criar uma solução de controle financeiro pessoal que fosse mais ágil e intuitiva que planilhas complexas de Excel, automatizando o cálculo da regra orçamentária 50/30/20.

O resultado é uma aplicação Desktop robusta, que persiste dados localmente e gera relatórios detalhados, servindo como um case de estudo sobre arquitetura MVC e manipulação de arquivos.
(Postagens das prints posteriormente)


## A Regra 50/30/20

O sistema valida automaticamente a saúde financeira do usuário baseada na metodologia que divide a renda líquida em:

    50% - Necessidades: Gastos essenciais (Aluguel, Mercado, Contas).

    30% - Desejos Pessoais: Gastos variáveis e lazer (Restaurantes, Streaming, Compras).

    20% - Investimentos/Dívidas: Reserva de emergência, quitação de dívidas ou investimentos futuros.

O software calcula em tempo real se você está dentro ou fora desses limites.

## Funcionalidades Principais

    CRUD de Transações: Adicionar e remover receitas e despesas de forma intuitiva.

    Dashboard Visual: Gráfico de pizza (PieChart) dinâmico que atualiza conforme os lançamentos.

    Feedback em Tempo Real: Painel lateral que informa valores gastos vs. teto estipulado e status (Ex: "Dentro do Limite").

    Filtro Temporal: Navegação inteligente por Mês e Ano, permitindo análise histórica sem misturar os orçamentos.

    Persistência de Dados (JSON): Não requer instalação de bancos de dados (SQL). Os dados são salvos automaticamente em um arquivo dados_financeiros.json, facilitando o backup e transporte.

    Relatórios em PDF: Geração de relatórios profissionais (com identidade visual e tabelas zebradas) para impressão ou arquivamento.

## Tecnologias Utilizadas

O projeto foi construído utilizando as melhores práticas do ecossistema Java moderno:

    Linguagem: Java 17+

    Interface Gráfica: JavaFX (com FXML).

    Gerenciamento de Dependências: Maven.

    Persistência: Jackson (para serialização/deserialização de JSON).

    Relatórios: OpenPDF (LibrePDF) para geração de documentos.

    Utilitários: Lombok (para redução de código boilerplate).

    Estilização: CSS nativo do JavaFX para um visual "Flat" e moderno.

## Arquitetura do Projeto

O software segue estritamente o padrão MVC (Model-View-Controller) para garantir organização e facilidade de manutenção:

src/main/java/com/ward/planejador503020
├── controller
│   └── PlanejadorController.java  # Lógica de interação da UI (Botões, Filtros)
├── model
│   ├── Transacao.java             # Objeto de dados
│   └── Categoria.java             # Enum com as regras de negócio (50%, 30%, 20%)
├── service
│   ├── FinanceiroService.java     # Lógica pesada: Cálculos, Leitura/Escrita de JSON
│   └── RelatorioService.java      # Geração de PDF e design do documento
└── PlanejadorApplication.java     # Ponto de entrada (Main)

## Exemplo de Relatório Gerado

O sistema exporta arquivos PDF formatados automaticamente com:

    Cabeçalho corporativo.

    Resumo do período (Metas vs. Realizado).

    Tabela detalhada de transações com formatação monetária (R$).