# Campeonato de Robôs — Atividade 3 (JDBC)

Projeto adaptado da versão anterior. Menu principal de 0 a 7 e submenu de cadastro/consulta/listagem mantidos. As três subclasses foram mantidas sem alterações.

## 1. Configurar o banco

1. Tenha MySQL 8.0.16+ instalado e em execução (ou MariaDB com CHECK ativo). O exemplo do professor usa MySQL Connector/J; o mesmo JAR foi incluído.
2. Abra o Workbench, conecte-se ao servidor e abra o arquivo `campeonato.sql`.
3. Execute o script inteiro. Ele cria o banco `campeonato_robos` e a tabela `robo`, sem apagar dados existentes. Use um banco novo para a demonstração.
4. Na raiz deste projeto, copie `connection.properties.example` e renomeie a cópia para `connection.properties`.
5. Preencha o usuário, a senha e a porta do seu banco, por exemplo:

```properties
url=jdbc:mysql://localhost:3306/campeonato_robos
usuario=root
senha=SUA_SENHA_AQUI
```

Não envie o arquivo real com a sua senha. O `.gitignore` já ignora `connection.properties`.

## 2. Executar no VS Code

1. Instale o JDK e a extensão Extension Pack for Java.
2. Abra a pasta inteira `Campeonato_Robos_pt3` pelo VS Code (não somente o arquivo Main.java).
3. O JAR `mysql-connector-j-26.10.0.jar` já está em `lib`, copiado do BancoDeDados.zip da aula.
4. A configuração do VS Code já aponta para essa pasta.
5. Abra `src/Exercicio_avalitivo/Main.java` e clique em Run, ou use Run and Debug e selecione **Campeonato normal**.

Se seu servidor for MariaDB e o driver MySQL da aula não funcionar nele, substitua o JAR pelo MariaDB Connector/J e altere a URL para `jdbc:mariadb://localhost:3306/campeonato_robos`. A compatibilidade do driver com seu servidor não foi testada.

Alternativa pelo terminal do Windows, na raiz do projeto:

```powershell
javac -encoding UTF-8 -d bin src/Exercicio_avalitivo/*.java
java -cp "bin;lib/*" Exercicio_avalitivo.Main
```

No Linux/macOS, use `:` no lugar de `;` no classpath.

## 3. O que foi alterado

- `Conexao.java`: segue o nome e os métodos do exemplo da aula; lê as credenciais e abre a conexão via JDBC. Cada operação recebe sua própria conexão.
- `RoboDAO.java`: inclusão (INSERT), consulta/listagem (SELECT), atualização (UPDATE) e exclusão (DELETE). Usa PreparedStatement e try/finally e close() para fechar conexão, comando e ResultSet. A atualização do combate recebe uma mesma conexão para os dois UPDATEs.
- `Robo.java`: os atributos continuam privados. Adicionei `restaurarEstado` para recuperar os dados do banco, sem transformar os atributos em public. A recuperação de energia agora devolve true ou false, para que a Main só grave quando for válida. A mensagem de sucesso fica depois do UPDATE. O cálculo de dano não mudou.
- `Main.java`: carrega uma nova ArrayList<Robo> do banco para cada operação e chama o DAO. Reutiliza o método de combate que já existia, agora também no combate individual. O resultado é confirmado só depois do commit. Se ocorrer Exception, a operação é interrompida e a lista local é descartada. Na próxima operação os dados são lidos novamente.
- `RoboOfensivo`, `RoboDefensivo`, `RoboEquilibrado`: sem alterações em relação ao ZIP original.

O banco guarda os empates e o total de combates é reconstruído pela soma de vitórias, derrotas e empates. Não criei uma coluna duplicada para `combates`. A coluna `tipo` é utilizada no DAO para criar a subclasse correta. O cálculo do dano ainda chama `ataqueNoGolpe()` e `ajustarDanoRecebido()` por polimorfismo.

O nome precisa ter de 1 a 120 caracteres. O código deve ser positivo e único. As restrições de ataque, defesa, energia, resultados e tipo estão no SQL. A energia inicial é 100 e os indicadores começam zerados, conforme o construtor. Não havia robôs de demonstração cadastrados automaticamente no projeto original, então nenhum foi adicionado.

## 4. Roteiro de demonstração

Os resultados abaixo são **esperados** em um banco vazio; são instruções de teste, não registros de execução real do MariaDB.

### Teste 1 — Cadastro dos três tipos

No menu, escolha `1`, depois `1` para cadastrar cada robô. Todos terão ataque 20 e defesa 10.

| Código | Nome | Ataque | Defesa | Tipo |
|---|---|---|---|---|
| 1 | Carlos | 20 | 10 | 1 (Ofensivo) |
| 2 | Joao | 20 | 10 | 2 (Defensivo) |
| 3 | Pedro | 20 | 10 | 3 (Equilibrado) |

Use 1 > 3 para listar. Os três devem começar com energia 100, pontos e resultados zerados. No Workbench, confira:

```sql
USE campeonato_robos;
SELECT * FROM robo ORDER BY codigo;
```

### Teste 2 — Código duplicado

Escolha 1 > 1 e informe o código 1 novamente. O programa deve recusar e pedir outro código positivo. Informe 4 e cadastre um robô temporário (nome Teste, ataque 20, defesa 10, tipo 3). Esse quarto robô será excluído depois. A chave primária do banco também impede duplicatas.

### Teste 3 — Combate

Escolha 2 e informe os códigos 1 e 2. O resultado esperado é Carlos vencer com energia 40, 3 pontos e 1 vitória; Joao com energia 30, 0 pontos e 1 derrota. O primeiro golpe de Carlos causa 20 + 5 - 10 - 3 = 12 de dano.

### Teste 4 — Recuperação

Escolha 3, código 1, quantidade 20. Carlos fica com 60 de energia e 1 ponto. Tente recuperar 15: a operação deve ser recusada sem alterar o banco.

### Teste 5 — Exclusão

Escolha 7, código 1: a exclusão deve ser recusada porque Carlos já lutou.
Escolha 7, código 4: o robô temporário deve ser excluído porque nunca lutou.

### Teste 6 — Persistência

Escolha 0 para sair. Execute novamente o programa normalmente. Escolha 1 > 3. Resultado esperado:

| Código | Energia | Pontos | Vitórias | Derrotas | Empates |
|---|---:|---:|---:|---:|---:|
| 1 | 60 | 1 | 1 | 0 | 0 |
| 2 | 30 | 0 | 0 | 1 | 0 |
| 3 | 100 | 0 | 0 | 0 | 0 |

A classificação (opção 5) deve mostrar Carlos, Pedro e Joao, nessa ordem. A estatística (opção 6) deve mostrar total 3, média de energia de aproximadamente 63,33, nenhum em recuperação e Carlos com 100% de aproveitamento.

### Teste 7 — Rollback obrigatório

1. No Workbench, execute `SELECT * FROM robo ORDER BY codigo;` e registre os valores antes do teste.
2. Encerre o programa. No VS Code, abra Run and Debug (Ctrl+Shift+D), selecione **Teste rollback** e execute. Alternativamente, no terminal Windows:

```powershell
java -cp "bin;lib/*" Exercicio_avalitivo.Main --simular-falha
```

3. Escolha a opção 2 e informe os códigos 1 e 2, que têm energia suficiente para lutar.
4. O DAO vai executar o primeiro UPDATE e lançar uma Exception controlada antes do segundo UPDATE. A transação chama rollback. Deve aparecer `Combate cancelado. Rollback executado...`. O combate não é confirmado.
5. Execute o SELECT novamente e compare com o passo 1. Os dois registros devem estar idênticos aos valores anteriores. Consulte também no menu 1 > 3: a lista é reconstruída do banco, descartando os objetos alterados durante a falha.
6. A falha é simulada uma única vez. Para voltar ao comportamento normal, execute **Campeonato normal**.

### Teste extra — Rodada geral

Após o rollback, execute normalmente e escolha 4. Os três robôs estão disponíveis: Carlos x Pedro será o combate, e Joao receberá um ponto de folga após o commit desse combate. Consulte a lista para verificar. A folga não incrementa o total de combates.

Para testar a interrupção no segundo combate, use um banco de demonstração separado ou uma tabela vazia, cadastre cinco robôs com energia 100 e sem pontos, códigos 1 a 5 (ataque 20, defesa 10). Execute **Teste falha segundo combate** e escolha 4. Os robôs 1 e 2 devem ter os resultados persistidos; os robôs 3 e 4 devem permanecer com seus valores originais; o robô 5 não deve receber o ponto de folga.

## 5. Explicação para apresentar

Mantive os atributos privados e o cálculo de dano nas classes que já existiam. A Main continua controlando as operações e validações; os comandos SQL ficaram separados na classe RoboDAO. Ao consultar o banco, verifico a coluna tipo e instancio a subclasse correspondente, restaurando a energia, os pontos e os resultados anteriores. No combate, não verifico o tipo do robô para calcular o dano, pois o método atacar continua utilizando o polimorfismo.

Para garantir a integridade, desativei o autoCommit durante o combate e fiz as duas atualizações na mesma conexão. Se as duas derem certo, utilizo commit. Se alguma falhar, utilizo rollback. Na rodada geral, cada combate possui sua própria transação, portanto os anteriores não são desfeitos se o próximo falhar. A folga só é gravada depois que todos os combates são confirmados. A lista de robôs é consultada novamente a cada operação, evitando que alterações que não foram gravadas continuem sendo usadas em memória.

## 6. Validação e limites

O código revisado foi compilado com Java 21. A execução integral em um servidor MySQL/MariaDB ainda depende da configuração local. O roteiro precisa ser executado no seu ambiente para produzir as evidências reais da entrega. O programa foi adaptado para o uso individual pelo terminal, como no projeto original; não foi projetado para múltiplas instâncias alterando os mesmos participantes simultaneamente.
