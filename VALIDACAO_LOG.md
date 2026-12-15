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

---

# Validação das memórias — análise das divergências

## Resumo executivo

O arquivo [resultado.txt](validacao/resultado.txt) registra 55 memórias,
787 comparações de FNS por fatura e 55 comparações de ajuste. Foram
encontradas **11 divergências em três equipes**: oito de FNS e três de
ajuste. As outras 52 equipes não apresentaram divergências nessa execução.

## Análise por indicador

### FNS por fatura

| Equipe | Fatura | Período | FNS na memória | FNS no log |
|---|---:|---|---:|---:|
| BRE202300143 | 5240 | Outubro/2023 | 1,09 | 1,00 |
| BRE202300143 | 5241 | Novembro/2023 | 1,09 | 1,00 |
| BRE202300143 | 5242 | Dezembro/2023 | 1,09 | 1,00 |
| BRE202300193 | 5241 | Novembro/2023 | 1,09 | 1,00 |
| BRE202300193 | 5243 | Janeiro/2024 | 1,18 | 1,00 |
| BRE202300200 | 5242 | Dezembro/2023 | 1,00 | 0,80 |
| BRE202300200 | 5243 | Janeiro/2024 | 1,00 | 0,80 |
| BRE202300200 | 5247 | Maio/2024 | 1,09 | 1,00 |

### Valor do ajuste

| Equipe | Ajuste na memória | Ajuste no log, truncado | Diferença exibida |
|---|---:|---:|---:|
| BRE202300143 | R$ 0,00 | R$ -20.801,99 | R$ 20.801,99 |
| BRE202300193 | R$ 5.491,65 | R$ -13.662,18 | R$ 19.153,83 |
| BRE202300200 | R$ 0,00 | R$ -46.654,91 | R$ 46.654,91 |

A diferença exibida é a subtração entre os dois valores da tabela. Para
BRE202300143, o log registra o valor integral
`-20801.998285714285714263570660`; para BRE202300193,
`-13662.185502857142857220000000`; e para BRE202300200,
`-46654.915528571428571474800000`.

## Achados

- Os valores pagos das três equipes coincidem entre memória e log, observadas
  as diferenças de precisão numérica. As diferenças de valor devido são
  explicadas pelas oito faixas FNS da tabela, dentro da precisão dos valores
  disponíveis nas planilhas.
- Na equipe BRE202300143, o log registra na fatura 5240 o ciclo 7 com
  produtividade 1,28 e o ciclo 3 sem atendimentos com produtividade zero.
  A média do indicador na fatura é 0,64. A memória não contém o ciclo 3 e
  apresenta média de produtividade 1,28 na fórmula de desempenho da fatura.
- Na equipe BRE202300193, o log registra o ciclo 3, da fatura 5241, sem
  atendimentos e com produtividade zero. A memória não contém esse ciclo.
  A diferença também afeta a janela considerada na fatura 5243.
- Na equipe BRE202300200, os ciclos 3 e 4, das faturas 5241 e 5242, e o
  ciclo 7, da fatura 5245, constam no log com zero atendimentos e produtividade
  zero; esses ciclos não aparecem na memória. As janelas de desempenho das
  faturas 5242, 5243 e 5247 são afetadas.
- A consulta de ciclos usada pela memória mantém junções internas com
  solicitações e serviços em
  [CicloTrabalhoService.java](src/prometheus-core/src/main/java/org/prometheus/service/CicloTrabalhoService.java).
  Essa consulta exclui ciclos sem solicitações ou sem serviço correspondente.
  A consulta posterior ao banco confirmou que o ciclo 3 da equipe
  BRE202300143 não possui solicitações; veja a análise após regeneração.
  Remover apenas o filtro de serviços que compõem o FNS não inclui ciclos
  sem solicitações.
- A fórmula de desempenho em
  [AbaCalculosSprint.java](src/prometheus-core/src/main/java/org/prometheus/relatorios/equipe/AbaCalculosSprint.java)
  usa referências individuais de ciclos na janela. O log apresenta o
  indicador consolidado por fatura; quando há quantidades diferentes de
  ciclos por fatura, as duas formas de agregação devem ser verificadas
  separadamente.
- Os logs analisados terminam com `ROLLBACK`. Os resultados se referem às
  execuções de teste e não comprovam a gravação dos ajustes.

## Conclusões

As divergências observadas não resultam de uma diferença de arredondamento
na comparação do validador. Os ciclos sem atendimentos registrados no log
não aparecem nas memórias analisadas, e os valores de FNS e de ajuste
divergem conforme as tabelas. A equivalência dos demais cálculos deve ser
confirmada após regeneração.

