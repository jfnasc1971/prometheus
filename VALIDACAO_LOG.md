# Validação do ajuste BRE202500127

## Resumo executivo

O log do ajuste registra R$ 811.642,21511428571428679287580 de termos
calculados e R$ 941.517,234147186147187717887000 de termos pagos. A diferença
é R$ -129.875,019032900432900925011200; a consulta do log apresenta o valor
truncado em duas casas: **R$ -129.875,01**.

Na planilha anterior à correção, o total devido era R$ 927.725,1610399137,
com ajuste exibido de R$ -13.792,07. A diferença entre os valores de ajuste,
antes do arredondamento de exibição, era de aproximadamente R$ 116.082,95.

## Análise por indicador

| Fatura | Período | FNS no log | FNS anterior na planilha | Diferença no valor devido |
|---|---|---:|---:|---:|
| 6437 | Novembro/2025 | 0,4 | N/A | R$ 37.166,14 |
| 6438 | Dezembro/2025 | 0,4 | N/A | R$ 25.551,72 |
| 6439 | Janeiro/2026 | 0,4 | N/A | R$ 30.811,26 |
| 6445 | Julho/2026 | 0,9 | 1,0 | R$ 5.410,96 |
| 6446 | Agosto/2026 | 0,9 | 1,0 | R$ 6.555,59 |
| 6447 | Setembro/2026 | 0,9 | 1,09 | R$ 10.587,27 |

As diferenças são calculadas como valor devido anterior na planilha menos
valor devido conforme o log. Os valores da tabela estão arredondados para
exibição; o cálculo do total utiliza a precisão disponível.

## Achados

- Os ciclos 6, 22 e 24 estão no log com produtividade zero, mas não
  apareciam na planilha anterior: a consulta exigia serviços que compõem o
  FNS. O cálculo do tamanho continua considerando apenas esses serviços; se
  não houver nenhum, a produtividade do ciclo é zero.
- Avaliações de valor agregado e qualidade de produto dos ciclos sem
  solicitações elegíveis não são incluídas nas médias desses indicadores.
- Nas faturas 6436 e 6440 o log não registra FNS; o valor previsto permanece
  sem aplicação de FNS. Isso é diferente de um indicador calculado como zero.
- A consulta apresentada no final do log utiliza truncamento em duas casas.
  A fórmula de ajuste de equipes globais por sprint foi alinhada a essa
  apresentação; os totais intermediários mantêm sua precisão.
- O log termina com `ROLLBACK`: seus resultados descrevem aquela execução
  de teste, não uma confirmação de gravação do ajuste no banco de dados.

## Conclusões

Uma planilha gerada para validação com a versão corrigida apresentou
R$ 811.642,2151142859 como valor devido e **R$ -129.875,01** como ajuste.
Os 15 valores de FNS registrados no log coincidiram com a planilha; as duas
faturas sem FNS permaneceram sem aplicação. Foram verificadas 17 faturas,
sem erros de célula na planilha gerada.

Os testes pontuais também verificaram desempenho ausente, desempenho zero,
desempenho numérico, propagação de erro de fórmula e falha de consulta.

## Próximos passos

- Gerar novamente a planilha no ambiente de uso com o código recompilado.
- Revalidar os resultados quando os dados ou parâmetros do ajuste mudarem.