## Próximos passos

1. Ajustar a consulta para incluir os ciclos elegíveis sem solicitações,
   preservando a seleção de solicitações usadas no cálculo do tamanho.
2. Comparar a agregação por fatura e a janela de desempenho com a referência
   técnica, incluindo períodos com quantidades diferentes de ciclos.
3. Regenerar as memórias e repetir a validação das 55 equipes. Revalidar
   também a equipe BRE202500127 para verificar o comportamento anterior.

---

# Análise da equipe BRE202300143 após regeneração

## Resumo executivo

Na comparação da memória gerada às 09:59 de 15 de Dezembro de 2026 com o
log regenerado da mesma equipe, 16 das 19 faturas coincidem. Permanecem
três divergências de FNS e uma de ajuste. A análise considera os valores
calculados armazenados na planilha, sem recalcular suas fórmulas.

## Análise por indicador

| Fatura | Período | FNS na memória | FNS no log | Desempenho na memória | Desempenho no log |
|---|---|---:|---:|---:|---:|
| 5240 | Outubro/2023 | 1,09 | 1,00 | 1,037 | 0,909 |
| 5241 | Novembro/2023 | 1,09 | 1,00 | 1,037 | 0,909 |
| 5242 | Dezembro/2023 | 1,09 | 1,00 | 1,037 | 0,909 |

| Resultado | Memória | Log |
|---|---:|---:|
| Total devido | R$ 1.514.384,808411343 | R$ 1.493.582,810125628795307304967592 |
| Total pago | R$ 1.514.384,8084113435 | R$ 1.514.384,808411343081021568538252 |
| Ajuste | R$ 0,00 | R$ -20.801,998285714285714263570660 |
| Ajuste truncado em duas casas | R$ 0,00 | R$ -20.801,99 |

Os valores pagos coincidem dentro da precisão dos dados da planilha. A soma
das diferenças de FNS multiplicadas pelos respectivos valores-base é de
aproximadamente R$ 20.801,9982857143, compatível com a diferença dos totais
devidos. O ajuste no log pertence ao termo `TMAE010488` e ao ajuste `652834`.

## Achados

1. Na fatura 5240, o log registra a produtividade 1,28 para o ciclo 7 e
   zero para o ciclo 3, que tem zero atendimentos. A média da fatura é
   `(1,28 + 0) / 2 = 0,64`. O ciclo 3 não aparece na aba
   **Memória de Cálculo**.
2. Na mesma fatura, a célula `E73` da planilha contém
   `average(I61, I36, I12)`, com três valores iguais a 1,28. O desempenho
   `H71` usa essa média e resulta em 1,037; a faixa de FNS é 1,09. Nas
   faturas 5241 e 5242, as fórmulas também mantêm 1,28 para a produtividade
   considerada e o mesmo desempenho.
3. O log apresenta, para cada uma das três faturas, produtividade 0,96,
   qualidade 0,80 e valor agregado 0,95 na composição do desempenho. Com
   pesos 4, 3 e 3, respectivamente, o resultado é
   `(0,96 × 4 + 0,80 × 3 + 0,95 × 3) / 10 = 0,909`, associado ao FNS 1,00.
4. No código-fonte atual, a geração chama `listarParaCalculoSprint` em
   [AbaCalculosSprint.java](src/prometheus-core/src/main/java/org/prometheus/relatorios/equipe/AbaCalculosSprint.java).
   O método remove a exigência de serviço que compõe FNS, mas a consulta em
   [CicloTrabalhoService.java](src/prometheus-core/src/main/java/org/prometheus/service/CicloTrabalhoService.java)
   ainda usa junções internas com solicitação e serviço. Ciclos sem
   solicitação ou sem serviço correspondente ficam fora do resultado.
   Consulta posterior ao banco, em transação somente leitura, confirmou que
   o ciclo 3 da equipe 1866 tem zero solicitações, situação 2, falha `NF`
   e data-alvo de 20 de Outubro de 2023, dentro do período da fatura 5240.
   O ciclo 7 possui três solicitações. Portanto, a junção interna com
   solicitações exclui o ciclo 3 da consulta atual do gerador.
5. Se o ciclo for retornado pela consulta, o gerador usa tamanho zero quando
   não há solicitações elegíveis e inclui a célula de produtividade nas
   fórmulas; as avaliações de qualidade e valor agregado não são atribuídas
   nesse caso. Assim, a inclusão do ciclo depende primeiro da consulta.
6. Conforme informado após a análise, a memória foi gerada pelo Eclipse com
   o código disponível em `src`. Assim, o JAR usado pelo script de geração
   não é a referência para esta execução.
7. A média do log na fatura 5240, 0,96, coincide numericamente com a média
   dos quatro valores de ciclo `1,28; 1,28; 1,28; 0`. Já uma média simples
   das três médias mensais `1,28; 1,28; 0,64` seria aproximadamente
   1,06667. A agregação deve ser conferida com a implementação de referência
   antes de se concluir qual regra geral produz o valor do log.
8. O log termina com `ROLLBACK`; ele não comprova gravação definitiva.

## Conclusões

O ciclo 3 é considerado com produtividade zero no log, mas está ausente da
memória regenerada. Isso altera a produtividade, o desempenho e o FNS nas
três faturas identificadas. A consulta ao banco confirmou que a junção
interna do código-fonte atual exclui o ciclo 3, pois ele não possui
solicitações.

## Próximos passos

- Adequar a consulta para incluir os ciclos elegíveis, inclusive sem
  solicitações, preservando os filtros dos serviços usados para calcular
  o tamanho.
- Validar a regra de agregação de produtividade contra a referência técnica,
  regenerar a memória e comparar novamente as 19 faturas e o ajuste.

## Teste após alteração da consulta

As junções de solicitações e serviços passaram a ser externas na consulta
específica de sprint. A consulta padrão mantém as junções internas e o
filtro de serviço.

Foram geradas quatro memórias em diretório isolado e comparados os valores
armazenados com os respectivos logs:

| Equipe | Faturas comparadas | Divergências de FNS | Ajuste da memória | Ajuste do log truncado |
|---|---:|---:|---:|---:|
| BRE202300143 | 19 | 0 | R$ -20.801,99 | R$ -20.801,99 |
| BRE202300193 | 18 | 0 | R$ -13.662,18 | R$ -13.662,18 |
| BRE202300200 | 18 | 0 | R$ -46.654,91 | R$ -46.654,91 |
| BRE202500127 | 17 | 0 | R$ -129.875,01 | R$ -129.875,01 |

Na memória de teste da equipe BRE202300143, o ciclo 3 aparece com
produtividade zero. A compilação e o teste de regressão da consulta e do
FNS também passaram. As planilhas originais não foram substituídas.

# Análise do FNS — BRE202500119

## Resumo executivo

O FNS da fatura 6446, de Agosto/2026, é 0,8 no log e 0,9 na
memória gerada em diretório isolado. A diferença decorre do indicador de
estoque da fatura anterior: o log registra 115 serviços contratados e a
memória, 83. A contagem foi reproduzida em consulta somente leitura ao
banco com os dados atuais.

## Análise por indicador

| Indicador ou resultado | Log | Memória isolada |
|---|---:|---:|
| Estoque de Julho/2026, fatura 6445 | 48 / 115 = 0,4173913043478261 | 48 / 83 = 0,5783132530120482 |
| Média de estoque usada em Agosto/2026 | 0,4883367839889579 | 0,5419774335436986 |
| Média de prazo usada em Agosto/2026 | 0,6151267546616384 | 0,6151267546616385 |
| Média de qualidade usada em Agosto/2026 | 1,0 | 1,0 |
| Desempenho de Agosto/2026 | 0,743718 | 0,754446188573395 |
| FNS de Agosto/2026 | 0,8 | 0,9 |
| Ajuste total | -201644,58886583850931668000000 | -164803,74156148918 |

A média de estoque considera Junho, Julho e Agosto/2026. A fórmula de
desempenho atribui pesos 4, 4 e 2 a qualidade, prazo e estoque,
respectivamente. Após o truncamento do desempenho em duas casas decimais,
0,74 corresponde a FNS 0,8 e 0,75 corresponde a FNS 0,9.

## Achados

1. `AbaCalculosAcionamento.java` executa os indicadores individuais e,
   posteriormente, o indicador de desempenho. A diferença observada se
   origina na contagem usada para o indicador de estoque, e não na
   aplicação das faixas de desempenho.
2. `IndicadorIEQQETService.java` conta códigos distintos de solicitação.
   A rotina de ajuste `gctfn337_indicador_estoque_ajuste` conta linhas da
   junção entre as amostras de solicitações e de vínculos de equipe.
   A rotina `gctfn328_coletar_amostra_ajuste_equipe` coleta uma linha de
   solicitação para cada vínculo da equipe, sem eliminar repetições.
3. Na reprodução com os dados atuais, o resultado é:

   | Solicitações | Vínculos elegíveis por solicitação | Linhas da amostra por solicitação | Linhas contadas |
   |---:|---:|---:|---:|
   | 81 | 1 | 1 | 81 |
   | 1 | 3 | 3 | 9 |
   | 1 | 5 | 5 | 25 |
   | **83** | — | — | **115** |

   Assim, as 83 solicitações distintas correspondem a 89 vínculos
   elegíveis e a 115 linhas após a junção reproduzida. Os 115 coincidem
   com o log de Julho/2026.
4. A base da fatura 6446 é 368408,4730434782608692 no log. A diferença
   de 0,1 no FNS representa aproximadamente 36840,84730434783, compatível
   com a diferença entre os ajustes, 36840,84730434933, consideradas as
   precisões dos valores da planilha.
5. O log do ajuste 652982 termina com `ROLLBACK`, e não há registros
   disponíveis da amostra desse ajuste no banco. A reprodução usa os
   dados atuais e as rotinas consultadas, não uma comparação direta com
   a amostra histórica.
6. A planilha original da equipe estava com tamanho zero no momento da
   análise. A memória gerada em diretório isolado reproduziu as
   divergências observadas anteriormente; não foi feita substituição da
   planilha original.

## Conclusões

A divergência é explicada pela diferença entre contar solicitações
distintas na memória e contar as linhas resultantes da junção das
amostras no ajuste. Com os dados atuais, a reprodução da multiplicidade
dos vínculos chega exatamente aos 115 registros do log e ao FNS 0,8.

## Próximos passos

- Alinhar a contagem do gerador à regra de referência do ajuste e
  verificar também a contagem de serviços entregues.
- Regenerar a memória e comparar os indicadores, FNS e valor do ajuste
  com o log. Não foi feita alteração do gerador nesta análise.

# Análise do FNS — SPE202300177

## Resumo executivo

Na comparação da memória e do log atualizados do ajuste 653056, há
divergência de FNS somente na fatura 5826, de Outubro/2026. A memória
aplica FNS 0,4 e o log registra o indicador de desempenho como não
gravado. A diferença entre os valores de ajuste é de aproximadamente
R$ 104.796,62.

## Análise por indicador

| Fatura | Indicador ou resultado | Log | Memória |
|---|---|---:|---:|
| 5824 — Agosto/2026 | Estoque | 0 / 2 = 0 | 0 / 2 = 0 |
| 5825 — Setembro/2026 | Estoque | Nulo: 0 / 0 | N/A: 0 / 0 |
| 5826 — Outubro/2026 | Estoque da fatura | Nulo: 0 / 0 | N/A: 0 / 0 |
| 5826 — Outubro/2026 | Média de estoque na janela | 0 | 0 |
| 5826 — Outubro/2026 | Desempenho | Não gravado | 0 |
| 5826 — Outubro/2026 | FNS | Não gravado | 0,4 |
| 5827 — Novembro/2026 | Desempenho e FNS | Não gravados | N/A |

Na fatura 5826, os indicadores de qualidade e prazo não possuem valores
disponíveis na janela; somente a média de estoque, com peso 2, é
considerada. Na memória, a fórmula `average(C759)` produz zero, e a
fórmula de desempenho calcula `(0 * 2) / 2 = 0`.

## Achados

1. Em `IndicadorIEQDEP.java`, a existência de médias e pesos é suficiente
   para gerar a fórmula de desempenho. Quando o resultado é zero, a
   planilha aplica a faixa correspondente e obtém FNS 0,4.
2. Na função do banco `gctfn342_indicador_desempenho_ajuste`, para
   atendimento por acionamento, o indicador é registrado somente quando
   a soma ponderada é diferente de zero e a soma dos pesos é diferente
   de zero. O log da fatura 5826 registra soma 0, peso 2 e
   `VALOR INDICADOR: (NAO GRAVADO)`.
3. Na fatura 5826, o valor-base é R$ 174.661,0276190476. A memória
   aplica 0,4, resultando em R$ 69.864,4110476192. No log, o termo
   ajustado permanece no valor-base, sem aplicação de FNS.
4. O ajuste do log é -33109,85871739130434780000000 e o da memória é
   -137906,4752888186. A diferença memória menos log é
   -104796,6165714272956522. O produto de 0,6 pelo valor-base é
   104796,61657142856, compatível com a diferença observada, consideradas
   as precisões dos valores armazenados.
5. O log contém um `COMMIT` anterior à geração do ajuste 653056 e termina
   com `ROLLBACK` após essa geração. Assim, o registro final exibido para
   o ajuste não comprova sua persistência.

## Conclusões

O tratamento do desempenho zero na memória difere do ramo por
acionamento da rotina de ajuste: a memória aplica a faixa 0,4; a rotina
não grava o desempenho. Essa diferença explica o FNS e o valor de ajuste
divergentes para esta equipe.

## Próximos passos

- Alinhar o gerador à regra de não gravação da rotina de ajuste para
  atendimento por acionamento, preservando a referência técnica.
- Após a alteração, gerar novamente o log e a memória e executar o
  validador para verificar FNS e ajuste.

## Teste após ajuste do gerador

O gerador foi alterado para retornar `N/A` quando a soma ponderada ou a
soma dos pesos for zero no atendimento por acionamento. A fórmula de
FNS preserva `N/A` nesse caso, sem aplicar uma faixa.

Uma memória gerada em diretório isolado foi comparada com o log
atualizado: as 39 faturas apresentaram FNS correspondente. O ajuste da
memória foi -33109,858717389405, e o do log,
-33109,85871739130434780000000; a diferença é inferior a 0,00000001.
A memória original não foi substituída.

# Análise do FNS — SPE202500019

## Resumo executivo

Na validação das memórias de Grupo 04, a equipe SPE202500019 apresenta
divergência na fatura 5817, de Janeiro/2026. A memória aplica FNS 1,0;
o log do ajuste 653148 aplica 0,9. A diferença entre os valores do ajuste
é R$ 3.111,183.

## Análise por indicador

| Indicador ou resultado | Log | Memória |
|---|---:|---:|
| IEQQL — média ponderada | 2,5 | 2,5 |
| IEQQPZ — média ponderada | 1,25 | 1,25 |
| IEQQET — média ponderada | 2,0 | 2,0 |
| IEQDES — soma dos indicadores vinculados | 15,12572 | 15,12572 |
| IEQDES — quantidade de indicadores vinculados | 17 | 16 |
| IEQDES — média | 0,88974823529411764706 | 0,9453575 |
| Desempenho | 0,841924 | 0,85860725 |
| FNS | 0,9 | 1,0 |
| Valor do ajuste | 0,00000000000000000000000 | 3111,1829999999027 |

O desempenho é obtido a partir das médias de qualidade, prazo e estoque,
com pesos 2,5, 2,5 e 2, respectivamente, e da média de desenvolvimento,
com peso 3. O log registra a soma ponderada com cinco casas decimais.
Após o truncamento do desempenho em duas casas decimais, as faixas
aplicáveis são 0,9 para 0,84 e 1,0 para 0,85.

## Achados

1. O log relaciona 17 indicadores vinculados para o IEQDES, incluindo o
   desempenho zero da equipe BRE202500127. A memória contém os demais 16
   registros e calcula `average(K267:K282)`.
2. Em `IndicadorVinculadoService.java`, o filtro
   `coalesce(vie.vr_calculo_indicador,0) <> 0` exclui indicadores nulos e
   iguais a zero. Na função de ajuste
   `gctfn341_indicador_desenvolvimento_ajuste`, o filtro
   `vie.vr_calculo_indicador is not null` mantém os indicadores zero e
   os inclui no denominador da média.
3. Consulta ao banco em modo somente leitura confirmou, para
   BRE202500127 e referência 20 de Janeiro de 2026, indicador 21 com valor
   `0E-20`. O log do ajuste também registra essa equipe e valor zero.
4. Além do filtro da consulta, `AbaCalculosG4.java` escreve `N/A` para
   indicador vinculado igual a zero. Portanto, alterar somente o filtro
   não inclui esse valor na média da planilha, pois `AVERAGE` ignora
   texto.
5. O valor-base da fatura é R$ 31.111,83. A diferença entre FNS 1,0 e
   0,9 corresponde a R$ 3.111,183, compatível com a diferença entre os
   ajustes.
6. O log termina com `ROLLBACK` após a geração do ajuste 653148; o
   resultado exibido não comprova sua persistência.

## Conclusões

A ausência do indicador zero de BRE202500127 altera a média do IEQDES,
o desempenho e a faixa de FNS de Janeiro/2026. A diferença de FNS
explica a diferença no valor do ajuste.

## Próximos passos

- Alinhar a consulta e a apresentação dos indicadores vinculados à
  rotina de ajuste: excluir valores nulos e incluir valores zero como
  números na média.
- Regenerar a memória e comparar as faturas e o ajuste com o log.

## Teste após ajuste do gerador

A consulta passou a excluir apenas valores nulos, e a memória passou a
registrar indicadores zero como números. Na geração isolada de
SPE202500019, as sete faturas e o ajuste coincidiram com o log dentro da
tolerância do validador. A fatura 5817 apresentou FNS 0,9, e o ajuste
calculado foi -0,00000000011641532182693481, diante de zero no log.
A memória original não foi substituída.
